package com.aeswox.zqon.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/**
 * Lightweight, on-demand Open Food Facts client for packaged/branded food search
 * and barcode lookups. Personal logs remain 100% local on the device.
 */
object OpenFoodFactsClient {
    private const val USER_AGENT = "zqon-android/0.1.0 (https://zqon.app)"
    private const val TIMEOUT_MS = 10_000
    private const val SEARCH_FIELDS = "code,product_name,brands,serving_size,serving_quantity,nutriments"

    suspend fun searchPackagedFoods(
        query: String,
        limit: Int = 15,
    ): Result<List<FoodCatalogItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanQuery = query.trim()
            if (cleanQuery.length < 2) return@runCatching emptyList()
            val encoded = URLEncoder.encode(cleanQuery, Charsets.UTF_8.name())
            val url = "https://search.openfoodfacts.org/search?q=$encoded&page_size=$limit&fields=$SEARCH_FIELDS"
            val body = httpGet(url) ?: return@runCatching emptyList()
            val root = JSONObject(body)
            val hits = root.optJSONArray("hits") ?: return@runCatching emptyList()
            buildList {
                val seenIds = HashSet<String>(hits.length())
                for (i in 0 until hits.length()) {
                    val obj = hits.optJSONObject(i) ?: continue
                    val item = parseProductObject(obj, requireName = true) ?: continue
                    if (seenIds.add(item.id)) {
                        add(item)
                    }
                }
            }
        }
    }

    suspend fun lookupBarcode(barcode: String): Result<FoodCatalogItem?> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = barcode.filter { it.isDigit() }
            if (clean.length < 6) return@runCatching null
            val url = "https://world.openfoodfacts.org/api/v2/product/$clean.json?fields=$SEARCH_FIELDS"
            val body = httpGet(url, treat404AsNull = true) ?: return@runCatching null
            val root = JSONObject(body)
            if (root.optInt("status", 1) == 0) return@runCatching null
            val product = root.optJSONObject("product") ?: return@runCatching null
            parseProductObject(product, fallbackCode = clean, requireName = false)
        }
    }

    private fun httpGet(urlStr: String, treat404AsNull: Boolean = false): String? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            if (treat404AsNull && code == HttpURLConnection.HTTP_NOT_FOUND) {
                return null
            }
            if (code !in 200..299) {
                throw IllegalStateException("Open Food Facts returned HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseProductObject(
        obj: JSONObject,
        fallbackCode: String = "",
        requireName: Boolean = true,
    ): FoodCatalogItem? {
        val rawCode = obj.optString("code").ifBlank { fallbackCode }.filter { it.isDigit() }
        if (rawCode.isEmpty()) return null

        val rawName = obj.optString("product_name").trim()
        if (requireName && rawName.isEmpty()) return null
        val displayProduct = rawName.ifEmpty { "Packaged Product $rawCode" }

        val brand = extractBrand(obj)
        val fullName = if (brand.isNotEmpty() && !displayProduct.contains(brand, ignoreCase = true)) {
            "$brand · $displayProduct"
        } else {
            displayProduct
        }

        val nutriments = obj.optJSONObject("nutriments") ?: JSONObject()
        val p100 = optPositiveDouble(nutriments, "proteins_100g") ?: 0.0
        val c100 = optPositiveDouble(nutriments, "carbohydrates_100g") ?: 0.0
        val f100 = optPositiveDouble(nutriments, "fat_100g") ?: 0.0
        val kcal100 = optPositiveDouble(nutriments, "energy-kcal_100g")
            ?: optPositiveDouble(nutriments, "energy-kj_100g")?.div(4.184)
            ?: ((p100 * 4.0) + (c100 * 4.0) + (f100 * 9.0))

        val servingQty = optPositiveDouble(obj, "serving_quantity")
        val rawServingSize = obj.optString("serving_size").trim()
        val (servingGrams, servingLabel) = if (servingQty != null && servingQty in 10.0..600.0) {
            val g = servingQty.roundToInt().coerceIn(10, 600)
            val label = if (rawServingSize.isNotEmpty() && rawServingSize.length <= 28) {
                rawServingSize
            } else {
                "$g g serving"
            }
            g to label
        } else {
            100 to "100 g"
        }

        val scale = servingGrams / 100.0
        return FoodCatalogItem(
            id = "off_$rawCode",
            name = fullName,
            servingLabel = servingLabel,
            servingGrams = servingGrams,
            caloriesPerServing = (kcal100 * scale).roundToInt().coerceAtLeast(0),
            proteinG = (p100 * scale).roundToInt().coerceAtLeast(0),
            carbsG = (c100 * scale).roundToInt().coerceAtLeast(0),
            fatG = (f100 * scale).roundToInt().coerceAtLeast(0),
            suggestedMeals = MealType.entries,
        )
    }

    private fun extractBrand(obj: JSONObject): String {
        val rawBrands = obj.opt("brands") ?: return ""
        val first = when (rawBrands) {
            is JSONArray -> if (rawBrands.length() > 0) rawBrands.optString(0) else ""
            is String -> rawBrands.substringBefore(',')
            else -> ""
        }
        return first
            .trim()
            .replace(Regex("^[a-z]{2}:"), "")
            .trim()
            .take(28)
    }

    private fun optPositiveDouble(obj: JSONObject, key: String): Double? {
        if (!obj.has(key) || obj.isNull(key)) return null
        val v = obj.optDouble(key, Double.NaN)
        return if (v.isFinite() && v >= 0.0) v else null
    }
}

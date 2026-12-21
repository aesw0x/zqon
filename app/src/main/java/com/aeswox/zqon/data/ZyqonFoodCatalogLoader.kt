package com.aeswox.zqon.data

import android.content.Context
import org.json.JSONArray
import java.util.concurrent.atomic.AtomicReference

/**
 * Loads the bundled offline food catalog (~2,200 foods from curated dishes,
 * ICMR-NIN IFCT 2017, and USDA FoodData Central Foundation & SR Legacy) from assets.
 */
object ZyqonFoodCatalogLoader {
    private val cachedCatalog = AtomicReference<List<FoodCatalogItem>?>(null)

    fun load(context: Context): List<FoodCatalogItem> {
        cachedCatalog.get()?.let { return it }

        val loaded = runCatching {
            val raw = context.assets.open("food_catalog.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val seenIds = HashSet<String>(arr.length())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty() || !seenIds.add(id)) continue

                    val mealsArr = obj.optJSONArray("suggestedMeals")
                    val suggestedMeals = buildList {
                        if (mealsArr != null) {
                            for (j in 0 until mealsArr.length()) {
                                val mealName = mealsArr.optString(j)
                                MealType.entries.firstOrNull { it.name == mealName }?.let { add(it) }
                            }
                        }
                    }.ifEmpty { MealType.entries }

                    add(
                        FoodCatalogItem(
                            id = id,
                            name = name,
                            servingLabel = obj.optString("servingLabel", "1 serving"),
                            servingGrams = obj.optInt("servingGrams", 100).coerceAtLeast(1),
                            caloriesPerServing = obj.optInt("caloriesPerServing", 0).coerceAtLeast(0),
                            proteinG = obj.optInt("proteinG", 0).coerceAtLeast(0),
                            carbsG = obj.optInt("carbsG", 0).coerceAtLeast(0),
                            fatG = obj.optInt("fatG", 0).coerceAtLeast(0),
                            suggestedMeals = suggestedMeals,
                        ),
                    )
                }
            }
        }.getOrElse { emptyList() }.ifEmpty { ZyqonInitialData.initialFoodCatalog }

        cachedCatalog.compareAndSet(null, loaded)
        return cachedCatalog.get() ?: loaded
    }
}

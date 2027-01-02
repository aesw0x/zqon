package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import kotlin.math.abs

@Immutable
data class IndexedFoodItem(
    val item: FoodCatalogItem,
    val nameLower: String,
    val nameTokens: List<String>,
    val boundaryCompounds: Set<String>,
    val nameCanonical: String,
)

@Immutable
data class FoodSearchIndex(
    val entries: List<IndexedFoodItem>,
)

enum class FoodBrowseFilter(val label: String) {
    MealSuggested("For Meal"),
    Recent("Recent"),
    HighProtein("High Protein"),
    Indian("Indian"),
    All("All"),
}

object ZyqonFoodSearch {
    private val nonAlnumRegex = Regex("[^a-z0-9]+")
    private val shortPluralExceptions = setOf("gas", "bus", "his", "has", "was", "yes", "its")
    private val gramsParenRegex = Regex("\\((\\d+)\\s*g\\)", RegexOption.IGNORE_CASE)
    private val trailingParensRegex = Regex("^(.+?)\\s*\\([^)]*\\)\\s*\\((\\d+\\s*g)\\)$", RegexOption.IGNORE_CASE)
    private val indianDishTokens = setOf(
        "idli", "dosa", "poha", "upma", "paratha", "puttu", "appam", "idiyappam",
        "kerala", "kadala", "sambar", "rasam", "dal", "daal", "chana", "palak",
        "tandoori", "moong", "uttapam", "medu", "samosa", "pav", "chole", "curd",
        "paneer", "besan", "roti", "chapati", "chapathi", "biryani", "ghee",
        "buttermilk", "khichdi", "rajma", "lassi", "chai", "dahi", "raita", "naan",
        "thattu", "chutney", "chammanthi", "pathiri", "kallappam", "vellayappam",
        "avial", "aviyal", "thoran", "mezhukkupuratti", "moru", "pulissery",
        "parippu", "cherupayar", "olan", "kalan", "erissery", "pachadi", "theeyal",
        "kappa", "pappadam", "kanji", "matta", "meen", "chemmeen", "mutta",
        "pazham", "unniyappam", "kozhukatta", "vattayappam", "ullivada", "upperi",
        "payasam", "pradhaman", "kattan", "sulaimani", "pongal", "poori", "kothu",
        "alfaham", "mandi", "kuzhimandi", "rava", "ishtu", "nadan",
    )

    fun isCuratedStaple(item: FoodCatalogItem): Boolean =
        !item.id.startsWith("usda_") &&
            !item.id.startsWith("ifct_") &&
            !item.id.startsWith("off_")

    fun isIndianFood(item: FoodCatalogItem): Boolean {
        if (item.id.startsWith("ifct_")) return true
        if (item.id == "filter_coffee") return true
        val idTokens = item.id.lowercase().split(nonAlnumRegex)
        if (idTokens.any { it in indianDishTokens }) return true
        val nameTokens = item.name.lowercase().split(nonAlnumRegex)
        return nameTokens.any { it in indianDishTokens }
    }

    fun isHighProtein(item: FoodCatalogItem): Boolean =
        item.proteinG >= 12 ||
            (item.caloriesPerServing > 0 && (item.proteinG * 4f / item.caloriesPerServing) >= 0.25f)

    fun isObscureOrAlcohol(item: FoodCatalogItem): Boolean {
        val lower = item.name.lowercase()
        return lower.startsWith("alcoholic beverage") || lower.startsWith("babyfood")
    }

    fun formatServingSummary(servingLabel: String, servingGrams: Int): String {
        val trimmed = servingLabel.trim()
        if (trimmed.isEmpty()) return "$servingGrams g"

        // Collapse double parentheticals like "1 cocktail (2 fl oz) (60 g)" -> "1 cocktail · 60 g"
        trailingParensRegex.matchEntire(trimmed)?.let { m ->
            val base = m.groupValues[1].trim()
            val grams = m.groupValues[2].trim().lowercase().replace("g", " g").replace("  ", " ")
            return "$base · $grams"
        }

        val gramMatches = gramsParenRegex.findAll(trimmed).toList()
        if (gramMatches.isNotEmpty()) {
            val existingGrams = gramMatches.last().groupValues[1].toIntOrNull()
            if (existingGrams == servingGrams) {
                return trimmed
            }
            return trimmed
        }

        val compactCheck = trimmed.lowercase().replace(" ", "")
        if (compactCheck.contains("${servingGrams}g")) {
            return trimmed
        }

        return "$trimmed · $servingGrams g"
    }

    fun stemFoodToken(raw: String): String {
        val w = raw.trim().lowercase()
        return when {
            w.length > 4 && w.endsWith("ies") -> w.dropLast(3) + "y"
            w.length > 4 && w.endsWith("oes") -> w.dropLast(2)
            w.length > 4 && (
                w.endsWith("ches") || w.endsWith("shes") ||
                    w.endsWith("xes") || w.endsWith("zes") || w.endsWith("sses")
                ) -> w.dropLast(2)
            w.length >= 3 && w.endsWith("s") &&
                !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is") &&
                w !in shortPluralExceptions -> w.dropLast(1)
            else -> w
        }
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase()
            .split(nonAlnumRegex)
            .filter { it.isNotEmpty() }
            .map { stemFoodToken(it) }

    fun canonicalKey(text: String): String {
        val joined = tokenize(text).joinToString("")
        return stemFoodToken(joined)
    }

    private fun expandAliases(token: String): List<String> = when (token) {
        "chiken", "chickn", "chkn" -> listOf("chicken")
        "panner", "panir" -> listOf("paneer")
        "dosa", "dosai", "dhosa" -> listOf("dosa", "dosai")
        "idly", "idli" -> listOf("idli", "idly")
        "aappam", "appam", "palappam", "vellayappam" -> listOf("appam", "kallappam", "vellayappam")
        "idiyappam", "idiyapppam", "idiappam", "noolappam" -> listOf("idiyappam", "noolappam")
        "puttu", "pittu" -> listOf("puttu")
        "chutney", "chutni", "chammanthi", "chamanthi" -> listOf("chutney", "chammanthi")
        "avial", "aviyal" -> listOf("avial", "aviyal")
        "kappa", "tapioca" -> listOf("kappa", "tapioca")
        "meen" -> listOf("meen", "fish")
        "kozhi" -> listOf("kozhi", "chicken")
        "mutta" -> listOf("mutta", "egg")
        "chaya" -> listOf("chaya", "chai", "tea")
        "payar", "cherupayar" -> listOf("cherupayar", "payar", "moong")
        "upperi" -> listOf("upperi", "banana", "chips")
        "ethakka", "pazhampori" -> listOf("pazham", "pori", "banana")
        "parippuvada" -> listOf("parippu", "vada")
        "alfaham", "alfam" -> listOf("alfaham", "faham")
        "kuzhimandi", "mandi" -> listOf("mandi", "kuzhimandi")
        "thattudosa" -> listOf("thattu", "dosa")
        "pappad", "pappadam", "papad" -> listOf("pappadam", "papad")
        "stew", "ishtu" -> listOf("stew", "ishtu")
        "pulissery", "pulisseri", "moru" -> listOf("moru", "pulissery")
        "poori", "puri" -> listOf("poori", "puri")
        "biriyani", "biryani", "briyani" -> listOf("biryani", "biriyani")
        "roti", "chapati", "chapathi", "chappathi", "phulka" -> listOf("roti", "chapati", "chapathi", "phulka")
        "parota", "parotta", "porotta", "paratha" -> listOf("paratha", "parota", "parotta", "porotta")
        "curd", "yogurt", "yoghurt", "dahi" -> listOf("curd", "yogurt", "yoghurt", "dahi")
        "dal", "daal", "dhal", "lentil" -> listOf("dal", "daal", "dhal", "lentil")
        "chana", "channa", "chickpea" -> listOf("chana", "chickpea")
        "rajma" -> listOf("rajma", "kidney")
        "moong", "mung" -> listOf("moong", "mung")
        "pb" -> listOf("pb", "peanut")
        "veggie", "veggy", "veg" -> listOf("veg", "vegetable")
        "avacado" -> listOf("avocado")
        "brocoli" -> listOf("broccoli")
        "omlet", "omlette", "omelet", "omelette" -> listOf("omelette", "omelet")
        else -> listOf(token)
    }

    private fun damerauLevenshteinAtMost(a: String, b: String, maxDist: Int): Int {
        if (a == b) return 0
        if (abs(a.length - b.length) > maxDist) return maxDist + 1
        val m = a.length
        val n = b.length
        if (m == 0) return if (n <= maxDist) n else maxDist + 1
        if (n == 0) return if (m <= maxDist) m else maxDist + 1

        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var value = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost,
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    value = minOf(value, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDist) return maxDist + 1
        }
        return dp[m][n]
    }

    fun buildIndex(catalog: List<FoodCatalogItem>): FoodSearchIndex {
        val entries = catalog.map { item ->
            val nameLower = item.name.lowercase()
            val nameTokens = tokenize(nameLower)
            val nameCanonical = nameTokens.joinToString("").let { stemFoodToken(it) }
            val boundaryCompounds = buildSet {
                if (nameCanonical.isNotEmpty()) add(nameCanonical)
                val maxSpan = if (nameTokens.size <= 5) 3 else 2
                for (start in nameTokens.indices) {
                    val sb = StringBuilder(nameTokens[start])
                    for (end in (start + 1) until minOf(nameTokens.size, start + maxSpan)) {
                        sb.append(nameTokens[end])
                        val joined = sb.toString()
                        add(joined)
                        add(stemFoodToken(joined))
                    }
                }
            }
            IndexedFoodItem(
                item = item,
                nameLower = nameLower,
                nameTokens = nameTokens,
                boundaryCompounds = boundaryCompounds,
                nameCanonical = nameCanonical,
            )
        }
        return FoodSearchIndex(entries)
    }

    private fun matchesWordBoundary(token: String, entry: IndexedFoodItem): Boolean =
        entry.nameTokens.any { it.startsWith(token) } ||
            (token.length >= 4 && entry.boundaryCompounds.any { it.startsWith(token) })

    fun search(
        index: FoodSearchIndex,
        query: String,
        mealType: MealType,
        recentFoodNames: List<String> = emptyList(),
        frequentMealFoodNames: List<String> = emptyList(),
    ): List<FoodCatalogItem> {
        val frequentRankByKey = buildMap<String, Int> {
            frequentMealFoodNames.forEachIndexed { idx, name ->
                val key = canonicalKey(name)
                if (key.isNotEmpty() && key !in this) put(key, idx)
            }
        }
        val recentRankByKey = buildMap<String, Int> {
            recentFoodNames.forEachIndexed { idx, name ->
                val key = canonicalKey(name)
                if (key.isNotEmpty() && key !in this) put(key, idx)
            }
        }
        val qLower = query.trim().lowercase()
        if (qLower.isEmpty()) {
            return index.entries
                .sortedWith(
                    compareBy<IndexedFoodItem>(
                        { entry ->
                            when {
                                entry.nameCanonical in frequentRankByKey -> 0
                                entry.nameCanonical in recentRankByKey -> 1
                                isCuratedStaple(entry.item) && mealType in entry.item.suggestedMeals -> 2
                                isCuratedStaple(entry.item) -> 3
                                !isObscureOrAlcohol(entry.item) && mealType in entry.item.suggestedMeals -> 4
                                !isObscureOrAlcohol(entry.item) -> 5
                                else -> 6
                            }
                        },
                        { frequentRankByKey[it.nameCanonical] ?: Int.MAX_VALUE },
                        { recentRankByKey[it.nameCanonical] ?: Int.MAX_VALUE },
                        { it.nameLower },
                    ),
                )
                .map { it.item }
        }

        val qTokens = tokenize(qLower)
        val qCanonical = canonicalKey(qLower)
        val expandedGroups = qTokens.map { expandAliases(it) }

        data class ScoredFood(
            val entry: IndexedFoodItem,
            val tier: Int,
            val frequentRank: Int,
            val recentRank: Int,
            val curated: Boolean,
            val recommended: Boolean,
        )

        return index.entries
            .mapNotNull { entry ->
                val tier = when {
                    entry.nameCanonical == qCanonical ||
                        entry.nameLower.startsWith(qLower) ||
                        (qCanonical.length >= 2 && entry.nameCanonical.startsWith(qCanonical)) -> 0

                    qCanonical.isNotEmpty() && (
                        entry.nameTokens.any { it == qCanonical || it.startsWith(qCanonical) } ||
                            (qCanonical.length >= 4 && entry.boundaryCompounds.any { it == qCanonical || it.startsWith(qCanonical) })
                        ) -> 1

                    expandedGroups.isNotEmpty() && expandedGroups.all { group ->
                        group.any { alias -> matchesWordBoundary(alias, entry) }
                    } -> 2

                    qCanonical.length >= 4 && qTokens.isNotEmpty() && qTokens.all { t ->
                        if (t.length < 4) {
                            matchesWordBoundary(t, entry)
                        } else {
                            val maxD = if (t.length >= 7) 2 else 1
                            matchesWordBoundary(t, entry) || entry.nameTokens.any { nt ->
                                damerauLevenshteinAtMost(t, nt, maxD) <= maxD
                            }
                        }
                    } -> 3

                    else -> null
                }
                tier?.let {
                    ScoredFood(
                        entry = entry,
                        tier = it,
                        frequentRank = frequentRankByKey[entry.nameCanonical] ?: Int.MAX_VALUE,
                        recentRank = recentRankByKey[entry.nameCanonical] ?: Int.MAX_VALUE,
                        curated = isCuratedStaple(entry.item),
                        recommended = mealType in entry.item.suggestedMeals,
                    )
                }
            }
            .sortedWith(
                compareBy<ScoredFood>(
                    { it.tier },
                    { it.frequentRank },
                    { it.recentRank },
                    { if (it.curated) 0 else 1 },
                    { if (it.recommended) 0 else 1 },
                    { it.entry.item.name.length },
                    { it.entry.nameLower },
                ),
            )
            .map { it.entry.item }
    }
}

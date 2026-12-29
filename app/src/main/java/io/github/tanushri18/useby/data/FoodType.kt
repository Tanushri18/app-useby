package io.github.tanushri18.useby.data

/** Decides which drawing stands on the shelf and where the food is usually kept. */
enum class FoodType(val usualLocation: StorageLocation) {
    MILK(StorageLocation.FRIDGE),
    YOGURT(StorageLocation.FRIDGE),
    EGGS(StorageLocation.FRIDGE),
    GREENS(StorageLocation.FRIDGE),
    FROZEN(StorageLocation.FREEZER),
    PASTA(StorageLocation.CUPBOARD),
    JAR(StorageLocation.CUPBOARD),
    BOX(StorageLocation.CUPBOARD),
    ;

    companion object {
        // Order matters: "milk chocolate" is a box and "frozen spinach" is frozen.
        private val keywords = listOf(
            JAR to "spreads?|jams?|sauces?|passata|honeys?|pickles?|pickled",
            BOX to "chocolates?|biscuits?|cookies|snacks|cheeses?",
            FROZEN to "frozen|ice creams?",
            EGGS to "eggs?",
            YOGURT to "yogh?urts?",
            MILK to "milks?|creams?|juices?",
            GREENS to "vegetables?|fruits?|salads?|spinach|lettuce",
            PASTA to "pastas?|spaghetti|noodles?|rices?",
        ).map { (type, words) -> type to Regex("\\b($words)\\b", RegexOption.IGNORE_CASE) }

        fun guess(name: String, categories: String? = null): FoodType {
            val text = categories?.takeIf { it.isNotBlank() } ?: name
            return keywords.firstOrNull { (_, pattern) -> pattern.containsMatchIn(text) }?.first ?: BOX
        }
    }
}

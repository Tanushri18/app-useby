package io.github.tanushri18.useby.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** What Open Food Facts knows about a barcode. Any field except the barcode can be missing. */
@Entity(tableName = "products")
data class Product(
    @PrimaryKey val barcode: String,
    val name: String,
    val description: String? = null,
    val brand: String? = null,
    val packageSize: String? = null,
    val servingSize: String? = null,
    val imageUrl: String? = null,
    /** "a" to "e". */
    val nutriScore: String? = null,
    /** 1 (unprocessed) to 4 (ultra-processed). */
    val novaGroup: Int? = null,
    val ingredients: String? = null,
    val allergens: String? = null,
    val traces: String? = null,
    val labels: String? = null,
    val categories: String? = null,
    @Embedded val nutrition: Nutrition = Nutrition(),
)

/** Amounts per 100 g or 100 ml. Grams, except for energy. */
data class Nutrition(
    val energyKcal: Double? = null,
    val fat: Double? = null,
    val saturatedFat: Double? = null,
    val carbohydrates: Double? = null,
    val sugars: Double? = null,
    val fibre: Double? = null,
    val protein: Double? = null,
    val salt: Double? = null,
)

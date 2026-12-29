package io.github.tanushri18.useby.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import retrofit2.http.GET
import retrofit2.http.Path

interface OpenFoodFactsApi {
    @GET("api/v2/product/{barcode}.json?fields=$FIELDS")
    suspend fun product(@Path("barcode") barcode: String): ProductResponse

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"
        private const val FIELDS = "product_name,generic_name,brands,quantity,serving_size," +
            "image_front_url,nutriscore_grade,nova_group,ingredients_text,allergens_tags," +
            "traces_tags,labels_tags,categories_tags,nutriments"
    }
}

@Serializable
data class ProductResponse(val product: ProductDto? = null)

// The data is entered by volunteers, so numbers can arrive as text and objects as empty lists.
// Those fields are read as raw JSON to keep one odd value from failing the whole product.
@Serializable
data class ProductDto(
    @SerialName("product_name") val name: String? = null,
    @SerialName("generic_name") val genericName: String? = null,
    val brands: String? = null,
    val quantity: String? = null,
    @SerialName("serving_size") val servingSize: String? = null,
    @SerialName("image_front_url") val imageUrl: String? = null,
    @SerialName("nutriscore_grade") val nutriScore: String? = null,
    @SerialName("nova_group") val novaGroup: JsonElement? = null,
    @SerialName("ingredients_text") val ingredients: String? = null,
    @SerialName("allergens_tags") val allergens: List<String>? = null,
    @SerialName("traces_tags") val traces: List<String>? = null,
    @SerialName("labels_tags") val labels: List<String>? = null,
    @SerialName("categories_tags") val categories: List<String>? = null,
    val nutriments: JsonElement? = null,
)

fun ProductDto.toProduct(barcode: String): Product {
    fun per100(key: String) = (nutriments as? JsonObject)?.get("${key}_100g").asDouble()
    return Product(
        barcode = barcode,
        name = name.clean() ?: genericName.clean() ?: brands.clean().orEmpty(),
        description = genericName.clean(),
        brand = brands.clean(),
        packageSize = quantity.clean(),
        servingSize = servingSize.clean(),
        imageUrl = imageUrl.clean()?.takeIf { it.startsWith("https://") },
        nutriScore = nutriScore?.lowercase()?.takeIf { it in listOf("a", "b", "c", "d", "e") },
        novaGroup = novaGroup.asDouble()?.toInt()?.takeIf { it in 1..4 },
        ingredients = ingredients.clean(),
        allergens = allergens.readable(),
        traces = traces.readable(),
        labels = labels.readable(),
        categories = categories.readable(),
        nutrition = Nutrition(
            energyKcal = per100("energy-kcal"),
            fat = per100("fat"),
            saturatedFat = per100("saturated-fat"),
            carbohydrates = per100("carbohydrates"),
            sugars = per100("sugars"),
            fibre = per100("fiber"),
            protein = per100("proteins"),
            salt = per100("salt"),
        ),
    )
}

private fun JsonElement?.asDouble() = (this as? JsonPrimitive)?.doubleOrNull

private fun String?.clean() = this?.trim()?.takeIf { it.isNotEmpty() }

/** Turns ["en:sweet-spreads"] into "Sweet spreads". Tags without an English name are left out. */
private fun List<String>?.readable() = orEmpty()
    .filter { it.startsWith("en:") }
    .joinToString { tag -> tag.removePrefix("en:").replace('-', ' ').replaceFirstChar(Char::uppercase) }
    .clean()

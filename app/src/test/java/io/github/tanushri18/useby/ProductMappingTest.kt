package io.github.tanushri18.useby

import io.github.tanushri18.useby.data.ProductResponse
import io.github.tanushri18.useby.data.toProduct
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun parse(text: String) = json.decodeFromString<ProductResponse>(text).product

    @Test
    fun `reads every detail of a complete product`() {
        val product = parse(
            """{"status":1,"product":{"product_name":" Nutella ","generic_name":"Hazelnut spread",
            "brands":"Ferrero","quantity":"400 g","image_front_url":"https://example.test/a.jpg",
            "nutriscore_grade":"e","nova_group":4,"ingredients_text":"sugar, palm oil",
            "allergens_tags":["en:milk","en:nuts"],"labels_tags":["en:no-gluten","fr:triman"],
            "categories_tags":["en:sweet-spreads"],
            "nutriments":{"energy-kcal_100g":539,"fat_100g":30.9,"salt_100g":"0.107","fat_unit":"g"}}}""",
        )!!.toProduct("3017620422003")

        assertEquals("Nutella", product.name)
        assertEquals("Hazelnut spread", product.description)
        assertEquals("e", product.nutriScore)
        assertEquals(4, product.novaGroup)
        assertEquals("Milk, Nuts", product.allergens)
        assertEquals("No gluten", product.labels)
        assertEquals("Sweet spreads", product.categories)
        assertEquals(539.0, product.nutrition.energyKcal!!, 0.0)
        assertEquals(0.107, product.nutrition.salt!!, 0.0)
        assertNull(product.nutrition.fibre)
    }

    @Test
    fun `copes with missing and malformed values`() {
        val product = parse(
            """{"product":{"product_name":"","brands":"Acme","nova_group":"","nutriscore_grade":"unknown",
            "image_front_url":"http://example.test/a.jpg","nutriments":[]}}""",
        )!!.toProduct("1")

        assertEquals("Acme", product.name)
        assertNull(product.novaGroup)
        assertNull(product.nutriScore)
        assertNull(product.imageUrl)
        assertNull(product.allergens)
        assertNull(product.nutrition.fat)
    }

    @Test
    fun `an unknown barcode has no product`() {
        assertNull(parse("""{"code":"1","status":0,"status_verbose":"no code or invalid code"}"""))
    }
}

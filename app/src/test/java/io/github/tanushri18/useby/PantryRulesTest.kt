package io.github.tanushri18.useby

import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.data.Urgency
import io.github.tanushri18.useby.data.matching
import io.github.tanushri18.useby.data.splitByShelf
import io.github.tanushri18.useby.data.urgencyOf
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PantryRulesTest {
    private val today = LocalDate.of(2026, 12, 29)

    private fun item(name: String, days: Long, location: StorageLocation = StorageLocation.FRIDGE) = PantryItem(
        barcode = null,
        name = name,
        useBy = today.plusDays(days),
        quantity = 1,
        location = location,
        foodType = FoodType.BOX,
        addedOn = today,
    )

    @Test
    fun `urgency changes after tomorrow and after a week`() {
        assertEquals(Urgency.NOW, urgencyOf(-3))
        assertEquals(Urgency.NOW, urgencyOf(1))
        assertEquals(Urgency.SOON, urgencyOf(2))
        assertEquals(Urgency.SOON, urgencyOf(7))
        assertEquals(Urgency.LATER, urgencyOf(8))
    }

    @Test
    fun `the shelf holds expired items and this week's items`() {
        val (shelf, later) = listOf(item("Old", -1), item("Milk", 1), item("Ham", 7), item("Eggs", 8))
            .splitByShelf(today)

        assertEquals(listOf("Old", "Milk", "Ham"), shelf.map { it.name })
        assertEquals(listOf("Eggs"), later.map { it.name })
    }

    @Test
    fun `search ignores case and combines with location`() {
        val items = listOf(item("Oat milk", 1), item("Milk", 2, StorageLocation.CUPBOARD), item("Eggs", 3))

        assertEquals(2, items.matching(" MILK ", null).size)
        assertEquals(listOf("Oat milk"), items.matching("milk", StorageLocation.FRIDGE).map { it.name })
        assertEquals(3, items.matching("", null).size)
    }

    @Test
    fun `food type is guessed from categories first, then the name`() {
        assertEquals(FoodType.JAR, FoodType.guess("Nutella", "Breakfasts, Sweet spreads"))
        assertEquals(FoodType.BOX, FoodType.guess("Bar", "Milk chocolates"))
        assertEquals(FoodType.FROZEN, FoodType.guess("Frozen spinach"))
        assertEquals(FoodType.MILK, FoodType.guess("Semi-skimmed milk"))
        assertEquals(FoodType.EGGS, FoodType.guess("6 eggs"))
        assertEquals(FoodType.BOX, FoodType.guess("Eggplant dip"))
    }
}

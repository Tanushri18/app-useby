package io.github.tanushri18.useby

import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.ui.edit.ItemForm
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemFormTest {
    @Test
    fun `a blank name or no date is missing`() {
        assertTrue(ItemForm(name = "  ").nameMissing)
        assertTrue(ItemForm(name = "Milk").dateMissing)
        assertFalse(ItemForm(name = "Milk", useBy = LocalDate.of(2026, 12, 30)).run { nameMissing || dateMissing })
    }

    @Test
    fun `the location follows the food until someone chooses`() {
        assertEquals(StorageLocation.FRIDGE, ItemForm(name = "Milk").location)
        assertEquals(StorageLocation.CUPBOARD, ItemForm(name = "Pasta").location)
        assertEquals(StorageLocation.FREEZER, ItemForm(name = "Milk", chosenLocation = StorageLocation.FREEZER).location)
    }
}

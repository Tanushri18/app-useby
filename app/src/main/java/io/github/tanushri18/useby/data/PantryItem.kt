package io.github.tanushri18.useby.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class StorageLocation { FRIDGE, FREEZER, CUPBOARD }

enum class ItemStatus { ACTIVE, USED, WASTED }

@Entity(tableName = "pantry_items")
data class PantryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Links to [Product]. Null for items added by hand. */
    val barcode: String?,
    val name: String,
    val useBy: LocalDate,
    val quantity: Int,
    val location: StorageLocation,
    val foodType: FoodType,
    val status: ItemStatus = ItemStatus.ACTIVE,
    val addedOn: LocalDate,
    val finishedOn: LocalDate? = null,
)

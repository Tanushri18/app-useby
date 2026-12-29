package io.github.tanushri18.useby.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.PantryRepository
import io.github.tanushri18.useby.data.ProductRepository
import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.ui.EditRoute
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemForm(
    val name: String = "",
    val useBy: LocalDate? = null,
    val quantity: Int = 1,
    /** Null until chosen, so the usual place for this food can be suggested. */
    val chosenLocation: StorageLocation? = null,
    val categories: String? = null,
    val showErrors: Boolean = false,
) {
    val foodType get() = FoodType.guess(name, categories)
    val location get() = chosenLocation ?: foodType.usualLocation
    val nameMissing get() = name.isBlank()
    val dateMissing get() = useBy == null
}

@HiltViewModel
class EditItemViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val pantry: PantryRepository,
    private val products: ProductRepository,
) : ViewModel() {
    private val route = savedState.toRoute<EditRoute>()
    private var original: PantryItem? = null
    private var saving = false

    val isNew = route.itemId == 0L

    private val _form = MutableStateFlow(ItemForm())
    val form = _form.asStateFlow()

    init {
        viewModelScope.launch {
            val item = if (isNew) null else pantry.observe(route.itemId).first()
            original = item
            val product = (item?.barcode ?: route.barcode)?.let { products.saved(it) }
            _form.value = ItemForm(
                name = item?.name ?: product?.name.orEmpty(),
                useBy = item?.useBy,
                quantity = item?.quantity ?: 1,
                chosenLocation = item?.location,
                categories = product?.categories,
            )
        }
    }

    fun edit(change: ItemForm.() -> ItemForm) = _form.update(change)

    fun save(onSaved: () -> Unit) {
        val form = _form.value
        val useBy = form.useBy
        if (form.nameMissing || useBy == null) {
            edit { copy(showErrors = true) }
            return
        }
        if (saving) return
        saving = true
        viewModelScope.launch {
            pantry.save(
                (original ?: PantryItem(
                    barcode = route.barcode,
                    name = "",
                    useBy = useBy,
                    quantity = 1,
                    location = form.location,
                    foodType = form.foodType,
                    addedOn = LocalDate.now(),
                )).copy(
                    name = form.name.trim(),
                    useBy = useBy,
                    quantity = form.quantity,
                    location = form.location,
                    foodType = form.foodType,
                ),
            )
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            pantry.delete(route.itemId)
            onDeleted()
        }
    }
}

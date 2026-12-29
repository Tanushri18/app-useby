package io.github.tanushri18.useby.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanushri18.useby.data.ItemStatus
import io.github.tanushri18.useby.data.LookupResult
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.PantryRepository
import io.github.tanushri18.useby.data.Product
import io.github.tanushri18.useby.data.ProductRepository
import io.github.tanushri18.useby.ui.ItemRoute
import io.github.tanushri18.useby.ui.ProductRoute
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemDetails(val item: PantryItem, val product: Product?)

@HiltViewModel
class ItemViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val pantry: PantryRepository,
    products: ProductRepository,
) : ViewModel() {
    private val id = savedState.toRoute<ItemRoute>().id

    /** Null while loading. */
    val details: StateFlow<ItemDetails?> = pantry.observe(id)
        .map { item -> item?.let { ItemDetails(it, it.barcode?.let { code -> products.saved(code) }) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun finish(status: ItemStatus, onDone: () -> Unit) {
        viewModelScope.launch {
            pantry.finish(id, status)
            onDone()
        }
    }
}

@HiltViewModel
class ProductViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val products: ProductRepository,
) : ViewModel() {
    val barcode = savedState.toRoute<ProductRoute>().barcode

    private val _result = MutableStateFlow<LookupResult?>(null)

    /** Null while looking up. */
    val result = _result.asStateFlow()

    init {
        lookUp()
    }

    fun lookUp() {
        _result.value = null
        viewModelScope.launch { _result.value = products.lookUp(barcode) }
    }
}

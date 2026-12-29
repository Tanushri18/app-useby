package io.github.tanushri18.useby.ui.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.PantryRepository
import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.data.matching
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PantryUiState(
    val loading: Boolean = true,
    val items: List<PantryItem> = emptyList(),
    val total: Int = 0,
    val counts: Map<StorageLocation, Int> = emptyMap(),
    val location: StorageLocation? = null,
    val query: String = "",
)

@HiltViewModel
class PantryViewModel @Inject constructor(private val pantry: PantryRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val location = MutableStateFlow<StorageLocation?>(null)

    val state: StateFlow<PantryUiState> = combine(pantry.active, query, location) { items, query, location ->
        PantryUiState(
            loading = false,
            items = items.matching(query, location),
            total = items.size,
            counts = items.groupingBy { it.location }.eachCount(),
            location = location,
            query = query,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PantryUiState())

    fun search(text: String) {
        query.value = text
    }

    fun show(place: StorageLocation?) {
        location.value = place
    }

    fun putBack(id: Long) {
        viewModelScope.launch { pantry.putBack(id) }
    }
}

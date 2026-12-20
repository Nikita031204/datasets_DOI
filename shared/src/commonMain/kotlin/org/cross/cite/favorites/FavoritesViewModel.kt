package org.cross.cite.favorites

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.cross.cite.data.LocalDoiStore
import org.cross.cite.domain.DoiRecord

@Immutable
data class FavoritesState(val records: ImmutableList<DoiRecord>, val busy: Boolean = false, val failed: Boolean = false)

class FavoritesViewModel(private val local: LocalDoiStore) : ViewModel() {
    private val _state = MutableStateFlow(FavoritesState(local.favorites().toPersistentList()))
    val state = _state.asStateFlow()
    fun toggle(record: DoiRecord) {
        if (_state.value.busy) return
        val previous = _state.value.records
        val records = if (previous.any { it.doi == record.doi }) previous.filterNot { it.doi == record.doi } else previous + record
        _state.value = FavoritesState(previous, busy = true)
        viewModelScope.launch {
            try {
                local.saveFavorites(records)
                _state.value = FavoritesState(records.toPersistentList())
            } catch (cancelled: CancellationException) { throw cancelled }
              catch (_: Throwable) { _state.value = FavoritesState(previous, failed = true) }
        }
    }
}

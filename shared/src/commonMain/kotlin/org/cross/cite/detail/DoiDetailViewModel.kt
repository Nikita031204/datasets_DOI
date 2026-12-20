package org.cross.cite.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.cross.cite.Screen
import org.cross.cite.domain.DoiRepository
import org.cross.cite.domain.LoadException
import org.cross.cite.ui.model.toDetailUi
import org.cross.cite.ui.navigation.Navigator

class DoiDetailViewModel(
    private val doi: String,
    private val navigator: Navigator,
    private val repository: DoiRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<DoiDetailState>(DoiDetailState.Loading)
    val state: StateFlow<DoiDetailState> = _state.asStateFlow()
    private var request: Job? = null
    private var loadedRecord: org.cross.cite.domain.DoiRecord? = null

    fun toggleFavorite(favorites: org.cross.cite.favorites.FavoritesViewModel) { loadedRecord?.let(favorites::toggle) }

    init { load() }

    private fun load() {
        request?.cancel()
        _state.value = DoiDetailState.Loading
        request = viewModelScope.launch {
            try {
                val record = repository.getDoi(doi)
                loadedRecord = record
                _state.value = withContext(Dispatchers.Default) {
                    record?.let { DoiDetailState.Content(it.toDetailUi()) }
                        ?: DoiDetailState.NotFound(doi)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: LoadException) {
                _state.value = DoiDetailState.Error
            }
        }
    }

    fun onIntent(intent: DoiDetailIntent) {
        when (intent) {
            is DoiDetailIntent.RelatedClicked -> navigator.open(Screen.Detail(intent.doi))
            DoiDetailIntent.RetryClicked -> load()
        }
    }
}

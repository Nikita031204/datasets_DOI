package org.cross.cite.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.cross.cite.Screen
import org.cross.cite.domain.DoiRepository
import org.cross.cite.domain.LoadException
import org.cross.cite.ui.model.toCardsUi
import org.cross.cite.ui.navigation.Navigator

class DoiListViewModel(
    private val navigator: Navigator,
    private val repository: DoiRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(DoiListState())
    val state: StateFlow<DoiListState> = _state.asStateFlow()
    private var request: Job? = null
    private var generation = 0
    private var currentPage = 0

    init { loadFirstPage("") }

    fun onIntent(intent: DoiListIntent) {
        when (intent) {
            is DoiListIntent.CardClicked -> navigator.open(Screen.Detail(intent.doi))
            is DoiListIntent.SearchQueryChanged -> loadFirstPage(intent.query, debounce = true)
            DoiListIntent.RetryClicked -> loadFirstPage(_state.value.searchQuery)
            DoiListIntent.NextPageRequested -> loadNextPage()
        }
    }

    private fun loadFirstPage(query: String, debounce: Boolean = false) {
        request?.cancel()
        val requestGeneration = ++generation
        currentPage = 0
        _state.value = DoiListState(searchQuery = query)
        request = viewModelScope.launch {
            try {
                if (debounce) delay(350)
                val page = repository.getPage(query = query)
                val cards = withContext(Dispatchers.Default) { page.records.toCardsUi().toPersistentList() }
                if (requestGeneration != generation) return@launch
                currentPage = page.page
                _state.value = DoiListState(
                    items = cards,
                    total = page.total,
                    searchQuery = query,
                    phase = DoiListPhase.Content,
                    hasMore = page.hasMore,
                    fromCache = page.fromCache,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: LoadException) {
                if (requestGeneration == generation) {
                    _state.update { it.copy(phase = DoiListPhase.Error) }
                }
            }
        }
    }

    private fun loadNextPage() {
        val previous = _state.value
        if (previous.phase != DoiListPhase.Content || !previous.hasMore || request?.isActive == true) return
        val requestGeneration = generation
        _state.update { it.copy(pagePhase = DoiPagePhase.Loading) }
        request = viewModelScope.launch {
            try {
                val page = repository.getPage(currentPage + 1, previous.searchQuery)
                val cards = withContext(Dispatchers.Default) {
                    (previous.items + page.records.toCardsUi()).distinctBy { it.doi }.toPersistentList()
                }
                if (requestGeneration != generation) return@launch
                currentPage = page.page
                _state.update { it.copy(
                    items = cards,
                    total = page.total,
                    hasMore = page.hasMore,
                    fromCache = previous.fromCache || page.fromCache,
                    pagePhase = DoiPagePhase.Idle,
                ) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: LoadException) {
                if (requestGeneration == generation) {
                    _state.update { it.copy(pagePhase = DoiPagePhase.Error) }
                }
            }
        }
    }
}

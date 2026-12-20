package org.cross.cite.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.cross.cite.Screen
import org.cross.cite.detail.*
import org.cross.cite.favorites.FavoritesViewModel
import org.cross.cite.list.*
import org.cross.cite.resources.*
import org.cross.cite.ui.model.toCardUi
import org.cross.cite.ui.screens.detail.DoiDetailScreen
import org.cross.cite.ui.screens.list.DoiListScreen
import org.cross.cite.ui.screens.list.DoiCard
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppNavDisplay(
    backStack: List<Screen>,
    onBack: () -> Unit,
    listViewModelFactory: DoiListViewModelFactory,
    detailViewModelFactory: DoiDetailViewModelFactory,
    favorites: FavoritesViewModel,
    open: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val list: DoiListViewModel = viewModel(factory = listViewModelFactory)
    val listState by list.state.collectAsStateWithLifecycle()
    val favoriteState by favorites.state.collectAsStateWithLifecycle()
    val scrollState = rememberLazyListState()
    @Composable
    fun catalog(modifier: Modifier) {
        DoiListScreen(listState, list::onIntent, modifier, scrollState)
    }

    @Composable
    fun content(modifier: Modifier, wide: Boolean) {
        NavDisplay(
            backStack = backStack,
            onBack = onBack,
            modifier = modifier,
            entryProvider = entryProvider {
                entry<Screen.List> {
                    if (wide) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(Res.string.select_record))
                        }
                    } else {
                        catalog(Modifier.fillMaxSize())
                    }
                }
                entry<Screen.Favorites> {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (favoriteState.records.isEmpty()) {
                            item { Text(stringResource(Res.string.favorite_empty)) }
                        }
                        items(favoriteState.records, key = { it.doi }) { record ->
                            DoiCard(
                                record.toCardUi(),
                                { open(Screen.Detail(record.doi)) },
                                Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                entry<Screen.Detail> { screen ->
                    key(screen.doi) {
                        val detail: DoiDetailViewModel = viewModel(
                            key = "detail-${screen.doi}",
                            factory = detailViewModelFactory,
                            extras = DoiDetailViewModelFactory.extrasFor(screen.doi),
                        )
                        val detailState by detail.state.collectAsStateWithLifecycle()
                        Column(Modifier.fillMaxSize()) {
                            val record = (detailState as? DoiDetailState.Content)?.record
                            if (record != null) {
                                val selected = favoriteState.records.any { it.doi == record.doi }
                                IconButton(
                                    enabled = !favoriteState.busy,
                                    onClick = { detail.toggleFavorite(favorites) },
                                ) {
                                    Icon(
                                        painterResource(if (selected) Res.drawable.ic_star else Res.drawable.ic_star_outline),
                                        stringResource(if (selected) Res.string.favorite_remove else Res.string.favorite_add),
                                    )
                                }
                            }
                            if (favoriteState.failed) Text(stringResource(Res.string.storage_error))
                            DoiDetailScreen(detailState, detail::onIntent, Modifier.weight(1f))
                        }
                    }
                }
            },
        )
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth >= 840.dp) {
            Row(Modifier.fillMaxSize()) {
                catalog(Modifier.weight(0.4f).fillMaxHeight())
                VerticalDivider()
                content(Modifier.weight(0.6f).fillMaxHeight(), wide = true)
            }
        } else {
            content(Modifier.fillMaxSize(), wide = false)
        }
    }
}

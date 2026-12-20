package org.cross.cite.ui.screens.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.cross.cite.list.DoiListIntent
import org.cross.cite.list.DoiListPhase
import org.cross.cite.list.DoiPagePhase
import org.cross.cite.list.DoiListState
import org.cross.cite.resources.saved_data
import org.cross.cite.resources.Res
import org.cross.cite.resources.action_load_more
import org.cross.cite.resources.action_retry
import org.cross.cite.resources.list_empty
import org.cross.cite.resources.list_total
import org.cross.cite.resources.network_error
import org.cross.cite.resources.network_loading
import org.cross.cite.resources.search_no_results
import org.cross.cite.resources.search_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
fun DoiListScreen(
    state: DoiListState,
    onIntent: (DoiListIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: LazyListState = rememberLazyListState(),
) {
    LazyColumn(
        state = scrollState,
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "search") {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { onIntent(DoiListIntent.SearchQueryChanged(it)) },
                placeholder = { Text(stringResource(Res.string.search_placeholder)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        when (state.phase) {
            DoiListPhase.Loading -> item(key = "loading") {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(stringResource(Res.string.network_loading))
                }
            }
            DoiListPhase.Error -> item(key = "error") {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(Res.string.network_error))
                    TextButton(onClick = { onIntent(DoiListIntent.RetryClicked) }) {
                        Text(stringResource(Res.string.action_retry))
                    }
                }
            }
            DoiListPhase.Content -> {
                if (state.fromCache) item(key = "cached") { Text(stringResource(Res.string.saved_data)) }
                if (state.items.isEmpty()) {
                    item(key = "empty") {
                        Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(if (state.searchQuery.isBlank()) Res.string.list_empty else Res.string.search_no_results))
                        }
                    }
                } else {
                    item(key = "total") {
                        Text(
                            stringResource(Res.string.list_total, state.total),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.items, key = { it.doi }) { item ->
                        DoiCard(item, onClick = { onIntent(DoiListIntent.CardClicked(item.doi)) }, modifier = Modifier.fillMaxWidth())
                    }
                    if (state.hasMore) item(key = "next_page") {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (state.pagePhase == DoiPagePhase.Loading) {
                                CircularProgressIndicator()
                            } else {
                                if (state.pagePhase == DoiPagePhase.Error) Text(stringResource(Res.string.network_error))
                                TextButton(onClick = { onIntent(DoiListIntent.NextPageRequested) }) {
                                    Text(stringResource(if (state.pagePhase == DoiPagePhase.Error) Res.string.action_retry else Res.string.action_load_more))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

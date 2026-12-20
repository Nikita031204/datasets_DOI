package org.cross.cite

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.cross.cite.data.DoiRepositoryImpl
import org.cross.cite.data.LocalDoiStore
import org.cross.cite.detail.DoiDetailViewModelFactory
import org.cross.cite.favorites.FavoritesViewModel
import org.cross.cite.list.DoiListViewModelFactory
import org.cross.cite.platform.KeyValueStore
import org.cross.cite.resources.*
import org.cross.cite.ui.components.AppScaffold
import org.cross.cite.ui.locale.AppLanguage
import org.cross.cite.ui.locale.ProvideAppLocale
import org.cross.cite.ui.navigation.AppNavDisplay
import org.cross.cite.ui.navigation.Navigator
import org.cross.cite.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val THEME_KEY = "doi.theme"
private const val LANGUAGE_KEY = "doi.language"

@Composable
fun App() {
    val store = remember { KeyValueStore() }
    val local = remember { LocalDoiStore(store) }
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(store.get(THEME_KEY)?.toBooleanStrictOrNull() ?: systemDark) }
    var language by remember { mutableStateOf(AppLanguage.entries.firstOrNull { it.tag == store.get(LANGUAGE_KEY) } ?: AppLanguage.fromSystem()) }
    var storageFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val mutex = remember { Mutex() }
    fun save(key: String, value: String) {
        scope.launch {
            try { withContext(Dispatchers.Default) { mutex.withLock { store.put(key, value) } } }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Throwable) { storageFailed = true }
        }
    }
    val repository = remember { DoiRepositoryImpl(local) }
    val navigator = remember { Navigator() }
    DisposableEffect(repository, navigator) { onDispose { repository.close(); navigator.close() } }
    val listFactory = remember { DoiListViewModelFactory(navigator, repository) }
    val detailFactory = remember { DoiDetailViewModelFactory(navigator, repository) }
    val favorites: FavoritesViewModel = viewModel { FavoritesViewModel(local) }
    val backStack by navigator.backStack.collectAsStateWithLifecycle()
    AppTheme(darkTheme) {
        ProvideAppLocale(language) {
            AppScaffold(
                onBack = navigator::back.takeIf { backStack.size > 1 },
                actions = {
                    TextButton(onClick = { navigator.open(Screen.Favorites) }) { Text(stringResource(Res.string.favorites)) }
                    val description = stringResource(Res.string.action_toggle_language)
                    TextButton(
                        onClick = { language = language.next(); save(LANGUAGE_KEY, language.tag) },
                        modifier = Modifier.semantics { contentDescription = description },
                    ) { Text(stringResource(Res.string.language_badge)) }
                    IconButton(onClick = { darkTheme = !darkTheme; save(THEME_KEY, darkTheme.toString()) }) {
                        Icon(painterResource(Res.drawable.ic_theme), stringResource(Res.string.action_toggle_theme))
                    }
                },
            ) { modifier ->
                androidx.compose.foundation.layout.Column(modifier) {
                    if (storageFailed) Text(stringResource(Res.string.storage_error))
                    AppNavDisplay(backStack, navigator::back, listFactory, detailFactory, favorites, navigator::open, Modifier.weight(1f))
                }
            }
        }
    }
}

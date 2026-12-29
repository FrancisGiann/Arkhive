package mihon.readingapp.discovery

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.domain.discovery.CatalogQuery
import mihon.domain.discovery.CatalogFocus
import mihon.readingapp.navigation.BuyTab
import mihon.readingapp.novels.NovelItem
import mihon.readingapp.novels.NovelSource
import mihon.readingapp.novels.currentNovelSources

internal data class NovelSearchResult(
    val source: NovelSource,
    val titles: List<NovelItem>? = null,
    val error: String? = null,
)

@Composable
internal fun rememberNovelSourceSearch(query: String): List<NovelSearchResult> {
    val registry = currentNovelSources()
    val sources by registry.availableState.collectAsStateWithLifecycle()
    val term = query.trim().take(120)
    var results by remember(term, sources) {
        mutableStateOf(if (term.isBlank()) emptyList() else sources.map { NovelSearchResult(it) })
    }
    LaunchedEffect(term, sources) {
        if (term.isBlank()) return@LaunchedEffect
        val requests = Semaphore(4)
        supervisorScope {
            sources.forEach { source ->
                launch {
                    val result = try {
                        val page = requests.withPermit {
                            withTimeoutOrNull(25_000) {
                                withContext(Dispatchers.IO) { source.catalog(1, term, null) }
                            }
                        }
                        if (page == null) NovelSearchResult(source, error = "Source search timed out")
                        else NovelSearchResult(source, titles = page.items)
                    } catch (cancel: CancellationException) {
                        throw cancel
                    } catch (error: Exception) {
                        NovelSearchResult(source, error = error.message ?: "Source search failed")
                    }
                    results = results.map { if (it.source.id == source.id) result else it }
                }
            }
        }
    }
    return results
}

internal fun LazyListScope.novelSourceSearchItems(
    results: List<NovelSearchResult>,
    onClick: (NovelSource, NovelItem) -> Unit,
) {
    results.forEach { result ->
        item(key = "novel-search-${result.source.id}") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(result.source.name, style = MaterialTheme.typography.titleMedium)
                when {
                    result.error != null -> Text(result.error, style = MaterialTheme.typography.bodySmall)
                    result.titles == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    result.titles.isEmpty() -> Text("No novels found", style = MaterialTheme.typography.bodySmall)
                    else -> Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        result.titles.forEach { title ->
                            TextButton(onClick = { onClick(result.source, title) }) { Text(title.name) }
                        }
                    }
                }
            }
        }
    }
}

/** The public catalog remains independently browsable and filterable after a source search. */
data class OpenLibrarySearchScreen(val query: String) : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val graph = LocalContext.current.appGraph
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val pager = remember(graph, scope) {
            CatalogPager(scope) { catalogQuery, page, force ->
                graph.publicDiscoveryRepository.catalog(catalogQuery, force, page)
            }
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Open Library catalog") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(MaterialSymbols.AutoMirroredRounded.ArrowBack, "Back")
                        }
                    },
                )
            },
        ) { padding ->
            DiscoveryContent(
                modifier = Modifier.padding(padding),
                initialQuery = CatalogQuery(focus = CatalogFocus.ALL, search = query),
                pagerOverride = pager,
                onOpenBuy = { isbn -> StoreSelection.isbn = isbn; navigator.push(BuyTab) },
            )
        }
    }
}

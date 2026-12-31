package eu.kanade.presentation.manga

import androidx.compose.foundation.layout.heightIn

import mihon.readingapp.design.*
import mihon.readingapp.navigation.InkNavigation
import mihon.readingapp.discovery.MangaDiscoveryPolicy
import mihon.readingapp.library.chapterPageWindow
import mihon.readingapp.library.CHAPTER_LIST_PAGE_SIZE
import mihon.readingapp.library.ChapterListIdentity
import mihon.readingapp.library.ChapterSearchMatches
import mihon.readingapp.library.chapterSearchRows
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.tachiyomi.ui.home.HomeScreen
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.draw.clip

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import mihon.app.di.appGraph
import mihon.readingapp.fixtures.OriginalDemoSource
import eu.kanade.tachiyomi.ui.browse.source.browse.BrowseSourceScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.util.fastAll
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.util.fastMap
import eu.kanade.presentation.components.relativeDateText
import eu.kanade.presentation.manga.components.ChapterDownloadAction
import eu.kanade.presentation.manga.components.ChapterHeader
import eu.kanade.presentation.manga.components.ExpandableMangaDescription
import eu.kanade.presentation.manga.components.MangaActionRow
import eu.kanade.presentation.manga.components.MangaBottomActionMenu
import eu.kanade.presentation.manga.components.MangaChapterListItem
import eu.kanade.presentation.manga.components.MangaInfoBox
import eu.kanade.presentation.manga.components.MangaToolbar
import eu.kanade.presentation.manga.components.MissingChapterCountListItem
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.source.getNameForMangaInfo
import eu.kanade.tachiyomi.ui.manga.ChapterList
import eu.kanade.tachiyomi.ui.manga.MangaViewModel
import eu.kanade.tachiyomi.util.system.copyToClipboard
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.model.StubSource
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.TwoPanelBox
import tachiyomi.presentation.core.components.VerticalFastScroller
import tachiyomi.presentation.core.components.material.PullRefresh
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.shouldExpandFAB
import tachiyomi.source.local.isLocal
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@Composable
fun MangaScreen(
    state: MangaViewModel.State.Success,
    snackbarHostState: SnackbarHostState,
    nextUpdate: Instant?,
    isTabletUi: Boolean,
    chapterSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    chapterSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    navigateUp: () -> Unit,
    onChapterClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,

    // For tags menu
    onTagSearch: (String) -> Unit,
    onDiscoverRelated: () -> Unit,

    onFilterButtonClicked: () -> Unit,
    onRefresh: () -> Unit,
    onContinueReading: () -> Unit,
    onSearch: (query: String, global: Boolean) -> Unit,

    // For cover dialog
    onCoverClicked: () -> Unit,

    // For top action menu
    onShareClicked: (() -> Unit)?,
    onDownloadActionClicked: ((DownloadAction) -> Unit)?,
    onEditCategoryClicked: (() -> Unit)?,
    onEditFetchIntervalClicked: (() -> Unit)?,
    onMigrateClicked: (() -> Unit)?,
    onEditNotesClicked: () -> Unit,

    // For bottom action menu
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,

    // For chapter swipe
    onChapterSwipe: (ChapterList.Item, LibraryPreferences.ChapterSwipeAction) -> Unit,

    // Chapter selection
    onChapterSelected: (ChapterList.Item, Boolean, Boolean) -> Unit,
    onAllChapterSelected: (Boolean) -> Unit,
    onInvertSelection: () -> Unit,
) {
    val context = LocalContext.current
    val onCopyTagToClipboard: (tag: String) -> Unit = {
        if (it.isNotEmpty()) {
            context.copyToClipboard(it, it)
        }
    }

    if (!isTabletUi) {
        MangaScreenSmallImpl(
            state = state,
            snackbarHostState = snackbarHostState,
            nextUpdate = nextUpdate,
            chapterSwipeStartAction = chapterSwipeStartAction,
            chapterSwipeEndAction = chapterSwipeEndAction,
            navigateUp = navigateUp,
            onChapterClicked = onChapterClicked,
            onDownloadChapter = onDownloadChapter,
            downloadProgressProvider = downloadProgressProvider,
            onAddToLibraryClicked = onAddToLibraryClicked,
            onWebViewClicked = onWebViewClicked,
            onWebViewLongClicked = onWebViewLongClicked,
            onTrackingClicked = onTrackingClicked,
            onTagSearch = onTagSearch,
            onDiscoverRelated = onDiscoverRelated,
            onCopyTagToClipboard = onCopyTagToClipboard,
            onFilterClicked = onFilterButtonClicked,
            onRefresh = onRefresh,
            onContinueReading = onContinueReading,
            onSearch = onSearch,
            onCoverClicked = onCoverClicked,
            onShareClicked = onShareClicked,
            onDownloadActionClicked = onDownloadActionClicked,
            onEditCategoryClicked = onEditCategoryClicked,
            onEditIntervalClicked = onEditFetchIntervalClicked,
            onMigrateClicked = onMigrateClicked,
            onEditNotesClicked = onEditNotesClicked,
            onMultiBookmarkClicked = onMultiBookmarkClicked,
            onMultiMarkAsReadClicked = onMultiMarkAsReadClicked,
            onMarkPreviousAsReadClicked = onMarkPreviousAsReadClicked,
            onMultiDeleteClicked = onMultiDeleteClicked,
            onChapterSwipe = onChapterSwipe,
            onChapterSelected = onChapterSelected,
            onAllChapterSelected = onAllChapterSelected,
            onInvertSelection = onInvertSelection,
        )
    } else {
        MangaScreenLargeImpl(
            state = state,
            snackbarHostState = snackbarHostState,
            chapterSwipeStartAction = chapterSwipeStartAction,
            chapterSwipeEndAction = chapterSwipeEndAction,
            nextUpdate = nextUpdate,
            navigateUp = navigateUp,
            onChapterClicked = onChapterClicked,
            onDownloadChapter = onDownloadChapter,
            downloadProgressProvider = downloadProgressProvider,
            onAddToLibraryClicked = onAddToLibraryClicked,
            onWebViewClicked = onWebViewClicked,
            onWebViewLongClicked = onWebViewLongClicked,
            onTrackingClicked = onTrackingClicked,
            onTagSearch = onTagSearch,
            onDiscoverRelated = onDiscoverRelated,
            onCopyTagToClipboard = onCopyTagToClipboard,
            onFilterButtonClicked = onFilterButtonClicked,
            onRefresh = onRefresh,
            onContinueReading = onContinueReading,
            onSearch = onSearch,
            onCoverClicked = onCoverClicked,
            onShareClicked = onShareClicked,
            onDownloadActionClicked = onDownloadActionClicked,
            onEditCategoryClicked = onEditCategoryClicked,
            onEditIntervalClicked = onEditFetchIntervalClicked,
            onMigrateClicked = onMigrateClicked,
            onEditNotesClicked = onEditNotesClicked,
            onMultiBookmarkClicked = onMultiBookmarkClicked,
            onMultiMarkAsReadClicked = onMultiMarkAsReadClicked,
            onMarkPreviousAsReadClicked = onMarkPreviousAsReadClicked,
            onMultiDeleteClicked = onMultiDeleteClicked,
            onChapterSwipe = onChapterSwipe,
            onChapterSelected = onChapterSelected,
            onAllChapterSelected = onAllChapterSelected,
            onInvertSelection = onInvertSelection,
        )
    }
}

@Composable
private fun MangaScreenSmallImpl(
    state: MangaViewModel.State.Success,
    snackbarHostState: SnackbarHostState,
    nextUpdate: Instant?,
    chapterSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    chapterSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    navigateUp: () -> Unit,
    onChapterClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,

    // For tags menu
    onTagSearch: (String) -> Unit,
    onDiscoverRelated: () -> Unit,
    onCopyTagToClipboard: (tag: String) -> Unit,

    onFilterClicked: () -> Unit,
    onRefresh: () -> Unit,
    onContinueReading: () -> Unit,
    onSearch: (query: String, global: Boolean) -> Unit,

    // For cover dialog
    onCoverClicked: () -> Unit,

    // For top action menu
    onShareClicked: (() -> Unit)?,
    onDownloadActionClicked: ((DownloadAction) -> Unit)?,
    onEditCategoryClicked: (() -> Unit)?,
    onEditIntervalClicked: (() -> Unit)?,
    onMigrateClicked: (() -> Unit)?,
    onEditNotesClicked: () -> Unit,

    // For bottom action menu
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,

    // For chapter swipe
    onChapterSwipe: (ChapterList.Item, LibraryPreferences.ChapterSwipeAction) -> Unit,

    // Chapter selection
    onChapterSelected: (ChapterList.Item, Boolean, Boolean) -> Unit,
    onAllChapterSelected: (Boolean) -> Unit,
    onInvertSelection: () -> Unit,
) {
    val chapterListState = rememberLazyListState()
    val sourceContext=LocalContext.current
    var synopsis by rememberSaveable(state.manga.id) {mutableStateOf(false)}
    var shelfPicker by rememberSaveable(state.manga.id) {mutableStateOf(false)}
    var chapterPage by rememberSaveable(state.manga.id) { mutableIntStateOf(0) }
    var chapterSearch by rememberSaveable(state.manga.id) { mutableStateOf("") }
    var chapterNavigationNonce by rememberSaveable(state.manga.id) { mutableIntStateOf(0) }
    var lastHandledChapterNavigationNonce by remember(state.manga.id) { mutableIntStateOf(chapterNavigationNonce) }
    val chapters = state.processedChapters
    val chapterListIdentity = ChapterListIdentity(chapters)
    val query = chapterSearch
    val chapterSearchResult = if (query.isBlank()) {
        null
    } else {
        val result by produceState<ChapterSearchMatches?>(null, chapterListIdentity, query) {
            val ids = withContext(Dispatchers.Default) {
                state.matchingChapterItems(query).mapTo(HashSet()) { it.id }
            }
            value = ChapterSearchMatches(chapterListIdentity, query, ids)
        }
        result
    }
    val chapterSearchReady = query.isBlank() ||
        (chapterSearchResult?.snapshot?.matches(chapters) == true && chapterSearchResult.query == query)
    val matchingChapters = remember(chapterListIdentity, query, chapterSearchResult) {
        chapterSearchRows(chapters, query, chapterSearchResult) { it.id }
    }
    val chapterWindow = chapterPageWindow(matchingChapters.size, chapterPage)
    val listItem = remember(state, matchingChapters, chapterWindow, chapterSearch) {
        state.chapterListItemsForPage(
            matchingChapters,
            chapterWindow,
            showMissingCounts = chapterSearch.isBlank(),
        )
    }
    val isAnySelected = state.isAnySelected
    val currentChapterIndex = remember(chapters) { chapters.indexOfFirst { !it.chapter.read && it.chapter.lastPageRead > 0 }.takeIf { it >= 0 } }
    val nextUnreadChapterIndex = remember(chapters) { chapters.indexOfFirst { !it.chapter.read }.takeIf { it >= 0 } }
    LaunchedEffect(matchingChapters.size, chapterSearchReady) {
        if (chapterSearchReady) {
            val clampedPage = chapterPageWindow(matchingChapters.size, chapterPage).pageIndex
            if (chapterPage != clampedPage) {
                chapterPage = clampedPage
                chapterNavigationNonce++
            }
        }
    }
    LaunchedEffect(chapterNavigationNonce, chapterSearchReady, chapterWindow.pageCount) {
        if (chapterNavigationNonce == lastHandledChapterNavigationNonce || !chapterSearchReady) return@LaunchedEffect
        if (chapterWindow.pageCount == 0) {
            lastHandledChapterNavigationNonce = chapterNavigationNonce
            return@LaunchedEffect
        }
        val firstChapterItem = 4 + if (listItem.firstOrNull() is ChapterList.MissingCount) 1 else 0
        chapterListState.scrollToItem(firstChapterItem)
        lastHandledChapterNavigationNonce = chapterNavigationNonce
    }
    fun goToChapter(index: Int) {
        chapterSearch = ""
        chapterPage = index / CHAPTER_LIST_PAGE_SIZE
        chapterNavigationNonce++
    }

    BackHandler(enabled = isAnySelected) {
        onAllChapterSelected(false)
    }

    Scaffold(
        topBar = {
            val isFirstItemVisible by remember {
                derivedStateOf { chapterListState.firstVisibleItemIndex == 0 }
            }
            val isFirstItemScrolled by remember {
                derivedStateOf { chapterListState.firstVisibleItemScrollOffset > 0 }
            }
            val titleAlpha by animateFloatAsState(
                if (!isFirstItemVisible) 1f else 0f,
                label = "Top Bar Title",
            )
            val backgroundAlpha by animateFloatAsState(
                if (!isFirstItemVisible || isFirstItemScrolled) 1f else 0f,
                label = "Top Bar Background",
            )
            val toolbarSurface = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
            InkStatusBarStyle(toolbarSurface.copy(alpha = backgroundAlpha).compositeOver(Ink.HeroSurface))
            MangaToolbar(
                title = state.manga.title,
                hasFilters = state.filterActive,
                navigateUp = navigateUp,
                onClickFilter = onFilterClicked,
                onClickShare = onShareClicked,
                onClickDownload = onDownloadActionClicked,
                onClickEditCategory = onEditCategoryClicked,
                onClickRefresh = onRefresh,
                onClickMigrate = onMigrateClicked,
                onClickEditNotes = onEditNotesClicked,
                actionModeCounter = state.selectedChapters.size,
                onCancelActionMode = { onAllChapterSelected(false) },
                onSelectAll = { onAllChapterSelected(true) },
                onInvertSelection = { onInvertSelection() },
                titleAlphaProvider = { titleAlpha },
                backgroundAlphaProvider = { backgroundAlpha },
            )
        },
        bottomBar = {
            val navigator=LocalNavigator.currentOrThrow
            if(state.selectedChapters.isEmpty()) InkNavigation(1) { destination -> navigator.popUntilRoot();HomeScreen.openArkhiveTab(destination) }
            else SharedMangaBottomActionMenu(
                selected = state.selectedChapters,
                onMultiBookmarkClicked = onMultiBookmarkClicked,
                onMultiMarkAsReadClicked = onMultiMarkAsReadClicked,
                onMarkPreviousAsReadClicked = onMarkPreviousAsReadClicked,
                onDownloadChapter = onDownloadChapter,
                onMultiDeleteClicked = onMultiDeleteClicked,
                fillFraction = 1f,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {},
    ) { contentPadding ->
        val topPadding = contentPadding.calculateTopPadding()

        PullRefresh(
            refreshing = state.isRefreshingData,
            onRefresh = onRefresh,
            enabled = !isAnySelected,
            indicatorPadding = PaddingValues(top = topPadding),
        ) {
            val layoutDirection = LocalLayoutDirection.current
            VerticalFastScroller(
                listState = chapterListState,
                topContentPadding = topPadding,
                endContentPadding = contentPadding.calculateEndPadding(layoutDirection),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxHeight(),
                    state = chapterListState,
                    contentPadding = PaddingValues(
                        start = contentPadding.calculateStartPadding(layoutDirection),
                        end = contentPadding.calculateEndPadding(layoutDirection),
                        bottom = contentPadding.calculateBottomPadding(),
                    ),
                ) {
                    item(
                        key = MangaScreenItem.INFO_BOX,
                        contentType = MangaScreenItem.INFO_BOX,
                    ) {
                        MangaInfoBox(
                            isTabletUi = false,
                            appBarPadding = topPadding,
                            manga = state.manga,
                            source = remember { state.source },
                            isStubSource = remember { state.source is StubSource },
                            onCoverClick = onCoverClicked,
                            doSearch = onSearch,
                        )
                    }

                    item(
                        key = MangaScreenItem.ACTION_ROW,
                        contentType = MangaScreenItem.ACTION_ROW,
                    ) {
                        MangaActionRow(
                            favorite = state.manga.favorite,
                            trackingCount = state.trackingCount,
                            nextUpdate = nextUpdate,
                            isUserIntervalMode = state.manga.fetchInterval < 0,
                            onAddToLibraryClicked = onAddToLibraryClicked,
                            onWebViewClicked = onWebViewClicked,
                            onWebViewLongClicked = onWebViewLongClicked,
                            onTrackingClicked = onTrackingClicked,
                            onEditIntervalClicked = onEditIntervalClicked,
                            onEditCategory = onEditCategoryClicked,
                            onSynopsis = {synopsis=true},
                            onAddToShelf = {shelfPicker=true},
                            modifier=Modifier.background(Ink.HeroSurface),
                            contentColor = Ink.HeroText,
                        )
                    }

                    item(key = "manga_discover_metadata", contentType = "manga_discover_metadata") {
                        MangaDiscoveryAndMetadata(state.manga, onDiscoverRelated, onTagSearch, onCopyTagToClipboard, onEditNotesClicked)
                    }

                    item(
                        key = MangaScreenItem.CHAPTER_HEADER,
                        contentType = MangaScreenItem.CHAPTER_HEADER,
                    ) {
                        Column {
                        ChapterHeader(
                            enabled = !isAnySelected,
                            chapterCount = state.chapters.size,
                            missingChapterCount = state.missingChapterCount,
                            onClick = onFilterClicked,
                        )
                            if (state.hasUnreadChapters && !isAnySelected) {
                                InkDetailPrimaryReadButton(
                                    text = if (state.hasReadChapters) "Continue reading" else "Start reading",
                                    enabled = true,
                                    onClick = onContinueReading,
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    horizontalPadding = 22.dp,
                                )
                            }
                        }
                    }

                    sharedChapterItems(
                        manga = state.manga,
                        chapters = listItem,
                        isAnyChapterSelected = state.selectedChapters.isNotEmpty(),
                        chapterSwipeStartAction = chapterSwipeStartAction,
                        chapterSwipeEndAction = chapterSwipeEndAction,
                        onChapterClicked = onChapterClicked,
                        onDownloadChapter = onDownloadChapter,
                        downloadProgressProvider = downloadProgressProvider,
                        onChapterSelected = { item, selected, range ->
                            onChapterSelected(item, selected, range && chapterSearch.isBlank())
                        },
                        onChapterSwipe = onChapterSwipe,
                    )

                    item(key = "chapter_page_controls") {
                        Box(Modifier.fillMaxWidth().background(Ink.Panel).padding(horizontal = 16.dp)) {
                            ChapterPageControls(
                                window = chapterWindow,
                                totalItems = matchingChapters.size,
                                query = chapterSearch,
                                onQueryChange = { chapterSearch = it.take(120); chapterPage = 0; chapterNavigationNonce++ },
                                onPageChange = { chapterPage = it; chapterNavigationNonce++ },
                                onCurrentPage = currentChapterIndex?.let { index -> { goToChapter(index) } },
                                onNextUnreadPage = nextUnreadChapterIndex?.let { index -> { goToChapter(index) } },
                            )
                        }
                    }
                }
            }
        }
    }
    if (synopsis) AlertDialog(
        onDismissRequest = { synopsis = false },
        title = { Text("Synopsis & tags", color = Ink.Text) },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                ExpandableMangaDescription(
                    defaultExpandState = true,
                    description = state.manga.description,
                    tagsProvider = { state.manga.genre },
                    notes = state.manga.notes,
                    onTagSearch = onTagSearch,
                    onCopyTagToClipboard = onCopyTagToClipboard,
                    onEditNotes = onEditNotesClicked,
                )
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { synopsis = false }) { Text("Close") } },
    )
    if (shelfPicker) mihon.readingapp.library.AddToShelvesDialog(
        keys = setOf("manga:${state.manga.id}"), store = sourceContext.appGraph.libraryToolsStore,
        onDismiss = { shelfPicker = false }, onSaved = { shelfPicker = false },
    )
}

@Composable
fun MangaScreenLargeImpl(
    state: MangaViewModel.State.Success,
    snackbarHostState: SnackbarHostState,
    nextUpdate: Instant?,
    chapterSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    chapterSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    navigateUp: () -> Unit,
    onChapterClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,

    // For tags menu
    onTagSearch: (String) -> Unit,
    onDiscoverRelated: () -> Unit,
    onCopyTagToClipboard: (tag: String) -> Unit,

    onFilterButtonClicked: () -> Unit,
    onRefresh: () -> Unit,
    onContinueReading: () -> Unit,
    onSearch: (query: String, global: Boolean) -> Unit,

    // For cover dialog
    onCoverClicked: () -> Unit,

    // For top action menu
    onShareClicked: (() -> Unit)?,
    onDownloadActionClicked: ((DownloadAction) -> Unit)?,
    onEditCategoryClicked: (() -> Unit)?,
    onEditIntervalClicked: (() -> Unit)?,
    onMigrateClicked: (() -> Unit)?,
    onEditNotesClicked: () -> Unit,

    // For bottom action menu
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,

    // For swipe actions
    onChapterSwipe: (ChapterList.Item, LibraryPreferences.ChapterSwipeAction) -> Unit,

    // Chapter selection
    onChapterSelected: (ChapterList.Item, Boolean, Boolean) -> Unit,
    onAllChapterSelected: (Boolean) -> Unit,
    onInvertSelection: () -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current

    val insetPadding = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).asPaddingValues()
    var topBarHeight by remember { mutableIntStateOf(0) }

    val chapterListState = rememberLazyListState()
    var chapterPage by rememberSaveable(state.manga.id) { mutableIntStateOf(0) }
    var chapterSearch by rememberSaveable(state.manga.id) { mutableStateOf("") }
    var chapterNavigationNonce by rememberSaveable(state.manga.id) { mutableIntStateOf(0) }
    var lastHandledChapterNavigationNonce by remember(state.manga.id) { mutableIntStateOf(chapterNavigationNonce) }
    val chapters = state.processedChapters
    val chapterListIdentity = ChapterListIdentity(chapters)
    val query = chapterSearch
    val chapterSearchResult = if (query.isBlank()) {
        null
    } else {
        val result by produceState<ChapterSearchMatches?>(null, chapterListIdentity, query) {
            val ids = withContext(Dispatchers.Default) {
                state.matchingChapterItems(query).mapTo(HashSet()) { it.id }
            }
            value = ChapterSearchMatches(chapterListIdentity, query, ids)
        }
        result
    }
    val chapterSearchReady = query.isBlank() ||
        (chapterSearchResult?.snapshot?.matches(chapters) == true && chapterSearchResult.query == query)
    val matchingChapters = remember(chapterListIdentity, query, chapterSearchResult) {
        chapterSearchRows(chapters, query, chapterSearchResult) { it.id }
    }
    val chapterWindow = chapterPageWindow(matchingChapters.size, chapterPage)
    val listItem = remember(state, matchingChapters, chapterWindow, chapterSearch) {
        state.chapterListItemsForPage(
            matchingChapters,
            chapterWindow,
            showMissingCounts = chapterSearch.isBlank(),
        )
    }
    val isAnySelected = state.isAnySelected
    val currentChapterIndex = remember(chapters) { chapters.indexOfFirst { !it.chapter.read && it.chapter.lastPageRead > 0 }.takeIf { it >= 0 } }
    val nextUnreadChapterIndex = remember(chapters) { chapters.indexOfFirst { !it.chapter.read }.takeIf { it >= 0 } }
    LaunchedEffect(matchingChapters.size, chapterSearchReady) {
        if (chapterSearchReady) {
            val clampedPage = chapterPageWindow(matchingChapters.size, chapterPage).pageIndex
            if (chapterPage != clampedPage) {
                chapterPage = clampedPage
                chapterNavigationNonce++
            }
        }
    }
    LaunchedEffect(chapterNavigationNonce, chapterSearchReady, chapterWindow.pageCount) {
        if (chapterNavigationNonce == lastHandledChapterNavigationNonce || !chapterSearchReady) return@LaunchedEffect
        if (chapterWindow.pageCount == 0) {
            lastHandledChapterNavigationNonce = chapterNavigationNonce
            return@LaunchedEffect
        }
        val firstChapterItem = 1 + if (listItem.firstOrNull() is ChapterList.MissingCount) 1 else 0
        chapterListState.scrollToItem(firstChapterItem)
        lastHandledChapterNavigationNonce = chapterNavigationNonce
    }
    fun goToChapter(index: Int) {
        chapterSearch = ""
        chapterPage = index / CHAPTER_LIST_PAGE_SIZE
        chapterNavigationNonce++
    }
    val sourceContext = LocalContext.current
    var synopsis by rememberSaveable(state.manga.id) { mutableStateOf(false) }
    var shelfPicker by rememberSaveable(state.manga.id) { mutableStateOf(false) }

    BackHandler(enabled = isAnySelected) {
        onAllChapterSelected(false)
    }

    Scaffold(
        topBar = {
            MangaToolbar(
                modifier = Modifier.onSizeChanged { topBarHeight = it.height },
                title = state.manga.title,
                hasFilters = state.filterActive,
                navigateUp = navigateUp,
                onClickFilter = onFilterButtonClicked,
                onClickShare = onShareClicked,
                onClickDownload = onDownloadActionClicked,
                onClickEditCategory = onEditCategoryClicked,
                onClickRefresh = onRefresh,
                onClickMigrate = onMigrateClicked,
                onClickEditNotes = onEditNotesClicked,
                onCancelActionMode = { onAllChapterSelected(false) },
                actionModeCounter = state.selectedChapters.size,
                onSelectAll = { onAllChapterSelected(true) },
                onInvertSelection = { onInvertSelection() },
                titleAlphaProvider = { 1f },
                backgroundAlphaProvider = { 1f },
            )
        },
        bottomBar = {
            // Aligned by its own modifier: a wrapper would always be laid out, and the scaffold then drops the
            // navigation bar inset under the FAB
            SharedMangaBottomActionMenu(
                selected = state.selectedChapters,
                onMultiBookmarkClicked = onMultiBookmarkClicked,
                onMultiMarkAsReadClicked = onMultiMarkAsReadClicked,
                onMarkPreviousAsReadClicked = onMarkPreviousAsReadClicked,
                onDownloadChapter = onDownloadChapter,
                onMultiDeleteClicked = onMultiDeleteClicked,
                fillFraction = 0.5f,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.End),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            val isFABVisible = state.hasUnreadChapters && !isAnySelected
            SmallExtendedFloatingActionButton(
                text = {
                    Text(
                        text = stringResource(
                            if (state.hasReadChapters) MR.strings.action_resume else MR.strings.action_start,
                        ),
                    )
                },
                icon = { Icon(imageVector = MaterialSymbols.RoundedFilled.PlayArrow, contentDescription = null) },
                onClick = onContinueReading,
                expanded = chapterListState.shouldExpandFAB(),
                modifier = Modifier.animateFloatingActionButton(
                    visible = isFABVisible,
                    alignment = Alignment.BottomEnd,
                ),
            )
        },
    ) { contentPadding ->
        PullRefresh(
            refreshing = state.isRefreshingData,
            onRefresh = onRefresh,
            enabled = !isAnySelected,
            indicatorPadding = PaddingValues(
                start = insetPadding.calculateStartPadding(layoutDirection),
                top = with(density) { topBarHeight.toDp() },
                end = insetPadding.calculateEndPadding(layoutDirection),
            ),
        ) {
            TwoPanelBox(
                modifier = Modifier.padding(
                    start = contentPadding.calculateStartPadding(layoutDirection),
                    end = contentPadding.calculateEndPadding(layoutDirection),
                ),
                startContent = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = contentPadding.calculateBottomPadding()),
                    ) {
                        MangaInfoBox(
                            isTabletUi = true,
                            appBarPadding = contentPadding.calculateTopPadding(),
                            manga = state.manga,
                            source = remember { state.source },
                            isStubSource = remember { state.source is StubSource },
                            onCoverClick = onCoverClicked,
                            doSearch = onSearch,
                        )
                        MangaActionRow(
                            favorite = state.manga.favorite,
                            trackingCount = state.trackingCount,
                            nextUpdate = nextUpdate,
                            isUserIntervalMode = state.manga.fetchInterval < 0,
                            onAddToLibraryClicked = onAddToLibraryClicked,
                            onWebViewClicked = onWebViewClicked,
                            onWebViewLongClicked = onWebViewLongClicked,
                            onTrackingClicked = onTrackingClicked,
                            onEditIntervalClicked = onEditIntervalClicked,
                            onEditCategory = onEditCategoryClicked,
                            onSynopsis = { synopsis = true },
                            onAddToShelf = { shelfPicker = true },
                        )
                        MangaDiscoveryAndMetadata(state.manga, onDiscoverRelated, onTagSearch, onCopyTagToClipboard, onEditNotesClicked)
                    }
                },
                endContent = {
                    VerticalFastScroller(
                        listState = chapterListState,
                        topContentPadding = contentPadding.calculateTopPadding(),
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxHeight(),
                            state = chapterListState,
                            contentPadding = PaddingValues(
                                top = contentPadding.calculateTopPadding(),
                                bottom = contentPadding.calculateBottomPadding(),
                            ),
                        ) {
                            item(
                                key = MangaScreenItem.CHAPTER_HEADER,
                                contentType = MangaScreenItem.CHAPTER_HEADER,
                            ) {
                                ChapterHeader(
                                    enabled = !isAnySelected,
                                    chapterCount = state.chapters.size,
                                    missingChapterCount = state.missingChapterCount,
                                    onClick = onFilterButtonClicked,
                                )
                            }

                            sharedChapterItems(
                                manga = state.manga,
                                chapters = listItem,
                                isAnyChapterSelected = state.selectedChapters.isNotEmpty(),
                                chapterSwipeStartAction = chapterSwipeStartAction,
                                chapterSwipeEndAction = chapterSwipeEndAction,
                                onChapterClicked = onChapterClicked,
                                onDownloadChapter = onDownloadChapter,
                                downloadProgressProvider = downloadProgressProvider,
                                onChapterSelected = { item, selected, range ->
                                    onChapterSelected(item, selected, range && chapterSearch.isBlank())
                                },
                                onChapterSwipe = onChapterSwipe,
                            )

                            item(key = "chapter_page_controls") {
                                Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp)) {
                                    ChapterPageControls(
                                        window = chapterWindow,
                                        totalItems = matchingChapters.size,
                                        query = chapterSearch,
                                        onQueryChange = { chapterSearch = it.take(120); chapterPage = 0; chapterNavigationNonce++ },
                                        onPageChange = { chapterPage = it; chapterNavigationNonce++ },
                                        onCurrentPage = currentChapterIndex?.let { index -> { goToChapter(index) } },
                                        onNextUnreadPage = nextUnreadChapterIndex?.let { index -> { goToChapter(index) } },
                                    )
                                }
                            }
                        }
                    }
                },
            )
        }
    }
    if (synopsis) AlertDialog(
        onDismissRequest = { synopsis = false },
        title = { Text("Synopsis & tags", color = Ink.Text) },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                ExpandableMangaDescription(
                    defaultExpandState = true,
                    description = state.manga.description,
                    tagsProvider = { state.manga.genre },
                    notes = state.manga.notes,
                    onTagSearch = onTagSearch,
                    onCopyTagToClipboard = onCopyTagToClipboard,
                    onEditNotes = onEditNotesClicked,
                )
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { synopsis = false }) { Text("Close") } },
    )
    if (shelfPicker) mihon.readingapp.library.AddToShelvesDialog(
        keys = setOf("manga:${state.manga.id}"), store = sourceContext.appGraph.libraryToolsStore,
        onDismiss = { shelfPicker = false }, onSaved = { shelfPicker = false },
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun MangaDiscoveryAndMetadata(
    manga: Manga,
    onDiscoverRelated: () -> Unit,
    onTagSearch: (String) -> Unit,
    onCopyTagToClipboard: (String) -> Unit,
    onEditNotes: () -> Unit,
) {
    val context = MangaDiscoveryPolicy.forManga(manga)
    Column(Modifier.fillMaxWidth().background(Ink.HeroSurface)) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Ink.Canvas)
                .padding(start = 22.dp, top = 14.dp, end = 22.dp, bottom = 14.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(bottom = 2.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
            ) {
                Text("DISCOVER", color = Ink.Text, style = Ink.Display.copy(fontSize = 20.sp, lineHeight = 25.sp))
                FlowRow(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                ) {
                    context.matchedLabels.forEach { label ->
                        Text(
                            label,
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Ink.Raised).padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Ink.Text,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                Text(context.provenance, color = Ink.Muted, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(
                onClick = onDiscoverRelated,
                modifier = Modifier.align(Alignment.Start).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text("Explore related titles", style = MaterialTheme.typography.labelSmall)
            }
            Column(Modifier.fillMaxWidth()) {
                Text("Synopsis & tags", color = Ink.Text, style = MaterialTheme.typography.titleSmall)
            ExpandableMangaDescription(
                defaultExpandState = false,
                description = manga.description,
                tagsProvider = { manga.genre },
                notes = manga.notes,
                onTagSearch = onTagSearch,
                onCopyTagToClipboard = onCopyTagToClipboard,
                onEditNotes = onEditNotes,
            )
            }
        }
    }
}


@Composable
private fun SharedMangaBottomActionMenu(
    selected: List<ChapterList.Item>,
    onMultiBookmarkClicked: (List<Chapter>, bookmarked: Boolean) -> Unit,
    onMultiMarkAsReadClicked: (List<Chapter>, markAsRead: Boolean) -> Unit,
    onMarkPreviousAsReadClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    onMultiDeleteClicked: (List<Chapter>) -> Unit,
    fillFraction: Float,
    modifier: Modifier = Modifier,
) {
    MangaBottomActionMenu(
        visible = selected.isNotEmpty(),
        modifier = modifier.fillMaxWidth(fillFraction),
        onBookmarkClicked = {
            onMultiBookmarkClicked.invoke(selected.fastMap { it.chapter }, true)
        }.takeIf { selected.fastAny { !it.chapter.bookmark } },
        onRemoveBookmarkClicked = {
            onMultiBookmarkClicked.invoke(selected.fastMap { it.chapter }, false)
        }.takeIf { selected.fastAll { it.chapter.bookmark } },
        onMarkAsReadClicked = {
            onMultiMarkAsReadClicked(selected.fastMap { it.chapter }, true)
        }.takeIf { selected.fastAny { !it.chapter.read } },
        onMarkAsUnreadClicked = {
            onMultiMarkAsReadClicked(selected.fastMap { it.chapter }, false)
        }.takeIf { selected.fastAny { it.chapter.read || it.chapter.lastPageRead > 0 } },
        onMarkPreviousAsReadClicked = {
            onMarkPreviousAsReadClicked(selected[0].chapter)
        }.takeIf { selected.size == 1 },
        onDownloadClicked = {
            onDownloadChapter!!(selected.toList(), ChapterDownloadAction.START)
        }.takeIf {
            onDownloadChapter != null && selected.fastAny { it.downloadState != Download.State.DOWNLOADED }
        },
        onDeleteClicked = {
            onMultiDeleteClicked(selected.fastMap { it.chapter })
        }.takeIf {
            selected.fastAny { it.downloadState == Download.State.DOWNLOADED }
        },
    )
}

private fun LazyListScope.sharedChapterItems(
    manga: Manga,
    chapters: List<ChapterList>,
    isAnyChapterSelected: Boolean,
    chapterSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    chapterSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    onChapterClicked: (Chapter) -> Unit,
    onDownloadChapter: ((List<ChapterList.Item>, ChapterDownloadAction) -> Unit)?,
    downloadProgressProvider: (chapterId: Long) -> Int,
    onChapterSelected: (ChapterList.Item, Boolean, Boolean) -> Unit,
    onChapterSwipe: (ChapterList.Item, LibraryPreferences.ChapterSwipeAction) -> Unit,
) {
    items(
        items = chapters,
        key = { item ->
            when (item) {
                is ChapterList.MissingCount -> "missing-count-${item.id}"
                is ChapterList.Item -> "chapter-${item.id}"
            }
        },
        contentType = { MangaScreenItem.CHAPTER },
    ) { item ->
        val haptic = LocalHapticFeedback.current

        when (item) {
            is ChapterList.MissingCount -> {
                MissingChapterCountListItem(count = item.count)
            }
            is ChapterList.Item -> {
                MangaChapterListItem(
                    title = if (manga.displayMode == Manga.CHAPTER_DISPLAY_NUMBER) {
                        stringResource(
                            MR.strings.display_mode_chapter,
                            formatChapterNumber(item.chapter.chapterNumber),
                        )
                    } else {
                        item.chapter.name
                    },
                    date = relativeDateText(item.chapter.dateUpload),
                    readProgress = item.chapter.lastPageRead
                        .takeIf { !item.chapter.read && it > 0L }
                        ?.let {
                            stringResource(
                                MR.strings.chapter_progress,
                                it + 1,
                            )
                        },
                    scanlator = item.chapter.scanlator.takeIf { !it.isNullOrBlank() },
                    read = item.chapter.read,
                    bookmark = item.chapter.bookmark,
                    selected = item.selected,
                    downloadIndicatorEnabled = !isAnyChapterSelected && !manga.isLocal(),
                    downloadStateProvider = { item.downloadState },
                    downloadProgressProvider = { downloadProgressProvider(item.id) },
                    chapterSwipeStartAction = chapterSwipeStartAction,
                    chapterSwipeEndAction = chapterSwipeEndAction,
                    onLongClick = {
                        onChapterSelected(item, !item.selected, true)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onClick = {
                        onChapterItemClick(
                            chapterItem = item,
                            isAnyChapterSelected = isAnyChapterSelected,
                            onToggleSelection = { onChapterSelected(item, !item.selected, false) },
                            onChapterClicked = onChapterClicked,
                        )
                    },
                    onDownloadClick = if (onDownloadChapter != null) {
                        { onDownloadChapter(listOf(item), it) }
                    } else {
                        null
                    },
                    onChapterSwipe = {
                        onChapterSwipe(item, it)
                    },
                )
            }
        }
    }
}

private fun onChapterItemClick(
    chapterItem: ChapterList.Item,
    isAnyChapterSelected: Boolean,
    onToggleSelection: (Boolean) -> Unit,
    onChapterClicked: (Chapter) -> Unit,
) {
    when {
        chapterItem.selected -> onToggleSelection(false)
        isAnyChapterSelected -> onToggleSelection(true)
        else -> onChapterClicked(chapterItem.chapter)
    }
}

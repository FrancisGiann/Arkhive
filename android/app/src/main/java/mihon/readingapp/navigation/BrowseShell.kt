package mihon.readingapp.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.tachiyomi.ui.browse.extension.ExtensionsViewModel
import eu.kanade.tachiyomi.ui.browse.extension.extensionsTab
import eu.kanade.tachiyomi.ui.browse.migration.sources.migrateSourceTab
import eu.kanade.tachiyomi.ui.browse.source.sourcesTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.Settings
import mihon.readingapp.design.*
import mihon.readingapp.discovery.DiscoveryContent
import mihon.readingapp.novels.LnReaderExtensionManagement
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable fun Screen.BrowseShell(mode: Int, onMode: (Int) -> Unit, extensions: ExtensionsViewModel) {
    var novelSources by rememberSaveable { mutableStateOf(false) }
    var novelExtensions by rememberSaveable { mutableStateOf(false) }
    val tabNavigator = LocalTabNavigator.current
    val host = remember { SnackbarHostState() }
    val selectedNovel = if (mode == 1) novelSources else if (mode == 2) novelExtensions else false
    var search by rememberSaveable(mode, selectedNovel) { mutableStateOf<String?>(null) }
    val native = when (mode) {
        1 -> if (novelSources) null else sourcesTab(search.orEmpty())
        2 -> if (novelExtensions) null else extensionsTab(extensions)
        3 -> migrateSourceTab()
        else -> null
    }
    LaunchedEffect(mode, selectedNovel, search) {
        extensions.search(if (mode == 2 && !selectedNovel) search else null)
    }
    BackHandler(enabled = search != null) { search = null }
    Column(Modifier.fillMaxSize().background(Ink.Canvas).statusBarsPadding()) {
        Column(Modifier.padding(horizontal=24.dp,vertical=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            InkKicker("Find your next story")
            if (search != null) {
                val focusRequester = remember { FocusRequester() }
                val focusManager = LocalFocusManager.current
                val keyboard = LocalSoftwareKeyboardController.current
                OutlinedTextField(
                    value = search.orEmpty(),
                    onValueChange = { search = it.take(120) },
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    placeholder = { Text(stringResource(MR.strings.action_search_hint)) },
                    leadingIcon = { Icon(MaterialSymbols.Rounded.Search, null) },
                    trailingIcon = {
                        IconButton(onClick = { if (search.isNullOrEmpty()) search = null else search = "" }) {
                            Icon(MaterialSymbols.Rounded.Close, stringResource(
                                if (search.isNullOrEmpty()) MR.strings.action_close else MR.strings.action_reset,
                            ))
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(); keyboard?.hide() }),
                )
                LaunchedEffect(focusRequester) {
                    focusRequester.requestFocus()
                    keyboard?.show()
                }
            } else Row(verticalAlignment = Alignment.CenterVertically) {
                InkHeading(if(mode==0) "Discover" else if(mode==1) "Your sources" else if(mode==2) "Extensions" else "Migrate",Modifier.weight(1f))
                if (mode == 1 || mode == 2) {
                    InkIcon(MaterialSymbols.Rounded.Search, stringResource(MR.strings.action_search)) { search = "" }
                }
                if(native!=null) AppBarActions(native.actions)
                InkIcon(MaterialSymbols.Rounded.Settings,"Settings") { tabNavigator.current=MoreTab }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf("Discover","Sources","Extensions","Migrate").forEachIndexed { index,title -> InkPill(title,mode==index){onMode(index)} }
            }
        }
        if(mode==1 || mode==2) Row(Modifier.padding(horizontal=24.dp,vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            val selectedNovelTab = if (mode == 1) novelSources else novelExtensions
            InkPill("Manga",!selectedNovelTab) {
                if (mode == 1) novelSources = false else novelExtensions = false
            }
            InkPill("Novels",selectedNovelTab) {
                if (mode == 1) novelSources = true
                else novelExtensions = true
            }
        }
        Box(Modifier.weight(1f)) {
            if(mode==0) DiscoveryContent(active=true)
            else if(mode==1 && novelSources) mihon.readingapp.novels.NovelSourceList(search.orEmpty())
            else if(mode==2 && novelExtensions) LnReaderExtensionManagement(searchQuery = search.orEmpty())
            else native?.content?.invoke(PaddingValues(),host)
        }
    }
}

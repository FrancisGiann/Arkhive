package mihon.readingapp.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.automirroredrounded.ArrowForward
import mihon.icons.materialsymbols.automirroredrounded.FormatListBulleted
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.SkipNext
import mihon.icons.materialsymbols.rounded.SkipPrevious
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.roundToInt

/** Quiet storyboard chrome over the retained native image viewer and chapter actions. */
@Composable
fun StoryboardReaderBars(
    title:String,chapter:String,strip:Boolean,rtl:Boolean,page:Int,total:Int,
    bookmarked:Boolean,nextChapter:Boolean,previousChapter:Boolean,
    chapters:List<Chapter>,currentChapterId:Long?,chapterCount:Int?,
    onSeekPreview:(Int)->Unit,onSeekCommit:(Int)->Unit,onSeekCancel:()->Unit,
    onSelectChapter:(Long)->Unit,onPauseAutomation:()->Unit,
    onBack:()->Unit,onForward:()->Unit,onBackward:()->Unit,onMode:()->Unit,
    onTools:()->Unit,onBookmark:()->Unit,onAuto:()->Unit,onNextChapter:()->Unit,onPreviousChapter:()->Unit,
    onTopSize:(Int)->Unit,onBottomSize:(Int)->Unit,
    autoReadControl: @Composable () -> Unit,
) {
    var menu by remember {mutableStateOf(false)}
    var showChapters by remember { mutableStateOf(false) }
    var seeking by remember(total, currentChapterId) { mutableStateOf(false) }
    fun pageProgress(): Float = if (total > 1) (page - 1).toFloat().div(total - 1).coerceIn(0f, 1f) else 0f
    var preview by remember(total, currentChapterId) { mutableFloatStateOf(pageProgress()) }
    LaunchedEffect(page, total, currentChapterId) {
        if (!seeking) preview = pageProgress()
    }
    val cancelSeek by rememberUpdatedState(onSeekCancel)
    DisposableEffect(currentChapterId, total) {
        onDispose { if (seeking) cancelSeek() }
    }
    val paper=Ink.Canvas;val ink=Ink.Text
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 480.dp
        Surface(Modifier.align(Alignment.TopCenter).fillMaxWidth().onSizeChanged{onTopSize(it.height)},color=paper,contentColor=ink) {
            Column(Modifier.statusBarsPadding().padding(horizontal=20.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min=if (compact) 48.dp else 64.dp),verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick=onBack) {Icon(MaterialSymbols.AutoMirroredRounded.ArrowBack,"Back")}
                    Text(title,Modifier.weight(1f),fontSize=14.sp,maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                    Box {
                        TextButton(onClick={menu=true},colors=ButtonDefaults.textButtonColors(contentColor=ink),modifier=Modifier.clip(RoundedCornerShape(8.dp)).background(Ink.Raised)) {Text(if(strip) "⋮" else if(rtl) "RTL" else "LTR",fontSize=12.sp)}
                        DropdownMenu(menu,{menu=false}) {
                            fun action(f:()->Unit){menu=false;f()}
                            DropdownMenuItem({Text("Reading mode")},{action(onMode)})
                            DropdownMenuItem({Text(if(bookmarked) "Remove bookmark" else "Bookmark chapter")},{action(onBookmark)})
                            DropdownMenuItem({Text("Auto read")},{action(onAuto)})
                            DropdownMenuItem({Text("Reader tools")},{action(onTools)})
                            DropdownMenuItem({Text("Next chapter")},{action(onNextChapter)},enabled=nextChapter)
                            DropdownMenuItem({Text("Previous chapter")},{action(onPreviousChapter)},enabled=previousChapter)
                        }
                    }
                }
                if (!compact) Text(if(strip) "Vertical webtoon · $chapter" else "Paged manga · $chapter",fontSize=10.sp,color=Ink.Muted,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.padding(bottom=12.dp))
            }
        }
        Surface(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged{onBottomSize(it.height)},color=paper,contentColor=ink) {
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=20.dp, vertical=if (compact) 4.dp else 12.dp),
                verticalArrangement=Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Ink.Panel)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    ReaderSeekSlider(
                        progress = preview,
                        onPreview = {
                            if (!seeking) onPauseAutomation()
                            val previousIndex = if (total > 1) (preview * (total - 1)).roundToInt() else 0
                            seeking = true
                            preview = it
                            val index = if (total > 1) (it * (total - 1)).roundToInt().coerceIn(0, total - 1) else 0
                            if (index != previousIndex) onSeekPreview(index)
                        },
                        onCommit = {
                            if (seeking && total > 1) onSeekCommit((preview * (total - 1)).roundToInt().coerceIn(0, total - 1))
                            seeking = false
                            preview = pageProgress()
                        },
                        onCancel = {
                            if (seeking) onSeekCancel()
                            seeking = false
                            preview = pageProgress()
                        },
                        enabled = total > 1,
                        description = "Seek page",
                        activeColor = Ink.Link,
                        trackColor = Ink.Raised,
                        rtl = rtl && !strip,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            enabled = total > 0,
                            onClick = if (rtl && !strip) onForward else onBackward,
                        ) {
                            Icon(
                                if (strip) MaterialSymbols.Rounded.ArrowUpward
                                else if (rtl) MaterialSymbols.AutoMirroredRounded.ArrowForward
                                else MaterialSymbols.AutoMirroredRounded.ArrowBack,
                                if (strip) "Previous page" else if (rtl) "Next page" else "Previous page",
                            )
                        }
                        val shownPage = if (seeking && total > 1) (preview * (total - 1)).roundToInt() + 1 else page
                        Text(if (total > 0) "${shownPage.coerceIn(1, total)} / $total" else "Loading pages",
                            Modifier.weight(1f), fontSize = 13.sp, color = ink,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        IconButton(
                            enabled = total > 0,
                            onClick = if (rtl && !strip) onBackward else onForward,
                        ) {
                            Icon(
                                if (strip) MaterialSymbols.Rounded.ArrowDownward
                                else if (rtl) MaterialSymbols.AutoMirroredRounded.ArrowBack
                                else MaterialSymbols.AutoMirroredRounded.ArrowForward,
                                if (strip) "Next screen" else if (rtl) "Previous page" else "Next page",
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Ink.Panel),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onPreviousChapter, enabled = previousChapter) {
                        Icon(MaterialSymbols.Rounded.SkipPrevious, stringResource(MR.strings.action_previous_chapter))
                    }
                    TextButton(onClick = { onPauseAutomation(); showChapters = true }, enabled = chapters.isNotEmpty(),
                        colors = ButtonDefaults.textButtonColors(contentColor = ink)) {
                        Icon(MaterialSymbols.AutoMirroredRounded.FormatListBulleted, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(MR.strings.chapters))
                    }
                    IconButton(onClick = onNextChapter, enabled = nextChapter) {
                        Icon(MaterialSymbols.Rounded.SkipNext, stringResource(MR.strings.action_next_chapter))
                    }
                }
                if (!compact) autoReadControl()
            }
        }
    }
    if (showChapters) {
        val selectedIndex = chapters.indexOfFirst { it.id == currentChapterId }.coerceAtLeast(0)
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
        AlertDialog(
            onDismissRequest = { showChapters = false },
            title = {
                Text(
                    if (chapterCount != null) pluralStringResource(MR.plurals.manga_num_chapters, chapterCount, chapterCount)
                    else stringResource(MR.strings.chapters),
                )
            },
            text = {
                Column {
                    if (chapterCount != null && chapters.size < chapterCount) {
                        Text(stringResource(MR.strings.ext_filtered), color = Ink.Muted, fontSize = 11.sp)
                    }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 400.dp), state = listState) {
                        items(chapters, key = { it.id }) { chapterItem ->
                            val selected = chapterItem.id == currentChapterId
                            TextButton(
                                onClick = {
                                    showChapters = false
                                    if (!selected) onSelectChapter(chapterItem.id)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(chapterItem.name, Modifier.fillMaxWidth(),
                                    color = if (selected) Ink.Link else Ink.Text)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showChapters = false }) { Text(stringResource(MR.strings.action_close)) } },
        )
    }
}

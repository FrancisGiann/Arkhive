package eu.kanade.presentation.reader.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import mihon.readingapp.design.ReaderSettingsSection
import mihon.readingapp.design.ReaderSettingsSheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderSettingsDialog(
    viewModel: ReaderSettingsViewModel,
    bookmarked: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onDismiss: () -> Unit,
    onSectionChanged: (ReaderSettingsSection) -> Unit,
    onBookmark: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onAutoRead: () -> Unit,
    onAdvancedControls: () -> Unit,
) {
    ReaderSettingsSheet(onDismiss = onDismiss, onSectionChanged = onSectionChanged, previewDisplay = true) { section ->
        when (section) {
            ReaderSettingsSection.LAYOUT -> {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onPreviousChapter, enabled = canGoPrevious) { Text("Previous chapter") }
                    TextButton(onClick = onNextChapter, enabled = canGoNext) { Text("Next chapter") }
                    TextButton(onClick = onBookmark) { Text(if (bookmarked) "Remove bookmark" else "Bookmark chapter") }
                    TextButton(onClick = onAutoRead) { Text("Auto read") }
                    TextButton(onClick = onAdvancedControls) { Text("Advanced controls") }
                }
                HorizontalDivider()
                ReadingModePage(viewModel)
            }
            ReaderSettingsSection.GESTURES -> ReaderGesturesPage(viewModel)
            ReaderSettingsSection.DISPLAY -> {
                GeneralPage(viewModel)
                HorizontalDivider()
                ColorFilterPage(viewModel)
            }
        }
    }
}

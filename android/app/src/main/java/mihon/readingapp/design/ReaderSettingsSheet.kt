package mihon.readingapp.design

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ReaderSettingsSection(val label: String) {
    LAYOUT("Layout"),
    GESTURES("Gestures"),
    DISPLAY("Display"),
}

/** A draggable settings sheet with independently scrollable sections. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    onDismiss: () -> Unit,
    onSectionChanged: (ReaderSettingsSection) -> Unit = {},
    previewDisplay: Boolean = false,
    containerColor: Color = Ink.Panel,
    contentColor: Color = Ink.Text,
    content: @Composable ColumnScope.(ReaderSettingsSection) -> Unit,
) {
    var section by rememberSaveable { mutableStateOf(ReaderSettingsSection.LAYOUT) }
    LaunchedEffect(section) { onSectionChanged(section) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        containerColor = containerColor,
        contentColor = contentColor,
        scrimColor = if (previewDisplay && section == ReaderSettingsSection.DISPLAY) Color.Transparent else BottomSheetDefaults.ScrimColor,
    ) {
        Text("Reader settings", Modifier.padding(horizontal = 20.dp), fontSize = 20.sp)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReaderSettingsSection.entries.forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = {
                        if (section != item) {
                            section = item
                        }
                    },
                    label = { Text(item.label) },
                )
            }
        }
        key(section) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                content(section)
            }
        }
    }
}

package mihon.readingapp.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.automirroredrounded.ArrowForward
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward

/** Compact reader chrome shared by image and text readers. */
@Composable
fun ReaderPageControlBar(
    progress: Float,
    label: String,
    enabled: Boolean,
    seekEnabled: Boolean,
    vertical: Boolean,
    rtl: Boolean,
    description: String,
    activeColor: Color,
    trackColor: Color,
    labelColor: Color,
    onPreview: (Float) -> Unit,
    onCommit: () -> Unit,
    onCancel: () -> Unit,
    onBackward: () -> Unit,
    onForward: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reverse = rtl && !vertical
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = labelColor, fontSize = 12.sp, textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(enabled = enabled, onClick = if (reverse) onForward else onBackward) {
                Icon(
                    if (vertical) MaterialSymbols.Rounded.ArrowUpward
                    else if (reverse) MaterialSymbols.AutoMirroredRounded.ArrowForward
                    else MaterialSymbols.AutoMirroredRounded.ArrowBack,
                    if (reverse) "Next page" else "Previous page",
                )
            }
            ReaderSeekSlider(
                progress = progress,
                onPreview = onPreview,
                onCommit = onCommit,
                onCancel = onCancel,
                enabled = seekEnabled,
                description = description,
                activeColor = activeColor,
                trackColor = trackColor,
                rtl = reverse,
                modifier = Modifier.weight(1f),
            )
            IconButton(enabled = enabled, onClick = if (reverse) onBackward else onForward) {
                Icon(
                    if (vertical) MaterialSymbols.Rounded.ArrowDownward
                    else if (reverse) MaterialSymbols.AutoMirroredRounded.ArrowBack
                    else MaterialSymbols.AutoMirroredRounded.ArrowForward,
                    if (vertical) "Next screen" else if (reverse) "Previous page" else "Next page",
                )
            }
        }
    }
}

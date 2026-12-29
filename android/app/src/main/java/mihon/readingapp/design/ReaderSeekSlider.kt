package mihon.readingapp.design

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.flow.collect

/** Shared reader scrubber. Callers preview locally and seek only when the gesture finishes. */
@Composable
fun ReaderSeekSlider(
    progress: Float,
    onPreview: (Float) -> Unit,
    onCommit: () -> Unit,
    onCancel: () -> Unit,
    enabled: Boolean,
    description: String,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    rtl: Boolean = false,
) {
    val interactions = remember { MutableInteractionSource() }
    val cancel by rememberUpdatedState(onCancel)
    LaunchedEffect(interactions) {
        interactions.interactions.collect { if (it is DragInteraction.Cancel) cancel() }
    }
    val sliderState = rememberSliderState(value = progress.coerceIn(0f, 1f))
    sliderState.value = progress.coerceIn(0f, 1f)
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Slider(
            state = sliderState,
            onValueChange = onPreview,
            onValueChangeFinished = onCommit,
            interactionSource = interactions,
            enabled = enabled,
            modifier = modifier.semantics { contentDescription = description },
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor,
                inactiveTrackColor = trackColor,
            ),
        )
    }
}

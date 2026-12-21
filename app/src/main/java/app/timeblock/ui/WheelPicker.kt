package app.timeblock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val ItemHeight = 40.dp
private const val VisibleItems = 5

/**
 * Vertical scroll wheel. [selectedIndex] drives it from outside (preset buttons), and scrolling
 * reports the centered item through [onSelected].
 */
@Composable
fun WheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 72.dp,
) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val scope = rememberCoroutineScope()
    val currentOnSelected by rememberUpdatedState(onSelected)
    val centered by remember { derivedStateOf { centeredIndex(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset, state.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 1) } }

    // Report the centered item once scrolling settles.
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress to centered }
            .distinctUntilChanged()
            .collect { (scrolling, index) ->
                if (!scrolling && index in items.indices) currentOnSelected(index)
            }
    }
    // Follow external changes, e.g. a preset button.
    LaunchedEffect(selectedIndex) {
        if (!state.isScrollInProgress && centered != selectedIndex) {
            scope.launch { state.animateScrollToItem(selectedIndex) }
        }
    }

    Box(modifier.width(width).height(ItemHeight * VisibleItems), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(ItemHeight)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
        )
        LazyColumn(
            state = state,
            flingBehavior = rememberSnapFlingBehavior(state),
            contentPadding = PaddingValues(vertical = ItemHeight * (VisibleItems / 2)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(items.size) { i ->
                val distance = kotlin.math.abs(i - centered)
                Box(Modifier.height(ItemHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        items[i],
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = if (distance == 0) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.alpha(
                            when (distance) { 0 -> 1f; 1 -> 0.55f; else -> 0.25f },
                        ),
                    )
                }
            }
        }
    }
}

private fun centeredIndex(first: Int, offset: Int, itemSizePx: Int): Int =
    if (itemSizePx > 0 && offset > itemSizePx / 2) first + 1 else first

/** Hour and minute wheels side by side, in 5 minute steps. */
@Composable
fun TimeWheel(
    minuteOfDay: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hours = remember { (0..23).map { "%02d".format(it) } }
    val minutes = remember { (0..55 step 5).map { "%02d".format(it) } }
    androidx.compose.foundation.layout.Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        WheelPicker(hours, minuteOfDay / 60, { h -> onChange(h * 60 + minuteOfDay % 60) }, width = 56.dp)
        Text(":", style = MaterialTheme.typography.titleLarge)
        WheelPicker(minutes, (minuteOfDay % 60) / 5, { m -> onChange((minuteOfDay / 60) * 60 + m * 5) }, width = 56.dp)
    }
}

/** Hours and minutes wheels for a duration, 5 minutes to 12 h. */
@Composable
fun DurationWheel(
    minutes: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hourItems = remember { (0..12).map { "$it h" } }
    val minuteItems = remember { (0..55 step 5).map { "$it min" } }
    androidx.compose.foundation.layout.Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        WheelPicker(hourItems, minutes / 60, { h -> onChange((h * 60 + minutes % 60).coerceAtLeast(5)) }, width = 88.dp)
        WheelPicker(minuteItems, (minutes % 60) / 5, { m -> onChange(((minutes / 60) * 60 + m * 5).coerceAtLeast(5)) }, width = 96.dp)
    }
}

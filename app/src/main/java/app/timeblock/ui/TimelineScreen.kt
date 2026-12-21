package app.timeblock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.timeblock.data.Block
import app.timeblock.data.DayFrame
import kotlin.math.roundToInt
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** One row of the day: a block, or the wake up / sleep anchor that frames it. */
private sealed interface DayItem {
    val key: String
    val startMinute: Int
    val endMinute: Int

    data class Item(val block: Block) : DayItem {
        override val key get() = "b${block.id}"
        override val startMinute get() = block.startMinute
        override val endMinute get() = block.endMinute
    }

    data class Anchor(val wake: Boolean, val minute: Int) : DayItem {
        override val key get() = if (wake) "wake" else "sleep"
        override val startMinute get() = minute
        override val endMinute get() = minute
    }
}

private fun dayItems(blocks: List<Block>, frame: DayFrame?): List<DayItem> {
    val items = blocks.map<Block, DayItem> { DayItem.Item(it) }.toMutableList()
    if (frame != null) {
        items += DayItem.Anchor(wake = true, minute = frame.wakeMinute)
        items += DayItem.Anchor(wake = false, minute = frame.sleepMinuteOfDay)
    }
    // Wake sorts before a block at the same minute, sleep after.
    return items.sortedWith(compareBy({ it.startMinute }, { if (it is DayItem.Anchor && it.wake) 0 else if (it is DayItem.Item) 1 else 2 }))
}

@Composable
fun TimelineScreen(vm: TimelineViewModel = viewModel()) {
    val date by vm.date.collectAsStateWithLifecycle()
    val blocks by vm.blocks.collectAsStateWithLifecycle()
    val busyDays by vm.busyDays.collectAsStateWithLifecycle()
    val frame by vm.frame.collectAsStateWithLifecycle()

    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Block?>(null) }
    var frameDialogOpen by remember { mutableStateOf(false) }

    val items = dayItems(blocks, frame)

    Scaffold(
        topBar = { DayHeader(date, busyDays, vm::selectDate, onSettings = { frameDialogOpen = true }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; editorOpen = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add block")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 96.dp,
                start = 16.dp,
                end = 8.dp,
            ),
        ) {
            itemsIndexed(items, key = { _, item -> item.key }) { i, item ->
                Column(Modifier.animateItem()) {
                    if (i > 0) {
                        val gap = item.startMinute - items[i - 1].endMinute
                        if (gap >= 15) FreeTime(gap)
                    }
                    when (item) {
                        is DayItem.Anchor -> AnchorRow(item) { frameDialogOpen = true }
                        is DayItem.Item -> BlockRow(
                            block = item.block,
                            onClick = { editing = item.block; editorOpen = true },
                            onToggleDone = { vm.toggleDone(item.block) },
                            onMove = { newStart -> vm.move(item.block, newStart) },
                        )
                    }
                }
            }
            if (blocks.isEmpty()) {
                item(key = "empty") {
                    Text(
                        "Nothing planned. Tap + to add a block.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    )
                }
            }
        }
    }

    if (editorOpen) {
        BlockEditorSheet(
            existing = editing,
            date = date,
            defaultStartMinute = defaultStart(date, blocks, frame),
            onDismiss = { editorOpen = false },
            onSave = { vm.save(it); editorOpen = false },
            onDelete = { vm.delete(it); editorOpen = false },
        )
    }

    if (frame == null || frameDialogOpen) {
        DayFrameDialog(
            current = frame,
            onSave = { vm.setFrame(it); frameDialogOpen = false },
            onDismiss = { frameDialogOpen = false },
        )
    }
}

/** Next free slot: after the last block (or wake up), and not in the past when planning today. */
private fun defaultStart(date: LocalDate, blocks: List<Block>, frame: DayFrame?): Int {
    val dayStart = frame?.wakeMinute ?: (8 * 60)
    val afterLast = blocks.maxOfOrNull { it.endMinute } ?: dayStart
    val base = if (date == LocalDate.now()) {
        val now = LocalTime.now()
        val rounded = ((now.hour * 60 + now.minute + 14) / 15) * 15
        maxOf(rounded, afterLast)
    } else {
        afterLast
    }
    return base.coerceAtMost(23 * 60 + 45)
}

@Composable
private fun DayHeader(date: LocalDate, busyDays: Set<LocalDate>, onSelect: (LocalDate) -> Unit, onSettings: () -> Unit) {
    val today = LocalDate.now()
    val weekStart = TimelineViewModel.weekStart(date)
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                date.format(DateTimeFormatter.ofPattern("EEEE d MMMM")),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp).weight(1f),
            )
            if (date != today) TextButton(onClick = { onSelect(today) }) { Text("Today") }
            IconButton(onClick = onSettings) { Icon(Icons.Rounded.Settings, contentDescription = "Wake up and sleep times") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSelect(date.minusWeeks(1)) }) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous week")
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                for (offset in 0L..6L) {
                    val day = weekStart.plusDays(offset)
                    DayCell(day, selected = day == date, isToday = day == today, busy = day in busyDays) {
                        onSelect(day)
                    }
                }
            }
            IconButton(onClick = { onSelect(date.plusWeeks(1)) }) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next week")
            }
        }
    }
}

@Composable
private fun DayCell(day: LocalDate, selected: Boolean, isToday: Boolean, busy: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (selected) primary else Color.Transparent)
                .then(if (isToday && !selected) Modifier.border(1.5.dp, primary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                day.dayOfMonth.toString(),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Normal,
            )
        }
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(if (busy) primary.copy(alpha = 0.6f) else Color.Transparent),
        )
    }
}

@Composable
private fun FreeTime(minutes: Int) {
    Row(Modifier.padding(start = 60.dp, top = 2.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "${formatDuration(minutes)} free",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Drag distance per minute when moving a block. */
private val DpPerMinute = 1.2.dp

@Composable
private fun BlockRow(block: Block, onClick: () -> Unit, onToggleDone: () -> Unit, onMove: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val pxPerMinute = with(LocalDensity.current) { DpPerMinute.toPx() }
    var dragging by remember { mutableStateOf(false) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val shiftMinutes = ((dragY / pxPerMinute) / 5f).roundToInt() * 5
    val shownStart = (block.startMinute + shiftMinutes).coerceIn(0, 24 * 60 - block.durationMinutes)

    BlockLayout(
        startMinute = shownStart,
        durationMinutes = block.durationMinutes,
        color = BlockColors[block.colorIndex],
        icon = IconCatalog.icon(block.iconKey),
        title = block.title,
        done = block.done,
        highlighted = dragging,
        modifier = Modifier
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer {
                translationY = if (dragging) dragY else 0f
                shadowElevation = if (dragging) 12f else 0f
            }
            .pointerInput(block) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        dragging = true
                        dragY = 0f
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        val before = ((dragY / pxPerMinute) / 15f).roundToInt()
                        dragY += amount.y
                        if (((dragY / pxPerMinute) / 15f).roundToInt() != before) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragEnd = {
                        val shift = ((dragY / pxPerMinute) / 5f).roundToInt() * 5
                        dragging = false
                        dragY = 0f
                        onMove(block.startMinute + shift)
                    },
                    onDragCancel = { dragging = false; dragY = 0f },
                )
            }
            .clickable(onClick = onClick),
        trailing = {
            IconButton(onClick = onToggleDone) {
                Icon(
                    if (block.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (block.done) "Mark not done" else "Mark done",
                    tint = BlockColors[block.colorIndex],
                )
            }
        },
    )
}

@Composable
private fun AnchorRow(anchor: DayItem.Anchor, onClick: () -> Unit) {
    BlockLayout(
        startMinute = anchor.minute,
        durationMinutes = 0,
        color = if (anchor.wake) BlockColors[2] else BlockColors[6],
        icon = if (anchor.wake) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
        title = if (anchor.wake) "Wake up" else "Sleep",
        done = false,
        highlighted = false,
        modifier = Modifier.clickable(onClick = onClick),
        trailing = {},
    )
}

@Composable
private fun BlockLayout(
    startMinute: Int,
    durationMinutes: Int,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    done: Boolean,
    highlighted: Boolean,
    modifier: Modifier,
    trailing: @Composable () -> Unit,
) {
    val pillHeight = (durationMinutes * 0.9f).coerceIn(52f, 180f).dp
    val endMinute = startMinute + durationMinutes
    Row(
        modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .background(
                if (highlighted) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                RoundedCornerShape(28.dp),
            ),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            Modifier.width(52.dp).height(pillHeight).padding(top = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(formatMinute(startMinute), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            if (durationMinutes >= 45) {
                Text(
                    formatMinute(endMinute),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        Box(
            Modifier
                .width(48.dp)
                .height(pillHeight)
                .background(if (done) color.copy(alpha = 0.35f) else color, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.TopCenter,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.padding(top = 14.dp).size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(top = 6.dp, end = 4.dp)) {
            Text(
                if (durationMinutes > 0) {
                    "${formatMinute(startMinute)} - ${formatMinute(endMinute)} (${formatDuration(durationMinutes)})"
                } else {
                    formatMinute(startMinute)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
        trailing()
    }
}

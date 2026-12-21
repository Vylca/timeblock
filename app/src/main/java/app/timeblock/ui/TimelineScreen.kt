package app.timeblock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.timeblock.data.Block
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TimelineScreen(vm: TimelineViewModel = viewModel()) {
    val date by vm.date.collectAsStateWithLifecycle()
    val blocks by vm.blocks.collectAsStateWithLifecycle()
    val busyDays by vm.busyDays.collectAsStateWithLifecycle()

    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Block?>(null) }

    Scaffold(
        topBar = { DayHeader(date, busyDays, vm::selectDate) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; editorOpen = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add block")
            }
        },
    ) { padding ->
        if (blocks.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "Nothing planned. Tap + to add a block.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 96.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
            ) {
                itemsIndexed(blocks, key = { _, b -> b.id }) { i, block ->
                    if (i > 0) {
                        val gap = block.startMinute - blocks[i - 1].endMinute
                        if (gap >= 15) FreeTime(gap)
                    }
                    BlockRow(
                        block = block,
                        onClick = { editing = block; editorOpen = true },
                        onToggleDone = { vm.toggleDone(block) },
                    )
                }
            }
        }
    }

    if (editorOpen) {
        BlockEditorSheet(
            existing = editing,
            date = date,
            defaultStartMinute = defaultStart(date, blocks),
            onDismiss = { editorOpen = false },
            onSave = { vm.save(it); editorOpen = false },
            onDelete = { vm.delete(it); editorOpen = false },
        )
    }
}

/** Next free slot: after the last block, and not in the past when planning today. */
private fun defaultStart(date: LocalDate, blocks: List<Block>): Int {
    val afterLast = blocks.maxOfOrNull { it.endMinute }
    val base = if (date == LocalDate.now()) {
        val now = LocalTime.now()
        val rounded = ((now.hour * 60 + now.minute + 14) / 15) * 15
        maxOf(rounded, afterLast ?: 0)
    } else {
        afterLast ?: (8 * 60)
    }
    return base.coerceAtMost(23 * 60 + 45)
}

@Composable
private fun DayHeader(date: LocalDate, busyDays: Set<LocalDate>, onSelect: (LocalDate) -> Unit) {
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

@Composable
private fun BlockRow(block: Block, onClick: () -> Unit, onToggleDone: () -> Unit) {
    val color = BlockColors[block.colorIndex]
    val pillHeight = (block.durationMinutes * 0.9f).coerceIn(52f, 180f).dp
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.width(48.dp).height(pillHeight), verticalArrangement = Arrangement.SpaceBetween) {
            Text(formatMinute(block.startMinute), style = MaterialTheme.typography.labelMedium)
            if (block.durationMinutes >= 45) {
                Text(
                    formatMinute(block.endMinute),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            Modifier
                .width(48.dp)
                .height(pillHeight)
                .clip(RoundedCornerShape(24.dp))
                .background(if (block.done) color.copy(alpha = 0.35f) else color),
            contentAlignment = Alignment.TopCenter,
        ) {
            Icon(
                IconCatalog.icon(block.iconKey),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.padding(top = 14.dp).size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(top = 6.dp)) {
            Text(
                "${formatMinute(block.startMinute)} - ${formatMinute(block.endMinute)} (${formatDuration(block.durationMinutes)})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                block.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (block.done) TextDecoration.LineThrough else null,
                color = if (block.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onToggleDone) {
            Icon(
                if (block.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (block.done) "Mark not done" else "Mark done",
                tint = color,
            )
        }
    }
}

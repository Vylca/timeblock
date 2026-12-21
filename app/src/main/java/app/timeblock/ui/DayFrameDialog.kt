package app.timeblock.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import app.timeblock.data.DayFrame

/** Sets wake up and sleep times. On first launch it can't be dismissed without saving. */
@Composable
fun DayFrameDialog(
    current: DayFrame?,
    onSave: (DayFrame) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstLaunch = current == null
    var wake by rememberSaveable { mutableIntStateOf(current?.wakeMinute ?: 7 * 60) }
    var sleep by rememberSaveable { mutableIntStateOf(current?.sleepMinute ?: 23 * 60) }

    AlertDialog(
        onDismissRequest = { if (!firstLaunch) onDismiss() },
        properties = DialogProperties(dismissOnClickOutside = !firstLaunch, dismissOnBackPress = !firstLaunch),
        title = { Text(if (firstLaunch) "Set up your day" else "Your day") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (firstLaunch) {
                    Text(
                        "When do you usually wake up and go to sleep? Every day is planned between the two. You can change this later.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = BlockColors[2])
                        Text("Wake up", style = MaterialTheme.typography.labelLarge)
                        TimeWheel(wake, { wake = it })
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = BlockColors[6])
                        Text("Sleep", style = MaterialTheme.typography.labelLarge)
                        TimeWheel(sleep, { sleep = it })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(DayFrame(wake, sleep)) }) { Text("Save") } },
        dismissButton = if (firstLaunch) null else {
            { TextButton(onClick = onDismiss) { Text("Cancel") } }
        },
    )
}

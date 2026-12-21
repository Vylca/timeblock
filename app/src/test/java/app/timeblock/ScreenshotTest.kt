package app.timeblock

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import app.timeblock.data.Block
import app.timeblock.data.DayFrame
import app.timeblock.ui.BlockEditorSheet
import app.timeblock.ui.DayFrameDialog
import app.timeblock.ui.TimeblockTheme
import app.timeblock.ui.TimelineScreen
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders the real screens to PNGs under build/screenshots, to check layout without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test fun timeline() {
        val application = ApplicationProvider.getApplicationContext<TimeblockApp>()
        application.dayPrefs.set(DayFrame(7 * 60, 23 * 60))
        val today = LocalDate.now().toEpochDay()
        runBlocking {
            listOf(
                Block(title = "Gym", iconKey = "gym", colorIndex = 0, epochDay = today, startMinute = 7 * 60 + 30, durationMinutes = 60, done = true),
                Block(title = "Deep work on the side project", iconKey = "code", colorIndex = 6, epochDay = today, startMinute = 9 * 60, durationMinutes = 120),
                Block(title = "Lunch", iconKey = "lunch", colorIndex = 1, epochDay = today, startMinute = 12 * 60, durationMinutes = 45),
                Block(title = "Emails", iconKey = "email", colorIndex = 5, epochDay = today, startMinute = 13 * 60, durationMinutes = 15),
            ).forEach { application.repository.save(it) }
        }
        compose.setContent { TimeblockTheme { TimelineScreen() } }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/screenshots/timeline.png")
    }

    @Test fun editor() {
        compose.setContent {
            TimeblockTheme {
                BlockEditorSheet(
                    existing = null, date = LocalDate.now(), defaultStartMinute = 8 * 60,
                    onDismiss = {}, onSave = {}, onDelete = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/screenshots/editor.png")
    }

    @Test fun firstLaunch() {
        compose.setContent {
            TimeblockTheme {
                DayFrameDialog(current = null, onSave = {}, onDismiss = {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/screenshots/first_launch.png")
    }
}

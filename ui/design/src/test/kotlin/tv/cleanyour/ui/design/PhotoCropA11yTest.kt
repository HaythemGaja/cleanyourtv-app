package tv.cleanyour.ui.design

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import tv.cleanyour.ui.design.component.PhotoCropContent
import tv.cleanyour.ui.design.theme.CytTheme

// Pass 4: the crop's zoom and pan were pinch-and-drag only. TalkBack custom actions and
// arrow/+/- keys (a D-pad sends the arrows) now reach the same zoom/pan, clamped as the
// gesture clamps them. "Use this crop" reports what they settled on.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h1000dp-xhdpi")
class PhotoCropA11yTest {

    @get:Rule
    val compose = createComposeRule()

    private val frameCd = "Your photo as the TV will show it, with the clock, the buttons and the dock drawn over it."

    private class Capture {
        var zoom = -1f; var panX = 99f; var panY = 99f
    }

    private fun setCrop(capture: Capture) {
        val photo = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888).asImageBitmap()
        compose.setContent {
            CytTheme {
                PhotoCropContent(photo, null, 10, null,
                    onUse = { z, x, y, _ -> capture.zoom = z; capture.panX = x; capture.panY = y },
                    onCancel = {})
            }
        }
    }

    private fun useThisCrop(capture: Capture) {
        compose.onNodeWithText("Use this crop").performClick()
        compose.mainClock.advanceTimeByFrame()
    }

    @Test fun talkBackActionsZoomAndPan() {
        val capture = Capture()
        setCrop(capture)
        fun action(label: String) {
            val node = compose.onNodeWithContentDescription(frameCd).fetchSemanticsNode()
            val actions = node.config[SemanticsActions.CustomActions]
            actions.first { it.label == label }.action()
        }
        action("Zoom in")
        action("Pan right")
        useThisCrop(capture)
        assertEquals(1.25f, capture.zoom, 0.001f)
        assertEquals(0.2f, capture.panX, 0.001f)
        assertEquals(0f, capture.panY, 0.001f)

        // Pan back while still zoomed (at zoom 1 this photo has no horizontal room, as with the
        // gesture), then zoom back out.
        action("Pan left")
        action("Zoom out")
        useThisCrop(capture)
        assertEquals(1f, capture.zoom, 0.001f)
        assertEquals(0f, capture.panX, 0.001f)
    }

    @Test fun keysZoomAndPan() {
        val capture = Capture()
        setCrop(capture)
        compose.onNodeWithContentDescription(frameCd).performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithContentDescription(frameCd).performKeyInput { pressKey(Key.Plus) }
        compose.onNodeWithContentDescription(frameCd).performKeyInput { pressKey(Key.DirectionRight) }
        useThisCrop(capture)
        assertEquals(1.25f, capture.zoom, 0.001f)
        assertEquals(0.2f, capture.panX, 0.001f)

        compose.onNodeWithContentDescription(frameCd).performKeyInput { pressKey(Key.Minus) }
        useThisCrop(capture)
        assertEquals(1f, capture.zoom, 0.001f)
    }
}

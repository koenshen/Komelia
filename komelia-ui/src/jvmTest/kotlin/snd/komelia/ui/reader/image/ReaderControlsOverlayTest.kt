package snd.komelia.ui.reader.image

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import snd.komelia.settings.model.ReaderTapAction
import snd.komelia.ui.reader.image.common.ReaderControlsOverlay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class ReaderControlsOverlayTest {
    @Test
    fun touchAndMouseUseCurrentSettingsAndNeverTurnWhileDismissingMenu() = runBlocking {
        val actions = mutableStateOf(ReaderTapActions())
        val direction = mutableStateOf(LayoutDirection.Ltr)
        val menu = mutableStateOf(false)
        val turns = mutableListOf<Int>()
        val scene = ImageComposeScene(300, 200, density = Density(1f), coroutineContext = coroutineContext) {
            ReaderControlsOverlay(
                readingDirection = direction.value,
                tapActions = actions.value,
                onNextPageClick = { turns.add(1) },
                onPrevPageClick = { turns.add(-1) },
                isSettingsMenuOpen = menu.value,
                onSettingsMenuToggle = { menu.value = !menu.value },
                modifier = Modifier
            ) {}
        }

        suspend fun tap(x: Float, type: PointerType) {
            scene.render().close()
            yield()
            scene.sendPointerEvent(PointerEventType.Press, Offset(x, 100f), type = type)
            scene.sendPointerEvent(PointerEventType.Release, Offset(x, 100f), type = type)
            yield()
        }

        try {
            tap(10f, PointerType.Touch)
            direction.value = LayoutDirection.Rtl
            tap(10f, PointerType.Touch)
            assertEquals(listOf(-1, 1), turns)

            actions.value = ReaderTapActions(ReaderTapAction.NEXT, ReaderTapAction.NEXT)
            tap(290f, PointerType.Mouse)
            tap(10f, PointerType.Touch)
            tap(150f, PointerType.Touch)
            assertTrue(menu.value)
            tap(290f, PointerType.Mouse)
            assertFalse(menu.value)
            assertEquals(listOf(-1, 1, 1, 1), turns)
        } finally {
            scene.close()
        }
    }
}

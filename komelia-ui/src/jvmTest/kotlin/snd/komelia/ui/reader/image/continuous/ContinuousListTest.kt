package snd.komelia.ui.reader.image.continuous

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import snd.komelia.ui.reader.image.PageMetadata
import snd.komga.client.book.KomgaBookId
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalComposeUiApi::class)
class ContinuousListTest {
    @Test fun leftToRight() = checkTurns(vertical = false, reversed = false)
    @Test fun rightToLeft() = checkTurns(vertical = false, reversed = true)
    @Test fun topToBottom() = checkTurns(vertical = true, reversed = false)

    private fun checkTurns(vertical: Boolean, reversed: Boolean) = runBlocking {
        val state = LazyListState(firstVisibleItemIndex = 1, firstVisibleItemScrollOffset = 50)
        val viewport = PageTurnViewport(200, 1f, 0f, reversed)
        val lengths = listOf(200, 100, 100, 85, 510, 210, 200, 200)
        val pages = lengths.indices.map { PageMetadata(KomgaBookId("book"), it + 1, null) }
        lateinit var scope: CoroutineScope
        val scene = ImageComposeScene(200, 200, density = Density(1f), coroutineContext = coroutineContext) {
            scope = rememberCoroutineScope()
            if (vertical) {
                LazyColumn(Modifier.fillMaxSize(), state = state) {
                    items(lengths.size, key = { pages[it] }) { Box(Modifier.size(lengths[it].dp)) }
                }
            } else {
                LazyRow(Modifier.fillMaxSize(), state = state, reverseLayout = reversed) {
                    items(lengths.size, key = { pages[it] }) { Box(Modifier.size(lengths[it].dp)) }
                }
            }
        }

        var time = 0L
        suspend fun frame() {
            scene.render(time).close()
            time += 16_666_667
            yield()
        }

        suspend fun turn(forward: Boolean, expectedIndex: Int, expectedOffset: Int = 0) {
            val job = scope.async { state.turnByPage(viewport, forward, spacing = 10) }
            repeat(180) { if (!job.isCompleted) frame() }
            check(job.isCompleted) { "Page animation did not finish" }
            job.await()
            assertEquals(expectedIndex, state.firstVisibleItemIndex)
            assertEquals(expectedOffset, state.firstVisibleItemScrollOffset)
        }

        try {
            frame()
            turn(true, 2) // The first click only consumes the remaining half page.
            turn(true, 3)
            turn(false, 2)
            turn(true, 3)
            turn(true, 4)
            turn(true, 4, 200)
            turn(true, 4, 400)
            turn(true, 5)
            turn(true, 6)
            turn(false, 5)
            turn(false, 4, 300) // Enter the end of the preceding long page.
            turn(false, 4, 100)
            turn(false, 4)
            turn(false, 3)
        } finally {
            scene.close()
        }
    }
}

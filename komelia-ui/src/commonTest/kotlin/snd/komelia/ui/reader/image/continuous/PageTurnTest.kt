package snd.komelia.ui.reader.image.continuous

import kotlin.test.Test
import kotlin.test.assertEquals

class PageTurnTest {
    private val viewport = PageTurnViewport(2000, 1f, 0f, false)

    @Test
    fun halfPageOffsetSnapsToNearestBoundaryInRequestedDirection() {
        assertEquals(PageTurnTarget(2, 0), viewport.target(1, -500, 1000, 0, forward = true))
        assertEquals(PageTurnTarget(1, 0), viewport.target(1, -500, 1000, 0, forward = false))
    }

    @Test
    fun advanceOneItemRegardlessOfVisiblePageCount() {
        for (width in listOf(1000, 2000, 2500, 4000)) {
            val view = PageTurnViewport(width, 1f, 0f, false)
            assertEquals(PageTurnTarget(3, 0), view.target(2, 0, 1000, 0, forward = true))
            // The preceding item may be a different width, including a trailing gap.
            assertEquals(PageTurnTarget(1, 0), view.target(1, -830, 830, 30, forward = false))
        }
    }

    @Test
    fun longImagesStepByAtMostOneVisibleScreenAndSkipTrailingSpace() {
        assertEquals(PageTurnTarget(2, 2000), viewport.target(2, 0, 5010, 10, forward = true))
        assertEquals(PageTurnTarget(2, 4000), viewport.target(2, -2000, 5010, 10, forward = true))
        assertEquals(PageTurnTarget(3, 0), viewport.target(2, -4000, 5010, 10, forward = true))
        assertEquals(PageTurnTarget(2, 3000), viewport.target(2, -5010, 5010, 10, forward = false))
        assertEquals(PageTurnTarget(2, 1000), viewport.target(2, -3000, 5010, 10, forward = false))
        assertEquals(PageTurnTarget(2, 0), viewport.target(2, -1000, 5010, 10, forward = false))
        assertEquals(PageTurnTarget(3, 0), viewport.target(2, 0, 2010, 10, forward = true))
    }

    @Test
    fun zoomAndMirroredPanPreserveTheLeadingEdge() {
        for (reversed in listOf(false, true)) {
            val view = PageTurnViewport(2000, 2f, if (reversed) -200f else 200f, reversed)
            assertEquals(400, view.start)
            assertEquals(PageTurnTarget(4, -400), view.target(3, 0, 900, 0, forward = true))
            assertEquals(PageTurnTarget(3, -400), view.target(3, 0, 900, 0, forward = false))
            assertEquals(PageTurnTarget(3, 1000), view.target(3, 0, 2500, 0, forward = true))
        }
    }
}

package snd.komelia.ui.reader.image.continuous

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import snd.komelia.ui.reader.image.PageMetadata
import kotlin.math.roundToInt

internal data class PageTurnTarget(val index: Int, val scrollOffset: Int)

internal suspend fun LazyListState.turnByPage(viewport: PageTurnViewport, forward: Boolean, spacing: Int) {
    if (forward && !canScrollForward) return
    if (!forward && !canScrollBackward) return

    // At an exact boundary the previous page is not measured. Expose one pixel
    // to get its real size, so going back into a long strip won't skip its end.
    val peek = if (!forward && viewport.start == 0 && firstVisibleItemScrollOffset == 0) {
        -scrollBy(-1f).roundToInt()
    } else 0
    val layout = layoutInfo
    val edge = viewport.start + peek
    val item = if (forward) {
        layout.visibleItemsInfo.firstOrNull { it.offset + it.size > edge }
    } else {
        layout.visibleItemsInfo.lastOrNull { it.offset < edge }
    } ?: return

    // Chapter separators are separate stops, without the gap appended to images.
    val gap = if (item.key is PageMetadata) spacing else 0
    val target = viewport.target(item.index, item.offset - peek, item.size, gap, forward)
    if (target.index < layout.totalItemsCount) animateScrollToItem(target.index, target.scrollOffset)
}

/** List coordinates increase in reading order, including in a reversed LazyRow. */
internal class PageTurnViewport(length: Int, scale: Float, translation: Float, reversed: Boolean) {
    private val visibleLength = (length / scale).roundToInt().coerceAtLeast(1)
    // The outer graphics layer zooms around its centre and then pans in physical pixels.
    private val pan = if (reversed) -translation else translation
    val start = ((length - length / scale) / 2 - pan / scale).roundToInt().coerceAtLeast(0)

    /** The item touching the leading edge in the requested direction includes its trailing gap. */
    fun target(index: Int, offset: Int, size: Int, spacing: Int, forward: Boolean): PageTurnTarget {
        val imageLength = (size - spacing).coerceAtLeast(0)
        val position = (start - offset).coerceIn(0, imageLength)
        return when {
            forward && imageLength - position <= visibleLength -> PageTurnTarget(index + 1, -start)
            forward -> PageTurnTarget(index, position + visibleLength - start)
            else -> PageTurnTarget(index, (position - visibleLength).coerceAtLeast(0) - start)
        }
    }
}

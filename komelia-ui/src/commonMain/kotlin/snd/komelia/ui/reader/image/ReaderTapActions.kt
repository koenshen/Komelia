package snd.komelia.ui.reader.image

import androidx.compose.ui.unit.LayoutDirection
import snd.komelia.settings.model.ReaderTapAction

data class ReaderTapActions(
    val left: ReaderTapAction = ReaderTapAction.AUTO,
    val right: ReaderTapAction = ReaderTapAction.AUTO,
) {
    enum class Target { PREVIOUS, NEXT, SETTINGS }

    fun targetAt(x: Float, width: Int, direction: LayoutDirection, settingsOpen: Boolean): Target {
        val third = width / 3f
        if (settingsOpen || x in third..(2 * third)) return Target.SETTINGS

        val isLeft = x < third
        return when (if (isLeft) left else right) {
            ReaderTapAction.PREVIOUS -> Target.PREVIOUS
            ReaderTapAction.NEXT -> Target.NEXT
            ReaderTapAction.AUTO -> {
                val nextOnLeft = direction == LayoutDirection.Rtl
                if (isLeft == nextOnLeft) Target.NEXT else Target.PREVIOUS
            }
        }
    }
}

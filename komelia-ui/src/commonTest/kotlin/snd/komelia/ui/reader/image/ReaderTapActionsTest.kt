package snd.komelia.ui.reader.image

import androidx.compose.ui.unit.LayoutDirection
import snd.komelia.settings.model.ReaderTapAction
import snd.komelia.ui.reader.image.ReaderTapActions.Target
import kotlin.test.Test
import kotlin.test.assertEquals

class ReaderTapActionsTest {
    @Test
    fun sidesAreIndependentAndOnlyAutoFollowsDirection() {
        for (direction in LayoutDirection.entries) {
            val ltr = direction == LayoutDirection.Ltr
            val fixed = mapOf(ReaderTapAction.PREVIOUS to Target.PREVIOUS, ReaderTapAction.NEXT to Target.NEXT)
            val leftChoices = fixed + (ReaderTapAction.AUTO to if (ltr) Target.PREVIOUS else Target.NEXT)
            val rightChoices = fixed + (ReaderTapAction.AUTO to if (ltr) Target.NEXT else Target.PREVIOUS)
            for ((left, expectedLeft) in leftChoices) {
                for ((right, expectedRight) in rightChoices) {
                    val taps = ReaderTapActions(left, right)
                    assertEquals(expectedLeft, taps.targetAt(99f, 300, direction, false))
                    assertEquals(expectedRight, taps.targetAt(201f, 300, direction, false))
                }
            }
        }
    }

    @Test
    fun middleThirdIncludingBothBoundariesAlwaysTogglesSettings() {
        val taps = ReaderTapActions(ReaderTapAction.NEXT, ReaderTapAction.NEXT)
        for (x in listOf(100f, 150f, 200f)) {
            assertEquals(Target.SETTINGS, taps.targetAt(x, 300, LayoutDirection.Rtl, false))
        }
    }

    @Test
    fun openMenuTakesPriorityAcrossTheWholeReader() {
        val taps = ReaderTapActions(ReaderTapAction.NEXT, ReaderTapAction.PREVIOUS)
        for (x in listOf(0f, 150f, 299f)) {
            assertEquals(Target.SETTINGS, taps.targetAt(x, 300, LayoutDirection.Ltr, true))
        }
    }
}

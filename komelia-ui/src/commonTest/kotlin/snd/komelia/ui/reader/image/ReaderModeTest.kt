package snd.komelia.ui.reader.image

import snd.komelia.settings.model.DefaultReaderMode
import snd.komelia.settings.model.ReaderType
import snd.komga.client.common.KomgaReadingDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class ReaderModeTest {
    @Test
    fun explicitModesOverrideEverySeriesDirection() {
        for (direction in KomgaReadingDirection.entries + null) {
            assertEquals(ReaderType.CONTINUOUS, DefaultReaderMode.CONTINUOUS.readerTypeFor(direction, ReaderType.PAGED))
            assertEquals(ReaderType.PAGED, DefaultReaderMode.PAGED.readerTypeFor(direction, ReaderType.CONTINUOUS))
        }
    }

    @Test
    fun automaticModeKeepsTheSeriesAndFallbackRules() {
        val auto = DefaultReaderMode.AUTO
        assertEquals(ReaderType.PAGED, auto.readerTypeFor(KomgaReadingDirection.LEFT_TO_RIGHT, ReaderType.CONTINUOUS))
        assertEquals(ReaderType.PAGED, auto.readerTypeFor(KomgaReadingDirection.RIGHT_TO_LEFT, ReaderType.CONTINUOUS))
        assertEquals(ReaderType.CONTINUOUS, auto.readerTypeFor(KomgaReadingDirection.WEBTOON, ReaderType.PAGED))
        assertEquals(ReaderType.PANELS, auto.readerTypeFor(KomgaReadingDirection.VERTICAL, ReaderType.PANELS))
        assertEquals(ReaderType.CONTINUOUS, auto.readerTypeFor(null, ReaderType.CONTINUOUS))
    }
}

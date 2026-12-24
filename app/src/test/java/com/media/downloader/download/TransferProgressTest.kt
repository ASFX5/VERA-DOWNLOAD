package com.media.downloader.download

import org.junit.Assert.*
import org.junit.Test

class TransferProgressTest {
    @Test fun parsesOnlyCompleteValidRange() {
        assertEquals(ByteRange(5, 9, 10), ByteRange.parse("bytes 5-9/10"))
        assertEquals(5L, ByteRange.parse("bytes 5-9/10")!!.length)
        for (invalid in listOf(null, "bytes */10", "bytes 9-5/10", "bytes 0-10/10", "bytes 0-1/*", "garbage")) {
            assertNull(ByteRange.parse(invalid))
        }
    }
    @Test fun tracksBothStreamsWithoutDoubleCounting() {
        val progress = TrackProgress(100)
        assertEquals(10L to 100L, progress.update(0, 10, 80))
        assertEquals(15L to 100L, progress.update(1, 5, 20))
        assertEquals(85L to 100L, progress.update(0, 80, 80))
        assertEquals(100L to 100L, progress.update(1, 20, 20))
    }
    @Test fun unknownTotalAndRetryAreHonest() {
        val progress = TrackProgress(0)
        assertEquals(5L to 0L, progress.update(0, 5, 80))
        assertEquals(8L to 100L, progress.update(1, 3, 20))
        assertEquals(3L to 100L, progress.update(0, 0, 80))
    }
}

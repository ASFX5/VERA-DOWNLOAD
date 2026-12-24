package com.media.downloader.download

internal data class ByteRange(val start: Long, val end: Long, val total: Long) {
    val length: Long get() = end - start + 1
    companion object {
        private val pattern = Regex("bytes (\\d+)-(\\d+)/(\\d+)")
        fun parse(header: String?): ByteRange? {
            val match = pattern.matchEntire(header ?: return null) ?: return null
            val start = match.groupValues[1].toLongOrNull() ?: return null
            val end = match.groupValues[2].toLongOrNull() ?: return null
            val total = match.groupValues[3].toLongOrNull() ?: return null
            if (start < 0 || end < start || end >= total) return null
            return ByteRange(start, end, total)
        }
    }
}

/** Caller serializes updates from the two independent streams. */
internal class TrackProgress(private val estimate: Long) {
    private val bytes = LongArray(2)
    private val totals = LongArray(2)
    fun update(track: Int, done: Long, total: Long): Pair<Long, Long> {
        bytes[track] = done.coerceAtLeast(0L)
        totals[track] = total.coerceAtLeast(0L)
        val transferred = bytes.sum()
        val expected = if (totals.all { it > 0L }) totals.sum() else estimate
        return transferred to if (expected > 0L) maxOf(expected, transferred) else 0L
    }
}

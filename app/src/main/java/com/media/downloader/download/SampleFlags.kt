package com.media.downloader.download

import android.media.MediaCodec
import android.media.MediaExtractor

internal fun sampleBufferFlags(flags: Int): Int {
    require(flags and MediaExtractor.SAMPLE_FLAG_ENCRYPTED == 0) { "Encrypted media is not supported" }
    var result = 0
    if (flags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) result = result or MediaCodec.BUFFER_FLAG_KEY_FRAME
    if (flags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME != 0) result = result or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
    return result
}

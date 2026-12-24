package com.media.downloader.download

import android.media.MediaCodec
import android.media.MediaExtractor
import org.junit.Assert.assertEquals
import org.junit.Test

class SampleFlagsTest {
    @Test fun ordinarySamplesHaveNoBufferFlags() {
        assertEquals(0, sampleBufferFlags(0))
    }

    @Test fun syncSamplesAreKeyFrames() {
        assertEquals(MediaCodec.BUFFER_FLAG_KEY_FRAME, sampleBufferFlags(MediaExtractor.SAMPLE_FLAG_SYNC))
    }

    @Test fun partialFramesDoNotBecomeEndOfStream() {
        assertEquals(MediaCodec.BUFFER_FLAG_PARTIAL_FRAME, sampleBufferFlags(MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME))
        assertEquals(
            MediaCodec.BUFFER_FLAG_KEY_FRAME or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME,
            sampleBufferFlags(MediaExtractor.SAMPLE_FLAG_SYNC or MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME)
        )
    }

    @Test(expected = IllegalArgumentException::class) fun encryptedSamplesAreNotCodecConfiguration() {
        sampleBufferFlags(MediaExtractor.SAMPLE_FLAG_ENCRYPTED or MediaExtractor.SAMPLE_FLAG_SYNC)
    }
}

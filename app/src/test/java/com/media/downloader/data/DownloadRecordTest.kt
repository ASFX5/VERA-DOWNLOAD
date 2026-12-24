package com.media.downloader.data

import com.media.downloader.core.MediaItem
import com.media.downloader.core.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadRecordTest {
    private val original = DownloadRecord(
        id = 1, sourceUrl = "content://provider/original", platform = "LOCAL",
        title = "Original", author = null, thumb = null, kind = "IMAGE", quality = null,
        mime = "image/png", fileName = "original.png", localUri = "content://provider/original",
        status = Status.DONE, bytes = 1, total = 1, error = null, createdAt = 0
    )

    @Test fun importedReferencesRemainProtectedAfterRollback() {
        assertTrue(original.isImported)
        assertTrue(original.copy(status = Status.ERROR).isImported)
    }

    @Test fun existingDownloadsKeepTheirDeletionBehavior() {
        listOf("YOUTUBE", "TIKTOK", "INSTAGRAM", "FACEBOOK", "UNKNOWN").forEach {
            assertFalse(original.copy(platform = it).isImported)
        }
    }

    @Test fun completedDownloadWithLocalUriCanBeShared() {
        val video = original.copy(
            platform = "TIKTOK",
            kind = "VIDEO",
            mime = "video/mp4",
            fileName = "clip.mp4",
            localUri = "content://media/external/video/media/42",
            status = Status.DONE
        )
        assertTrue(video.canShare)
        assertTrue(original.canShare)
    }

    @Test fun unfinishedOrMissingUriDownloadsCannotBeShared() {
        listOf(Status.QUEUED, Status.RUNNING, Status.ERROR).forEach { status ->
            assertFalse(original.copy(status = status).canShare)
        }
        assertFalse(original.copy(localUri = null).canShare)
        assertFalse(original.copy(localUri = "   ").canShare)
    }

    @Test fun matchesFollowsSourceKindAndNullSafeQuality() {
        val videoHd = original.copy(
            sourceUrl = "https://www.tiktok.com/@u/video/123",
            kind = "VIDEO",
            quality = "1080p"
        )
        assertTrue(videoHd.matches("https://www.tiktok.com/@u/video/123", "VIDEO", "1080p"))
        assertFalse(videoHd.matches("https://www.tiktok.com/@u/video/123", "VIDEO", "720p"))
        assertFalse(videoHd.matches("https://www.tiktok.com/@u/video/123", "AUDIO", "1080p"))
        assertFalse(videoHd.matches("https://www.tiktok.com/@u/video/999", "VIDEO", "1080p"))

        val audioNoQuality = videoHd.copy(kind = "AUDIO", quality = null)
        assertTrue(audioNoQuality.matches("https://www.tiktok.com/@u/video/123", "AUDIO", null))
        assertTrue(audioNoQuality.matches("https://www.tiktok.com/@u/video/123", "AUDIO", ""))
        assertFalse(audioNoQuality.matches("https://www.tiktok.com/@u/video/123", "AUDIO", "128k"))
    }

    @Test fun selectPrimaryItemRespectsHdPreferenceAndSkipsMultiImageAutoDownload() {
        val hd = MediaItem(MediaKind.VIDEO, "https://cdn/hd.mp4", "HD", "mp4", "video/mp4")
        val sd = MediaItem(MediaKind.VIDEO, "https://cdn/sd.mp4", "SD", "mp4", "video/mp4")
        val audio = MediaItem(MediaKind.AUDIO, "https://cdn/a.mp3", "Áudio original", "mp3", "audio/mpeg")
        assertEquals(hd, DownloadRules.selectPrimaryItem(listOf(hd, sd, audio), hdPreferred = true))
        assertEquals(sd, DownloadRules.selectPrimaryItem(listOf(hd, sd, audio), hdPreferred = false))

        val img1 = MediaItem(MediaKind.IMAGE, "https://cdn/1.jpg", "Imagem 1", "jpg", "image/jpeg")
        val img2 = MediaItem(MediaKind.IMAGE, "https://cdn/2.jpg", "Imagem 2", "jpg", "image/jpeg")
        assertEquals(img1, DownloadRules.selectPrimaryItem(listOf(img1), hdPreferred = true))
        assertNull(DownloadRules.selectPrimaryItem(listOf(img1, img2), hdPreferred = true))
    }

    @Test fun pendingBatchImagesIsOnlyActiveForUnfinishedMultiImageCarousels() {
        val url = "https://www.tiktok.com/@u/photo/9"
        val hd = MediaItem(MediaKind.VIDEO, "https://cdn/hd.mp4", "HD", "mp4", "video/mp4")
        val sd = MediaItem(MediaKind.VIDEO, "https://cdn/sd.mp4", "SD", "mp4", "video/mp4")
        val audio = MediaItem(MediaKind.AUDIO, "https://cdn/a.mp3", "Áudio original", "mp3", "audio/mpeg")
        assertTrue(DownloadRules.pendingBatchImages(url, listOf(hd, sd, audio), emptyList()).isEmpty())

        val img1 = MediaItem(MediaKind.IMAGE, "https://cdn/1.jpg", "Imagem 1", "jpg", "image/jpeg")
        val img2 = MediaItem(MediaKind.IMAGE, "https://cdn/2.jpg", "Imagem 2", "jpg", "image/jpeg")
        assertTrue(DownloadRules.pendingBatchImages(url, listOf(img1), emptyList()).isEmpty())
        assertEquals(listOf(img1, img2), DownloadRules.pendingBatchImages(url, listOf(img1, img2, audio), emptyList()))

        val doneImg1 = original.copy(sourceUrl = url, kind = "IMAGE", quality = "Imagem 1", status = Status.DONE)
        val runningImg2 = original.copy(sourceUrl = url, kind = "IMAGE", quality = "Imagem 2", status = Status.RUNNING)
        assertEquals(listOf(img2), DownloadRules.pendingBatchImages(url, listOf(img1, img2), listOf(doneImg1)))
        assertTrue(DownloadRules.pendingBatchImages(url, listOf(img1, img2), listOf(doneImg1, runningImg2)).isEmpty())
    }

    @Test fun audioDetectionCoversKindAndMimeType() {
        assertFalse(original.isAudio)
        assertFalse(original.copy(kind = "VIDEO", mime = "video/mp4").isAudio)
        assertTrue(original.copy(kind = "AUDIO", mime = "audio/mpeg").isAudio)
        assertTrue(original.copy(kind = "AUDIO", mime = "audio/mp4").isAudio)
        assertTrue(original.copy(kind = "LOCAL", mime = "audio/ogg").isAudio)
    }
}

package com.media.downloader.core

import com.media.downloader.i18n.I18n
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoreAndI18nTest {

    @Test
    fun platformOf_acceptsLegitimateHostsAndSubdomains() {
        assertEquals(Platform.TIKTOK, LinkDetector.platformOf("https://www.tiktok.com/@user/video/123"))
        assertEquals(Platform.TIKTOK, LinkDetector.platformOf("https://vm.tiktok.com/ZM123/"))
        assertEquals(Platform.TIKTOK, LinkDetector.platformOf("https://tiktok.com/@user/video/123"))
        assertEquals(Platform.YOUTUBE, LinkDetector.platformOf("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals(Platform.YOUTUBE, LinkDetector.platformOf("https://m.youtube.com/watch?v=123"))
        assertEquals(Platform.INSTAGRAM, LinkDetector.platformOf("https://www.instagram.com/reel/abc/"))
        assertEquals(Platform.FACEBOOK, LinkDetector.platformOf("https://fb.watch/xyz/"))
        assertEquals(Platform.FACEBOOK, LinkDetector.platformOf("https://m.facebook.com/watch/?v=123"))
    }

    @Test
    fun platformOf_rejectsLookalikeSuffixSpoofDomains() {
        assertEquals(Platform.UNKNOWN, LinkDetector.platformOf("https://eviltiktok.com/@user/video/123"))
        assertEquals(Platform.UNKNOWN, LinkDetector.platformOf("https://phishingyoutube.com/watch?v=123"))
        assertEquals(Platform.UNKNOWN, LinkDetector.platformOf("https://myinstagram.com/reel/1"))
        assertEquals(Platform.UNKNOWN, LinkDetector.platformOf("https://fakefacebook.com/video"))
    }

    @Test
    fun htmlUtil_metaEscapesSpecialRegexCharacters() {
        val html = """<meta property="og:title" content="Test &amp; Title">"""
        assertEquals("Test & Title", HtmlUtil.meta(html, "og:title"))
        assertNull(HtmlUtil.meta(html, "og.*title"))
    }

    @Test
    fun i18n_translateWithDictionaryFormatsIntegerTemplatesWithoutThrowing() {
        val en = mapOf(
            "__downloads" to "%d downloads",
            "__added" to "%d downloads added",
            "__batch_done" to "%d queued, %d failed",
            "__video" to "Video %s"
        )
        assertEquals("5 downloads", I18n.translateWithDictionary(en, "5 downloads"))
        assertEquals("3 downloads added", I18n.translateWithDictionary(en, "3 downloads adicionados"))
        assertEquals("4 queued, 1 failed", I18n.translateWithDictionary(en, "4 adicionados à fila, 1 falharam"))
        assertEquals("Video HD", I18n.translateWithDictionary(en, "Vídeo HD"))
    }
}

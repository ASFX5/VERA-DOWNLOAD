package com.media.downloader.core

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedbackTest {
    @Test fun recipientResolvesToCommercialSupportEmail() {
        assertEquals("support@soluxmart.com", Feedback.recipient())
    }
}

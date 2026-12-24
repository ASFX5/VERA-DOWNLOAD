package com.media.downloader.overlay

import android.content.Context
import com.media.downloader.core.LinkDetector
import com.media.downloader.core.MediaKind
import com.media.downloader.core.Platform
import com.media.downloader.data.Graph
import com.media.downloader.download.Downloads
import com.media.downloader.download.EnqueueState

object OverlayDownloader {
    suspend fun enqueue(context: Context, text: String): Result<String> {
        val urls = LinkDetector.extractAll(text)
            .filter { LinkDetector.platformOf(it) == Platform.TIKTOK }
        if (urls.isEmpty()) {
            return Result.failure(IllegalStateException("Copie um link do TikTok primeiro"))
        }
        return runCatching {
            val result = Graph.parsers.parse(urls.first())
            val item = result.items.firstOrNull { it.kind == MediaKind.VIDEO }
                ?: result.items.firstOrNull()
                ?: error("Nenhum vídeo encontrado")
            val enqueued = Downloads.enqueue(context, result, item)
            when (enqueued.state) {
                EnqueueState.DONE -> "Este item já foi baixado"
                EnqueueState.QUEUED -> "Este download já está na fila"
                EnqueueState.NEW -> "Download adicionado à fila"
            }
        }
    }
}

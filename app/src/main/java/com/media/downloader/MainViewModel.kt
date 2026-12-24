package com.media.downloader

import android.app.Application
import android.app.WallpaperManager
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import com.media.downloader.core.Feedback
import com.media.downloader.core.LinkDetector
import com.media.downloader.core.MediaItem
import com.media.downloader.core.MediaKind
import com.media.downloader.core.ParseResult
import com.media.downloader.data.DownloadRecord
import com.media.downloader.data.DownloadRules
import com.media.downloader.data.Graph
import com.media.downloader.data.SettingsState
import com.media.downloader.download.Downloads
import com.media.downloader.overlay.TikTokOverlayService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface Screen {
    data object Home : Screen
    data object Preview : Screen
    data object History : Screen
    data object Settings : Screen
    data object Vip : Screen
    data object HowTo : Screen
    data object Feedback : Screen
}

data class UiState(
    val screen: Screen = Screen.Home,
    val input: String = "",
    val loading: Boolean = false,
    val result: ParseResult? = null,
    val error: String? = null,
    val history: List<DownloadRecord> = emptyList(),
    val settings: SettingsState = SettingsState(),
    val toast: String? = null,
    val playingAudio: DownloadRecord? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var parseJob: Job? = null

    init {
        viewModelScope.launch {
            Graph.settings.state.collect { settings ->
                _state.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            Graph.history.state.collect { history ->
                _state.update { it.copy(history = history) }
            }
        }
    }

    fun onInput(value: String) = _state.update { it.copy(input = value) }

    fun paste(value: String) {
        _state.update { it.copy(input = value.trim()) }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    fun clearToast() = _state.update { it.copy(toast = null) }

    fun go(screen: Screen) = _state.update { it.copy(screen = screen, error = null) }

    fun back() {
        if (_state.value.screen != Screen.Home) {
            _state.update { it.copy(screen = Screen.Home) }
        }
    }

    fun parse(
        text: String? = null,
        allowAutoDownload: Boolean = false,
        startDownload: Boolean = false
    ) {
        val value = (text ?: _state.value.input).trim()
        if (value.isEmpty()) return
        val urls = LinkDetector.extractAll(value)
        if (urls.size > 1) {
            batchDownload(urls)
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        parseJob?.cancel()
        parseJob = viewModelScope.launch {
            try {
                val result = Graph.parsers.parse(value)
                _state.update { it.copy(loading = false, result = result, screen = Screen.Preview) }
                val shouldDownload = startDownload ||
                    (allowAutoDownload && _state.value.settings.autoDownload)
                if (shouldDownload) {
                    val autoItem = DownloadRules.selectPrimaryItem(
                        result.items,
                        _state.value.settings.hdPreferred
                    )
                    if (autoItem != null) {
                        Downloads.enqueue(getApplication(), result, autoItem)
                    }
                }
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                val raw = throwable.message ?: "Não foi possível analisar o link"
                val message = if (raw.contains("timeout", ignoreCase = true) ||
                    raw.contains("timed out", ignoreCase = true)
                ) {
                    "A plataforma demorou para responder. Tente novamente."
                } else {
                    raw
                }
                _state.update {
                    it.copy(loading = false, error = message)
                }
            }
        }
    }

    private fun batchDownload(urls: List<String>) {
        _state.update { it.copy(loading = true, error = null) }
        parseJob?.cancel()
        parseJob = viewModelScope.launch {
            for (url in urls) {
                try {
                    val result = Graph.parsers.parse(url)
                    val item = result.items.firstOrNull { it.kind == MediaKind.VIDEO }
                        ?: result.items.firstOrNull()
                    if (item != null) {
                        Downloads.enqueue(getApplication(), result, item)
                    }
                } catch (cancelled: Throwable) {
                    if (cancelled is CancellationException) throw cancelled
                }
            }
            _state.update {
                it.copy(
                    loading = false,
                    screen = Screen.History
                )
            }
        }
    }

    fun onShared(text: String) {
        val first = LinkDetector.extract(text) ?: return
        _state.update { it.copy(input = text.trim(), screen = Screen.Home) }
        parse(if (LinkDetector.extractAll(text).size > 1) text else first, allowAutoDownload = true)
    }

    fun download(item: MediaItem) {
        val result = _state.value.result ?: return
        Downloads.enqueue(getApplication(), result, item)
    }

    fun downloadItems(items: List<MediaItem>) {
        val result = _state.value.result ?: return
        if (items.isEmpty()) return
        items.forEach { Downloads.enqueue(getApplication(), result, it) }
    }

    fun downloadFirst(kind: MediaKind) {
        val result = _state.value.result ?: return
        val item = result.items.firstOrNull { it.kind == kind }
        if (item == null) {
            _state.update { it.copy(toast = "Este vídeo não tem ${if (kind == MediaKind.AUDIO) "áudio" else "essa opção"}") }
            return
        }
        download(item)
    }

    fun downloadAll() {
        val result = _state.value.result ?: return
        if (result.items.isEmpty()) return
        result.items.forEach { Downloads.enqueue(getApplication(), result, it) }
    }

    fun retryAllErrors() {
        val urls = _state.value.history
            .filter { it.status == "ERROR" }
            .map { it.sourceUrl }
            .distinct()
        if (urls.isEmpty()) return
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            for (url in urls) {
                try {
                    val result = Graph.parsers.parse(url)
                    val item = result.items.firstOrNull { it.kind == MediaKind.VIDEO }
                        ?: result.items.firstOrNull()
                    if (item != null) {
                        Downloads.enqueue(getApplication(), result, item)
                    }
                } catch (cancelled: Throwable) {
                    if (cancelled is CancellationException) throw cancelled
                }
            }
            _state.update {
                it.copy(loading = false)
            }
        }
    }

    fun showToast(message: String) {
        _state.update { it.copy(toast = message) }
    }

    fun openTikTok() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
    }

    fun shareApp() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Conheça o Media Link: baixe vídeos do TikTok, YouTube, Instagram e Facebook."
            )
        }
        val chooser = Intent.createChooser(send, "Recomendar o Media Link")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(chooser) }
    }

    fun downloadById(record: DownloadRecord) {
        if (!record.isDone || record.localUri == null) return
        open(record)
    }

    fun open(record: DownloadRecord) {
        if (record.isAudio && !record.localUri.isNullOrBlank()) {
            _state.update { it.copy(playingAudio = record) }
            return
        }
        openExternal(record)
    }

    fun openExternal(record: DownloadRecord) {
        val uri = record.localUri?.let { Uri.parse(it) } ?: return
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, record.mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
            .onFailure { _state.update { state -> state.copy(toast = "Nenhum app para abrir este arquivo") } }
    }

    fun closeAudioPlayer() {
        _state.update { it.copy(playingAudio = null) }
    }

    fun openAudioById(id: Long) {
        if (id <= 0L) return
        viewModelScope.launch {
            val found = _state.value.history.firstOrNull { it.id == id }
                ?: withTimeoutOrNull(1500) {
                    Graph.history.state.firstOrNull { list -> list.any { it.id == id } }
                        ?.firstOrNull { it.id == id }
                }
            if (found != null && found.isDone && found.isAudio && !found.localUri.isNullOrBlank()) {
                _state.update { it.copy(playingAudio = found) }
            }
        }
    }

    fun share(record: DownloadRecord) {
        if (!record.canShare) return
        val uri = record.localUri?.let { Uri.parse(it) } ?: return
        val send = Intent(Intent.ACTION_SEND)
            .setType(record.mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val chooser = Intent.createChooser(send, "Compartilhar")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(chooser) }
            .onFailure { _state.update { state -> state.copy(toast = "Não foi possível compartilhar") } }
    }

    fun delete(record: DownloadRecord) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            if (record.isRunning) Downloads.cancel(app, record.id)
            withContext(Dispatchers.IO) {
                val uri = record.localUri?.let { Uri.parse(it) }
                if (uri != null && !record.isImported) {
                    runCatching { app.contentResolver.delete(uri, null, null) }
                }
                Graph.history.delete(record.id)
            }
            _state.update {
                it.copy(
                    toast = "Download removido",
                    playingAudio = if (it.playingAudio?.id == record.id) null else it.playingAudio
                )
            }
        }
    }

    fun clearFinished() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val finished = Graph.history.state.value.filter { it.isDone || it.status == "ERROR" }
            withContext(Dispatchers.IO) {
                finished.forEach { record ->
                    if (!record.isImported) {
                        record.localUri?.let {
                            runCatching { app.contentResolver.delete(Uri.parse(it), null, null) }
                        }
                    }
                }
                Graph.history.clearFinished()
            }
            _state.update { it.copy(playingAudio = null) }
        }
    }

    fun setWallpaper(record: DownloadRecord) {
        if (record.kind != MediaKind.IMAGE.name) return
        val uri = record.localUri?.let { Uri.parse(it) } ?: return
        viewModelScope.launch {
            val app = getApplication<Application>()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    app.contentResolver.openInputStream(uri)?.use { stream ->
                        WallpaperManager.getInstance(app).setStream(stream)
                    }
                }
            }
            _state.update {
                it.copy(
                    toast = if (result.isSuccess) "Papel de parede definido"
                    else "Não foi possível definir o papel de parede"
                )
            }
        }
    }

    fun setRingtone(record: DownloadRecord) {
        if (record.kind != MediaKind.AUDIO.name) return
        val uri = record.localUri?.let { Uri.parse(it) } ?: return
        val app = getApplication<Application>()
        if (!Settings.System.canWrite(app)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                .setData(Uri.parse("package:${app.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { app.startActivity(intent) }
            _state.update { it.copy(toast = "Autorize alterar configurações do sistema") }
            return
        }
        runCatching {
            RingtoneManager.setActualDefaultRingtoneUri(app, RingtoneManager.TYPE_RINGTONE, uri)
        }
        _state.update { it.copy(toast = "Toque definido") }
    }

    fun openInBrowser() {
        val url = _state.value.result?.sourceUrl ?: _state.value.input
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
    }

    fun retry(record: DownloadRecord) {
        _state.update {
            it.copy(input = record.sourceUrl, loading = true, error = null, screen = Screen.History)
        }
        viewModelScope.launch {
            try {
                val result = Graph.parsers.parse(record.sourceUrl, forceRefresh = true)
                val item = result.items.firstOrNull { it.kind.name == record.kind && it.quality == record.quality }
                if (item == null) error("Nenhuma mídia disponível")
                Downloads.enqueue(getApplication(), result, item)
                _state.update {
                    it.copy(loading = false)
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        loading = false,
                        toast = throwable.message ?: "Falha ao tentar novamente"
                    )
                }
            }
        }
    }

    fun sendFeedback(category: String, message: String, contact: String) {
        val body = buildString {
            appendLine("Tipo: $category")
            appendLine()
            appendLine(message)
            if (contact.isNotBlank()) {
                appendLine()
                appendLine("Contato: $contact")
            }
            appendLine()
            appendLine("Versão: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL} — Android ${Build.VERSION.RELEASE}")
        }
        val uri = Uri.parse(
            "mailto:${Uri.encode(Feedback.recipient())}" +
                "?subject=${Uri.encode("[Media Link] $category")}" +
                "&body=${Uri.encode(body)}"
        )
        val intent = Intent(Intent.ACTION_SENDTO, uri)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val app = getApplication<Application>()
        if (intent.resolveActivity(app.packageManager) == null) {
            _state.update { it.copy(toast = "Nenhum app de e-mail encontrado") }
            return
        }
        runCatching { app.startActivity(intent) }
            .onFailure {
                _state.update { state -> state.copy(toast = "Não foi possível abrir o e-mail") }
            }
    }

    fun openSource(record: DownloadRecord) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(record.sourceUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
    }

    fun openAuthor(author: String) {
        val record = _state.value.history.firstOrNull { it.author == author } ?: return
        val url = if (record.platform.equals("TIKTOK", ignoreCase = true)) {
            "https://www.tiktok.com/@$author"
        } else {
            record.sourceUrl
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { getApplication<Application>().startActivity(intent) }
    }

    fun setAutoDownload(value: Boolean) = Graph.settings.setAutoDownload(value)
    fun setWifiOnly(value: Boolean) = Graph.settings.setWifiOnly(value)
    fun setHdPreferred(value: Boolean) = Graph.settings.setHdPreferred(value)
    fun setTheme(value: String) = Graph.settings.setTheme(value)
    fun setLanguage(value: String) = Graph.settings.setLanguage(value)

    fun setOverlayEnabled(value: Boolean) {
        Graph.settings.setOverlayEnabled(value)
        val app = getApplication<Application>()
        val intent = Intent(app, TikTokOverlayService::class.java)
        if (value) {
            runCatching { ContextCompat.startForegroundService(app, intent) }
        } else {
            app.stopService(intent)
        }
    }

    fun subscribeDemo() {
        Graph.settings.setPremium(true)
        _state.update { it.copy(toast = "VIP ativado no modo demonstração") }
    }

    fun cancelDemo() {
        Graph.settings.setPremium(false)
        _state.update { it.copy(toast = "Assinatura de demonstração cancelada") }
    }
}

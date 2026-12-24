package com.media.downloader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.media.downloader.data.Graph
import com.media.downloader.overlay.TikTokOverlayService
import com.media.downloader.ui.MediaLinkRoot
import com.media.downloader.ui.theme.MediaLinkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askForNotifications()
        startOverlayIfNeeded()
        setContent {
            val state by viewModel.state.collectAsState()
            MediaLinkTheme(theme = state.settings.theme, language = com.media.downloader.i18n.I18n.resolve(state.settings.language)) {
                MediaLinkRoot(viewModel)
            }
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun startOverlayIfNeeded() {
        if (Graph.settings.state.value.overlayEnabled && Settings.canDrawOverlays(this)) {
            runCatching {
                ContextCompat.startForegroundService(
                    this,
                    Intent(this, TikTokOverlayService::class.java)
                )
            }
        }
    }

    private fun askForNotifications() {        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val audioId = intent.getLongExtra("play_audio_id", -1L)
        if (audioId > 0L) {
            viewModel.openAudioById(audioId)
            return
        }
        val text = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        }
        if (!text.isNullOrBlank()) {
            viewModel.onShared(text)
        }
    }
}

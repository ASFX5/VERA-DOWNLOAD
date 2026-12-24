package com.media.downloader

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.media.downloader.data.Graph
import com.media.downloader.i18n.I18n

class MediaLinkApp : Application() {
    override fun onCreate() {
        super.onCreate()
        I18n.load(this)
        Graph.init(this)
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL,
            getString(R.string.channel_downloads),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setShowBadge(false)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL = "media_link_downloads"
    }
}

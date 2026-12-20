package com.example.bandamap.utils

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

object DeezerPlayer {
    private var exoPlayer: ExoPlayer? = null
    private var currentUrl: String? = null

    fun playPreview(context: Context, url: String, onStateChanged: (isPlaying: Boolean) -> Unit) {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build()
        }

        val player = exoPlayer!!
        if (currentUrl == url && player.isPlaying) {
            player.pause()
            onStateChanged(false)
            return
        }

        currentUrl = url
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
        onStateChanged(true)

        player.addListener(object : androidx.media3.common.Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onStateChanged(isPlaying)
            }
        })
    }

    fun stop() {
        exoPlayer?.stop()
        currentUrl = null
    }
}

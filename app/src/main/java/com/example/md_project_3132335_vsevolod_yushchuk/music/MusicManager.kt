package com.example.md_project_3132335_vsevolod_yushchuk.music

import android.content.Context
import android.media.MediaPlayer
import com.example.md_project_3132335_vsevolod_yushchuk.R

object MusicManager {

    private var player: MediaPlayer? = null

    var enabled = true

    var soundEffectsEnabled = true

    fun start(context: Context) {

        if (!enabled) return

        if (player == null) {
            player = MediaPlayer.create(context, R.raw.main_menu_music)
            player?.isLooping = true
        }

        player?.start()
    }

    fun stop() {
        player?.pause()
    }

    fun release() {
        player?.release()
        player = null
    }
}
package com.example.md_project_3132335_vsevolod_yushchuk.music

import android.content.Context
import android.media.MediaPlayer

object MusicManager {

    private var player: MediaPlayer? = null

    var enabled = true

    var soundEffectsEnabled = true


    fun start(
        context: Context,
        musicName: String
    ) {

        if (!enabled)
            return

        stop()

        val resourceId = context.resources.getIdentifier(
            musicName,
            "raw",
            context.packageName
        )

        if (resourceId == 0)
            return

        player = MediaPlayer.create(
            context,
            resourceId
        )

        player?.isLooping = true
        player?.start()
    }


    fun stop() {

        player?.stop()
        player?.release()
        player = null

    }


    fun release() {

        player?.release()
        player = null

    }
}
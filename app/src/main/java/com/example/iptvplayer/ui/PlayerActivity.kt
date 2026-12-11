package com.example.iptvplayer.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.iptvplayer.databinding.ActivityPlayerBinding

class PlayerActivity : AppCompatActivity() {

    private lateinit var b: ActivityPlayerBinding
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = intent.getStringExtra("name") ?: ""
    }

    override fun onStart() {
        super.onStart()
        val url = intent.getStringExtra("url")
        if (url == null) {
            finish()
            return
        }
        val p = ExoPlayer.Builder(this).build()
        p.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Toast.makeText(
                    this@PlayerActivity,
                    "Erro ao reproduzir: ${error.errorCodeName}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
        p.setMediaItem(MediaItem.fromUri(url))
        p.prepare()
        p.playWhenReady = true
        b.playerView.player = p
        player = p
    }

    override fun onStop() {
        super.onStop()
        b.playerView.player = null
        player?.release()
        player = null
    }
}

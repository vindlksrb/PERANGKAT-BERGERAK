package com.calvinsahattuadoloksaribu.aplikasiminiplayer

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var equalizer: Equalizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        val btnPlay = findViewById<Button>(R.id.btnPlay)
        val btnPause = findViewById<Button>(R.id.btnPause)
        val btnEqualizer = findViewById<Button>(R.id.btnEqualizer)

        btnPlay.setOnClickListener {
            if (mediaPlayer == null) {
                setupMediaPlayer()
            } else {
                requestAndStart()
            }
        }

        btnPause.setOnClickListener {
            mediaPlayer?.pause()
        }

        btnEqualizer.setOnClickListener {
            mediaPlayer?.let { mp ->
                if (equalizer == null) {
                    equalizer = Equalizer(0, mp.audioSessionId)
                    equalizer?.enabled = true
                }
                // Boost bass (band 0) by +1000 milli-bel
                equalizer?.setBandLevel(0, 1000)
                Toast.makeText(this, "Bass Boosted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMediaPlayer() {
        val url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            try {
                setDataSource(url)
                setOnPreparedListener {
                    requestAndStart()
                }
                setOnErrorListener { _, what, extra ->
                    Toast.makeText(this@MainActivity, "Error: $what", Toast.LENGTH_SHORT).show()
                    true
                }
                prepareAsync()
                Toast.makeText(this@MainActivity, "Loading...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun requestAndStart() {
        val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS -> mediaPlayer?.pause()
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> mediaPlayer?.pause()
                AudioManager.AUDIOFOCUS_GAIN -> mediaPlayer?.start()
            }
        }

        focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            .setOnAudioFocusChangeListener(focusChangeListener)
            .build()

        val result = audioManager?.requestAudioFocus(focusRequest!!)
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            mediaPlayer?.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        equalizer?.release()
        equalizer = null
    }
}

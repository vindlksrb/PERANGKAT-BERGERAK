package com.calvinsahattuadoloksaribu.pemutarmusiksederhana

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrent: TextView
    private lateinit var tvDurasi: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        seekBar = findViewById(R.id.seekBar)
        tvCurrent = findViewById(R.id.tvCurrent)
        tvDurasi = findViewById(R.id.tvDurasi)

        // Inisialisasi MediaPlayer
        initializeMediaPlayer()

        // Tombol Play
        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            if (mediaPlayer == null) {
                initializeMediaPlayer()
            }
            mediaPlayer?.let { mp ->
                if (!mp.isPlaying) {
                    try {
                        mp.start()
                        updateSeekBar()
                        Toast.makeText(this, "Playing...", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Gagal memutar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Tombol Pause
        findViewById<Button>(R.id.btnPause).setOnClickListener {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                    Toast.makeText(this, "Paused", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Tombol Stop
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            resetPlayer()
            Toast.makeText(this, "Stopped", Toast.LENGTH_SHORT).show()
        }

        // SeekBar interaction
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                    tvCurrent.text = formatWaktu(progress)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun initializeMediaPlayer() {
        try {
            mediaPlayer?.release()
            
            // Konfigurasi MediaPlayer dengan AudioAttributes agar suara keluar di stream Music
            mediaPlayer = MediaPlayer.create(this, R.raw.mejikuhibiniu)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                
                seekBar.max = duration
                tvDurasi.text = formatWaktu(duration)
                
                setOnCompletionListener { 
                    resetPlayer() 
                }

                setOnErrorListener { _, what, extra ->
                    Toast.makeText(this@MainActivity, "Error MediaPlayer: $what, $extra", Toast.LENGTH_SHORT).show()
                    resetPlayer()
                    true
                }
            }
            
            if (mediaPlayer == null) {
                Toast.makeText(this, "Gagal memuat file audio.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error inisialisasi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateSeekBar() {
        handler.postDelayed({
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    seekBar.progress = mp.currentPosition
                    tvCurrent.text = formatWaktu(mp.currentPosition)
                    updateSeekBar()
                }
            }
        }, 500)
    }

    private fun resetPlayer() {
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.apply {
            try {
                if (isPlaying) stop()
            } catch (e: Exception) {}
            release()
        }
        mediaPlayer = null
        
        seekBar.progress = 0
        tvCurrent.text = "0:00"
        
        // Re-init agar siap di-play lagi
        initializeMediaPlayer()
    }

    private fun formatWaktu(ms: Int): String {
        val detik = (ms / 1000) % 60
        val menit = ms / 60000
        return "%d:%02d".format(menit, detik)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

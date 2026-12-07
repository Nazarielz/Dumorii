package com.kelompoklima.dumorii.ui.games

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

class GameAudioManager(private val context: Context) {

    var isSoundEnabled: Boolean = true
        private set

    private var bgmPlayer: MediaPlayer? = null
    private val soundPool: SoundPool

    private val correctSoundId: Int
    private val wrongSoundId: Int
    private val winSoundId: Int
    private val loseSoundId: Int

    init {
        // 1. Siapkan SoundPool untuk efek suara instan (tanpa jeda)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        correctSoundId = loadSfx("sfx_correct")
        wrongSoundId = loadSfx("sfx_wrong")
        winSoundId = loadSfx("sfx_win")
        loseSoundId = loadSfx("sfx_lose")

        // 2. Siapkan MediaPlayer untuk background music berulang (looping)
        val bgmResId = getRawResId("bgm_game")
        if (bgmResId != 0) {
            bgmPlayer = MediaPlayer.create(context, bgmResId)?.apply {
                isLooping = true
                setVolume(0.45f, 0.45f) // Volume BGM lebih lembut agar SFX terdengar jelas
            }
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun getRawResId(name: String): Int {
        return context.resources.getIdentifier(name, "raw", context.packageName)
    }

    private fun loadSfx(name: String): Int {
        val resId = getRawResId(name)
        return if (resId != 0) soundPool.load(context, resId, 1) else 0
    }

    // Mengatur aktif/nonaktif suara (terhubung dengan pengaturan di Profil)
    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
        if (!enabled) {
            pauseBgm()
        }
    }

    // Memulai BGM saat masuk ke layar game
    fun startBgm() {
        if (!isSoundEnabled) return
        try {
            if (bgmPlayer?.isPlaying == false) {
                bgmPlayer?.start()
            }
        } catch (e: Exception) {
            android.util.Log.e("DUMORII_AUDIO", "Gagal memutar BGM: ${e.message}")
        }
    }

    // Menjeda BGM sementara (saat aplikasi di-minimize)
    fun pauseBgm() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    // Menghentikan & mengulang BGM dari awal saat keluar dari mode game
    fun stopBgm() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
            bgmPlayer?.seekTo(0)
        } catch (_: Exception) {
        }
    }

    fun playCorrect() {
        if (isSoundEnabled && correctSoundId != 0) {
            soundPool.play(correctSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playWrong() {
        if (isSoundEnabled && wrongSoundId != 0) {
            soundPool.play(wrongSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playWin() {
        if (isSoundEnabled && winSoundId != 0) {
            soundPool.play(winSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun playLose() {
        if (isSoundEnabled && loseSoundId != 0) {
            soundPool.play(loseSoundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun release() {
        try {
            bgmPlayer?.release()
            bgmPlayer = null
            soundPool.release()
        } catch (_: Exception) {
        }
    }
}
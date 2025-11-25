package com.achmadichzan.unalzheimer.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.achmadichzan.unalzheimer.R

class SoundManager(context: Context) {
    private var soundPool: SoundPool
    private var successSoundId: Int = 0
    private var failSoundId: Int = 0
    private var levelUpSoundId: Int = 0

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        successSoundId = soundPool.load(context, R.raw.snd_success, 1)
        failSoundId = soundPool.load(context, R.raw.snd_fail, 1)
        levelUpSoundId = soundPool.load(context, R.raw.snd_levelup, 1)
    }

    fun playSuccess() {
        soundPool.play(successSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun playFail() {
        soundPool.play(failSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun playLevelUp() {
        soundPool.play(levelUpSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}
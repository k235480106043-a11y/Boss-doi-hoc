package com.bossdoihoc.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

class TtsHelper(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isChineseSupported = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    isChineseSupported =
                        result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setSpeechRate(0.9f)
                    isReady = true
                }
            }
        } catch (_: Exception) {
            isReady = false
            isChineseSupported = false
        }
    }

    fun speak(hanzi: String) {
        if (!isReady) {
            Toast.makeText(
                context,
                "Bộ đọc âm đang khởi tạo, vui lòng thử lại sau.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (!isChineseSupported) {
            Toast.makeText(
                context,
                "Thiết bị chưa cài gói giọng tiếng Trung (zh-CN).",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            tts?.speak(hanzi, TextToSpeech.QUEUE_FLUSH, null, "boss_tts_${hanzi.hashCode()}")
        } catch (_: Exception) {
            Toast.makeText(context, "Không thể phát âm lúc này.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Safe cleanup
        }
    }
}

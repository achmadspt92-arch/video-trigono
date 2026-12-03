package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NarratorStatus(
  val isReady: Boolean = false,
  val isSpeaking: Boolean = false,
  val voiceLabel: String = "Menyiapkan suara narator...",
  val isIndonesianAvailable: Boolean = true,
)

class IndonesianNarrationManager(context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
  private val _status = MutableStateFlow(NarratorStatus())
  val status: StateFlow<NarratorStatus> = _status.asStateFlow()

  private var onSceneSpeechDone: (() -> Unit)? = null

  override fun onInit(initStatus: Int) {
    val engine = tts ?: return
    if (initStatus != TextToSpeech.SUCCESS) {
      _status.value =
        NarratorStatus(
          isReady = false,
          isSpeaking = false,
          voiceLabel = "Audio TTS perangkat tidak tersedia (Subtitle tetap aktif)",
          isIndonesianAvailable = false,
        )
      return
    }

    val indonesianLocale = Locale("id", "ID")
    val langResult = engine.setLanguage(indonesianLocale)
    val idAvailable =
      langResult != TextToSpeech.LANG_MISSING_DATA && langResult != TextToSpeech.LANG_NOT_SUPPORTED

    // Pilih suara laki-laki yang tenang & jelas jika tersedia di perangkat
    val voices = runCatching { engine.voices }.getOrNull().orEmpty()
    val preferredMaleVoice = selectCalmMaleIndonesianVoice(voices, indonesianLocale)
    if (preferredMaleVoice != null) {
      engine.voice = preferredMaleVoice
    }

    // Tempo tenang & jelas, nada sedikit lebih rendah untuk karakter suara laki-laki yang teduh
    engine.setSpeechRate(0.92f)
    engine.setPitch(0.88f)

    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _status.value = _status.value.copy(isSpeaking = true)
        }

        override fun onDone(utteranceId: String?) {
          _status.value = _status.value.copy(isSpeaking = false)
          onSceneSpeechDone?.invoke()
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          _status.value = _status.value.copy(isSpeaking = false)
        }
      }
    )

    val label =
      if (idAvailable) {
        if (preferredMaleVoice != null) {
          "Narator Laki-laki Tenang • ID (${preferredMaleVoice.name.take(18)})"
        } else {
          "Narator Laki-laki Tenang • Bahasa Indonesia"
        }
      } else {
        "Bahasa Indonesia TTS belum terpasang • Subtitle ID Aktif"
      }

    _status.value =
      NarratorStatus(
        isReady = true,
        isSpeaking = false,
        voiceLabel = label,
        isIndonesianAvailable = idAvailable,
      )
  }

  private fun selectCalmMaleIndonesianVoice(voices: Set<Voice>, targetLocale: Locale): Voice? {
    val idVoices =
      voices.filter { v ->
        v.locale.language.equals(targetLocale.language, ignoreCase = true)
      }
    if (idVoices.isEmpty()) return null

    // Google TTS Indonesian voices often include "-idd-" / "-idc-" or "male" hints
    return idVoices.firstOrNull { v ->
      val name = v.name.lowercase(Locale.ROOT)
      name.contains("male") || name.contains("-idd-") || name.contains("-idc-")
    } ?: idVoices.firstOrNull()
  }

  fun speak(text: String, utteranceId: String, onDone: (() -> Unit)? = null) {
    val engine = tts ?: return
    if (!_status.value.isReady) return
    onSceneSpeechDone = onDone
    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
  }

  fun stop() {
    onSceneSpeechDone = null
    tts?.stop()
    _status.value = _status.value.copy(isSpeaking = false)
  }

  fun release() {
    onSceneSpeechDone = null
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}

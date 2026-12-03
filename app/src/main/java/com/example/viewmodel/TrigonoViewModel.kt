package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.IndonesianNarrationManager
import com.example.audio.NarratorStatus
import com.example.model.PracticeQuestion
import com.example.model.QuestionType
import com.example.model.TrigonoContentRepository
import com.example.model.VideoScene
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StudioTab {
  VIDEO_AJAR,
  NASKAH_PROMPT,
  BANK_SOAL,
}

enum class QuizMode {
  INTERAKTIF,
  KUNCI_PEMBAHASAN,
}

data class TrigonoUiState(
  val selectedTab: StudioTab = StudioTab.VIDEO_AJAR,
  val currentTimeSec: Int = 0,
  val isPlaying: Boolean = false,
  val isVoiceEnabled: Boolean = true,
  val isSubtitlesEnabled: Boolean = true,
  val isFullscreen: Boolean = false,
  val isAngleSwappedInDemo: Boolean = false,
  val explorerAngleDeg: Int = 37,
  val explorerAdjacentUnits: Int = 4,
  val expandedScriptSceneId: Int = 1,
  val quizMode: QuizMode = QuizMode.INTERAKTIF,
  val selectedMcqAnswers: Map<Int, Int> = emptyMap(),
  val essayNotes: Map<Int, String> = emptyMap(),
  val revealedQuestionIds: Set<Int> = emptySet(),
  val quizSubmitted: Boolean = false,
  val narratorStatus: NarratorStatus = NarratorStatus(),
) {
  val currentScene: VideoScene
    get() =
      TrigonoContentRepository.scenes.firstOrNull { scene ->
        currentTimeSec >= scene.startSec && currentTimeSec < scene.endSec
      } ?: TrigonoContentRepository.scenes.last()

  val currentSubtitle: String
    get() {
      val scene = currentScene
      val cue =
        scene.subtitles.firstOrNull { cue ->
          currentTimeSec >= cue.startSec && currentTimeSec < cue.endSec
        } ?: scene.subtitles.lastOrNull()
      return cue?.text ?: ""
    }

  val mcqTotalCount: Int
    get() = TrigonoContentRepository.practiceQuestions.count { it.type == QuestionType.PILIHAN_GANDA }

  val mcqCorrectCount: Int
    get() =
      TrigonoContentRepository.practiceQuestions.count { q ->
        q.type == QuestionType.PILIHAN_GANDA &&
          selectedMcqAnswers[q.id] != null &&
          selectedMcqAnswers[q.id] == q.correctOptionIndex
      }
}

class TrigonoViewModel(application: Application) : AndroidViewModel(application) {

  private val narrationManager = IndonesianNarrationManager(application)
  private val _uiState = MutableStateFlow(TrigonoUiState())
  val uiState: StateFlow<TrigonoUiState> = _uiState.asStateFlow()

  private var playbackJob: Job? = null
  private var lastSpokenSceneId: Int? = null

  val scenes: List<VideoScene> = TrigonoContentRepository.scenes
  val questions: List<PracticeQuestion> = TrigonoContentRepository.practiceQuestions

  init {
    viewModelScope.launch {
      narrationManager.status.collect { status ->
        _uiState.update { it.copy(narratorStatus = status) }
      }
    }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun togglePlayPause() {
    val currentlyPlaying = _uiState.value.isPlaying
    if (currentlyPlaying) {
      pauseVideo()
    } else {
      startVideo()
    }
  }

  fun startVideo() {
    if (_uiState.value.currentTimeSec >= TrigonoContentRepository.TOTAL_DURATION_SEC) {
      _uiState.update { it.copy(currentTimeSec = 0) }
      lastSpokenSceneId = null
    }
    _uiState.update { it.copy(isPlaying = true) }
    speakCurrentSceneIfNeeded(force = true)

    playbackJob?.cancel()
    playbackJob =
      viewModelScope.launch {
        while (_uiState.value.isPlaying) {
          delay(1000L)
          val nextSec = _uiState.value.currentTimeSec + 1
          if (nextSec >= TrigonoContentRepository.TOTAL_DURATION_SEC) {
            _uiState.update {
              it.copy(currentTimeSec = TrigonoContentRepository.TOTAL_DURATION_SEC, isPlaying = false)
            }
            narrationManager.stop()
            break
          } else {
            val prevSceneId = _uiState.value.currentScene.id
            _uiState.update { it.copy(currentTimeSec = nextSec) }
            val newSceneId = _uiState.value.currentScene.id
            if (newSceneId != prevSceneId) {
              speakCurrentSceneIfNeeded(force = true)
            }
          }
        }
      }
  }

  fun pauseVideo() {
    playbackJob?.cancel()
    narrationManager.stop()
    _uiState.update { it.copy(isPlaying = false) }
  }

  fun seekToSeconds(sec: Int) {
    val clamped = sec.coerceIn(0, TrigonoContentRepository.TOTAL_DURATION_SEC - 1)
    val prevSceneId = _uiState.value.currentScene.id
    _uiState.update { it.copy(currentTimeSec = clamped) }
    val newSceneId = _uiState.value.currentScene.id
    if (_uiState.value.isPlaying && newSceneId != prevSceneId) {
      speakCurrentSceneIfNeeded(force = true)
    } else if (!_uiState.value.isPlaying) {
      lastSpokenSceneId = null
    }
  }

  fun jumpToScene(scene: VideoScene) {
    _uiState.update {
      it.copy(
        currentTimeSec = scene.startSec,
        isAngleSwappedInDemo = false,
      )
    }
    if (_uiState.value.isPlaying) {
      speakCurrentSceneIfNeeded(force = true)
    }
  }

  fun previewSceneNarration(scene: VideoScene) {
    pauseVideo()
    narrationManager.speak(scene.narrationId, "preview_scene_${scene.id}")
  }

  fun stopNarrationOnly() {
    narrationManager.stop()
  }

  fun toggleVoiceOver() {
    val newEnabled = !_uiState.value.isVoiceEnabled
    _uiState.update { it.copy(isVoiceEnabled = newEnabled) }
    if (!newEnabled) {
      narrationManager.stop()
    } else if (_uiState.value.isPlaying) {
      speakCurrentSceneIfNeeded(force = true)
    }
  }

  fun toggleSubtitles() {
    _uiState.update { it.copy(isSubtitlesEnabled = !it.isSubtitlesEnabled) }
  }

  fun toggleFullscreen() {
    _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
  }

  fun exitFullscreen() {
    _uiState.update { it.copy(isFullscreen = false) }
  }

  fun toggleAngleSwapDemo() {
    _uiState.update { it.copy(isAngleSwappedInDemo = !it.isAngleSwappedInDemo) }
  }

  fun updateExplorerAngle(angleDeg: Int) {
    _uiState.update { it.copy(explorerAngleDeg = angleDeg.coerceIn(15, 75)) }
  }

  fun selectScriptScene(sceneId: Int) {
    _uiState.update {
      it.copy(expandedScriptSceneId = if (it.expandedScriptSceneId == sceneId) -1 else sceneId)
    }
  }

  fun setQuizMode(mode: QuizMode) {
    _uiState.update { it.copy(quizMode = mode) }
  }

  fun selectMcqOption(questionId: Int, optionIndex: Int) {
    _uiState.update { state ->
      state.copy(selectedMcqAnswers = state.selectedMcqAnswers + (questionId to optionIndex))
    }
  }

  fun updateEssayNote(questionId: Int, note: String) {
    _uiState.update { state ->
      state.copy(essayNotes = state.essayNotes + (questionId to note))
    }
  }

  fun toggleQuestionSolution(questionId: Int) {
    _uiState.update { state ->
      val updated =
        if (questionId in state.revealedQuestionIds) {
          state.revealedQuestionIds - questionId
        } else {
          state.revealedQuestionIds + questionId
        }
      state.copy(revealedQuestionIds = updated)
    }
  }

  fun submitQuiz() {
    val allIds = questions.map { it.id }.toSet()
    _uiState.update { it.copy(quizSubmitted = true, revealedQuestionIds = allIds) }
  }

  fun resetQuiz() {
    _uiState.update {
      it.copy(
        selectedMcqAnswers = emptyMap(),
        essayNotes = emptyMap(),
        revealedQuestionIds = emptySet(),
        quizSubmitted = false,
      )
    }
  }

  private fun speakCurrentSceneIfNeeded(force: Boolean) {
    if (!_uiState.value.isVoiceEnabled) return
    val scene = _uiState.value.currentScene
    if (force || lastSpokenSceneId != scene.id) {
      lastSpokenSceneId = scene.id
      narrationManager.speak(scene.narrationId, "scene_${scene.id}")
    }
  }

  override fun onCleared() {
    super.onCleared()
    playbackJob?.cancel()
    narrationManager.release()
  }
}

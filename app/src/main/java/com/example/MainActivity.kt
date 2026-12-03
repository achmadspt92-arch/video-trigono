package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.FullscreenVideoOverlay
import com.example.ui.screens.PracticeBankScreen
import com.example.ui.screens.ScriptStoryboardScreen
import com.example.ui.screens.VideoLessonScreen
import com.example.ui.theme.TrigonoStudioTheme
import com.example.viewmodel.StudioTab
import com.example.viewmodel.TrigonoViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TrigonoStudioTheme {
        TrigonoStudioApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrigonoStudioApp(viewModel: TrigonoViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val view = LocalView.current

  DisposableEffect(uiState.isFullscreen, view) {
    val window = (view.context as? Activity)?.window
    if (window != null) {
      val controller = WindowCompat.getInsetsController(window, view)
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      if (uiState.isFullscreen) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {
      val w = (view.context as? Activity)?.window
      if (w != null) {
        WindowCompat.getInsetsController(w, view).show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  if (uiState.isFullscreen) {
    BackHandler { viewModel.exitFullscreen() }
    FullscreenVideoOverlay(
      uiState = uiState,
      scenes = viewModel.scenes,
      onTogglePlayPause = viewModel::togglePlayPause,
      onSeekToSeconds = viewModel::seekToSeconds,
      onSelectScene = viewModel::jumpToScene,
      onToggleVoiceOver = viewModel::toggleVoiceOver,
      onToggleSubtitles = viewModel::toggleSubtitles,
      onToggleFullscreen = viewModel::toggleFullscreen,
      onToggleAngleSwap = viewModel::toggleAngleSwapDemo,
    )
    return
  }

  if (uiState.selectedTab != StudioTab.VIDEO_AJAR) {
    BackHandler { viewModel.selectTab(StudioTab.VIDEO_AJAR) }
  }

  val showToast: (String) -> Unit = { msg ->
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
            )
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
        )
      },
      bottomBar = {
        if (!isWideScreen) {
          NavigationBar {
            StudioTab.entries.forEach { tab ->
              val selected = uiState.selectedTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel(tab),
                  )
                },
                label = { Text(tabLabel(tab)) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (isWideScreen) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            StudioTab.entries.forEach { tab ->
              val selected = uiState.selectedTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel(tab),
                  )
                },
                label = { Text(tabLabel(tab)) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (uiState.selectedTab) {
            StudioTab.VIDEO_AJAR ->
              VideoLessonScreen(
                uiState = uiState,
                scenes = viewModel.scenes,
                onTogglePlayPause = viewModel::togglePlayPause,
                onSeekToSeconds = viewModel::seekToSeconds,
                onSelectScene = viewModel::jumpToScene,
                onToggleVoiceOver = viewModel::toggleVoiceOver,
                onToggleSubtitles = viewModel::toggleSubtitles,
                onToggleFullscreen = viewModel::toggleFullscreen,
                onToggleAngleSwap = viewModel::toggleAngleSwapDemo,
                onExplorerAngleChange = viewModel::updateExplorerAngle,
              )
            StudioTab.NASKAH_PROMPT ->
              ScriptStoryboardScreen(
                scenes = viewModel.scenes,
                expandedSceneId = uiState.expandedScriptSceneId,
                onToggleSceneExpand = viewModel::selectScriptScene,
                onPlaySceneNarration = viewModel::previewSceneNarration,
                onCopySuccess = showToast,
              )
            StudioTab.BANK_SOAL ->
              PracticeBankScreen(
                uiState = uiState,
                questions = viewModel.questions,
                onSetQuizMode = viewModel::setQuizMode,
                onSelectMcqOption = viewModel::selectMcqOption,
                onUpdateEssayNote = viewModel::updateEssayNote,
                onToggleSolution = viewModel::toggleQuestionSolution,
                onSubmitQuiz = viewModel::submitQuiz,
                onResetQuiz = viewModel::resetQuiz,
                onCopySuccess = showToast,
              )
          }
        }
      }
    }
  }
}

@Composable
private fun tabLabel(tab: StudioTab): String =
  when (tab) {
    StudioTab.VIDEO_AJAR -> stringResource(id = R.string.tab_video)
    StudioTab.NASKAH_PROMPT -> stringResource(id = R.string.tab_script)
    StudioTab.BANK_SOAL -> stringResource(id = R.string.tab_quiz)
  }

private fun tabIcon(tab: StudioTab, selected: Boolean) =
  when (tab) {
    StudioTab.VIDEO_AJAR -> if (selected) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle
    StudioTab.NASKAH_PROMPT -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    StudioTab.BANK_SOAL -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
  }

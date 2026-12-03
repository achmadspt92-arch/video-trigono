package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TrigonoContentRepository
import com.example.model.VideoScene
import com.example.ui.components.InteractiveTriangleCard
import com.example.ui.components.VideoStageCanvas
import com.example.ui.theme.ChalkInk
import com.example.ui.theme.ChalkboardDeep
import com.example.ui.theme.ChalkboardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioBlueLight
import com.example.viewmodel.TrigonoUiState

@Composable
fun VideoLessonScreen(
  uiState: TrigonoUiState,
  scenes: List<VideoScene>,
  onTogglePlayPause: () -> Unit,
  onSeekToSeconds: (Int) -> Unit,
  onSelectScene: (VideoScene) -> Unit,
  onToggleVoiceOver: () -> Unit,
  onToggleSubtitles: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onToggleAngleSwap: () -> Unit,
  onExplorerAngleChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentScene = uiState.currentScene

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isExpandedWidth = maxWidth >= 840.dp

    if (isExpandedWidth) {
      // Laptop / Desktop / Wide Tablet Two-Pane Studio Layout (full screen)
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Left Pane: Full-height Video Stage + Transport Bar + Presenter Strip
        Column(
          modifier = Modifier.weight(0.60f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          TeacherPresenterCard(uiState = uiState, compact = true)

          VideoStageCanvas(
            scene = currentScene,
            currentTimeSec = uiState.currentTimeSec,
            currentSubtitle = uiState.currentSubtitle,
            isPlaying = uiState.isPlaying,
            isVoiceActive = uiState.isVoiceEnabled,
            isSubtitlesEnabled = uiState.isSubtitlesEnabled,
            isFullscreen = false,
            isAngleSwappedInDemo = uiState.isAngleSwappedInDemo,
            onToggleAngleSwap = onToggleAngleSwap,
            onToggleFullscreen = onToggleFullscreen,
            constrainAspectRatio = false,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )

          PlayerTransportCard(
            uiState = uiState,
            currentScene = currentScene,
            scenes = scenes,
            onTogglePlayPause = onTogglePlayPause,
            onSeekToSeconds = onSeekToSeconds,
            onSelectScene = onSelectScene,
            onToggleVoiceOver = onToggleVoiceOver,
            onToggleSubtitles = onToggleSubtitles,
          )
        }

        // Right Pane: Chapters + Narration + Interactive Triangle Explorer
        LazyColumn(
          modifier = Modifier.weight(0.40f).fillMaxHeight(),
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            SceneChaptersSection(
              scenes = scenes,
              currentSceneId = currentScene.id,
              onSelectScene = onSelectScene,
            )
          }
          item { ActiveNarrationCard(currentScene = currentScene) }
          item {
            InteractiveTriangleCard(
              angleDeg = uiState.explorerAngleDeg,
              onAngleChange = onExplorerAngleChange,
            )
          }
        }
      }
    } else {
      // Phone / Portrait Tablet Vertical Scroll Layout
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item { TeacherPresenterCard(uiState = uiState, compact = false) }
        item {
          VideoStageCanvas(
            scene = currentScene,
            currentTimeSec = uiState.currentTimeSec,
            currentSubtitle = uiState.currentSubtitle,
            isPlaying = uiState.isPlaying,
            isVoiceActive = uiState.isVoiceEnabled,
            isSubtitlesEnabled = uiState.isSubtitlesEnabled,
            isFullscreen = false,
            isAngleSwappedInDemo = uiState.isAngleSwappedInDemo,
            onToggleAngleSwap = onToggleAngleSwap,
            onToggleFullscreen = onToggleFullscreen,
          )
        }
        item {
          PlayerTransportCard(
            uiState = uiState,
            currentScene = currentScene,
            scenes = scenes,
            onTogglePlayPause = onTogglePlayPause,
            onSeekToSeconds = onSeekToSeconds,
            onSelectScene = onSelectScene,
            onToggleVoiceOver = onToggleVoiceOver,
            onToggleSubtitles = onToggleSubtitles,
          )
        }
        item {
          SceneChaptersSection(
            scenes = scenes,
            currentSceneId = currentScene.id,
            onSelectScene = onSelectScene,
          )
        }
        item { ActiveNarrationCard(currentScene = currentScene) }
        item {
          InteractiveTriangleCard(
            angleDeg = uiState.explorerAngleDeg,
            onAngleChange = onExplorerAngleChange,
          )
        }
      }
    }
  }
}

@Composable
fun FullscreenVideoOverlay(
  uiState: TrigonoUiState,
  scenes: List<VideoScene>,
  onTogglePlayPause: () -> Unit,
  onSeekToSeconds: (Int) -> Unit,
  onSelectScene: (VideoScene) -> Unit,
  onToggleVoiceOver: () -> Unit,
  onToggleSubtitles: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onToggleAngleSwap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentScene = uiState.currentScene

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(ChalkboardDeep)
        .statusBarsPadding()
        .navigationBarsPadding()
  ) {
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      VideoStageCanvas(
        scene = currentScene,
        currentTimeSec = uiState.currentTimeSec,
        currentSubtitle = uiState.currentSubtitle,
        isPlaying = uiState.isPlaying,
        isVoiceActive = uiState.isVoiceEnabled,
        isSubtitlesEnabled = uiState.isSubtitlesEnabled,
        isFullscreen = true,
        isAngleSwappedInDemo = uiState.isAngleSwappedInDemo,
        onToggleAngleSwap = onToggleAngleSwap,
        onToggleFullscreen = onToggleFullscreen,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Compact dark studio transport bar at bottom of fullscreen
    Surface(color = ChalkboardSurface, modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = TrigonoContentRepository.formatSeconds(uiState.currentTimeSec),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFontFamily,
            color = StudioBlueLight,
          )
          Slider(
            value = uiState.currentTimeSec.toFloat(),
            onValueChange = { onSeekToSeconds(it.toInt()) },
            valueRange = 0f..TrigonoContentRepository.TOTAL_DURATION_SEC.toFloat(),
            colors =
              SliderDefaults.colors(
                thumbColor = StudioBlueLight,
                activeTrackColor = StudioBlueLight,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
              ),
            modifier = Modifier.weight(1f),
          )
          Text(
            text = TrigonoContentRepository.formatSeconds(TrigonoContentRepository.TOTAL_DURATION_SEC),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFontFamily,
            color = ChalkInk.copy(alpha = 0.7f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onToggleVoiceOver,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = if (uiState.isVoiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
              contentDescription = if (uiState.isVoiceEnabled) "Matikan Suara" else "Aktifkan Suara",
              tint = if (uiState.isVoiceEnabled) StudioBlueLight else ChalkInk.copy(alpha = 0.6f),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            IconButton(
              onClick = {
                val prevIdx = (currentScene.id - 2).coerceAtLeast(0)
                onSelectScene(scenes[prevIdx])
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Adegan Sebelumnya",
                tint = ChalkInk,
              )
            }

            FilledIconButton(
              onClick = onTogglePlayPause,
              colors =
                IconButtonDefaults.filledIconButtonColors(
                  containerColor = StudioBlueLight,
                  contentColor = ChalkboardDeep,
                ),
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (uiState.isPlaying) "Jeda" else "Putar",
              )
            }

            IconButton(
              onClick = {
                val nextIdx = currentScene.id.coerceAtMost(scenes.lastIndex)
                onSelectScene(scenes[nextIdx])
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Adegan Berikutnya",
                tint = ChalkInk,
              )
            }
          }

          IconButton(
            onClick = onToggleSubtitles,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector =
                if (uiState.isSubtitlesEnabled) Icons.Rounded.ClosedCaption
                else Icons.Rounded.ClosedCaptionDisabled,
              contentDescription = if (uiState.isSubtitlesEnabled) "Sembunyikan Subtitle" else "Tampilkan Subtitle",
              tint = if (uiState.isSubtitlesEnabled) StudioBlueLight else ChalkInk.copy(alpha = 0.6f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TeacherPresenterCard(uiState: TrigonoUiState, compact: Boolean) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(if (compact) 10.dp else 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(id = R.drawable.teacher_avatar),
        contentDescription = stringResource(id = R.string.teacher_avatar_desc),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(if (compact) 46.dp else 56.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = "Kelas X • Kurikulum Merdeka",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Text(
            text = "3m 45d",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "Perbandingan Trigonometri Segitiga Siku-Siku",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.RecordVoiceOver,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = uiState.narratorStatus.voiceLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun PlayerTransportCard(
  uiState: TrigonoUiState,
  currentScene: VideoScene,
  scenes: List<VideoScene>,
  onTogglePlayPause: () -> Unit,
  onSeekToSeconds: (Int) -> Unit,
  onSelectScene: (VideoScene) -> Unit,
  onToggleVoiceOver: () -> Unit,
  onToggleSubtitles: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = TrigonoContentRepository.formatSeconds(uiState.currentTimeSec),
          style = MaterialTheme.typography.labelMedium,
          fontFamily = JetBrainsMonoFontFamily,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Adegan ${currentScene.id}/5: ${currentScene.title}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 8.dp).weight(1f, fill = false),
        )
        Text(
          text = TrigonoContentRepository.formatSeconds(TrigonoContentRepository.TOTAL_DURATION_SEC),
          style = MaterialTheme.typography.labelMedium,
          fontFamily = JetBrainsMonoFontFamily,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Slider(
        value = uiState.currentTimeSec.toFloat(),
        onValueChange = { onSeekToSeconds(it.toInt()) },
        valueRange = 0f..TrigonoContentRepository.TOTAL_DURATION_SEC.toFloat(),
        modifier = Modifier.fillMaxWidth().testTag("video_timeline_slider"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onToggleVoiceOver,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_voice_button"),
        ) {
          Icon(
            imageVector = if (uiState.isVoiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
            contentDescription = if (uiState.isVoiceEnabled) "Matikan Suara Narator" else "Aktifkan Suara Narator",
            tint =
              if (uiState.isVoiceEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          IconButton(
            onClick = {
              val prevIdx = (currentScene.id - 2).coerceAtLeast(0)
              onSelectScene(scenes[prevIdx])
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("prev_scene_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipPrevious,
              contentDescription = "Adegan Sebelumnya",
            )
          }

          FilledIconButton(
            onClick = onTogglePlayPause,
            colors =
              IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.size(52.dp).testTag("play_pause_button"),
          ) {
            Icon(
              imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = if (uiState.isPlaying) "Jeda Video" else "Putar Video",
              modifier = Modifier.size(28.dp),
            )
          }

          IconButton(
            onClick = {
              val nextIdx = currentScene.id.coerceAtMost(scenes.lastIndex)
              onSelectScene(scenes[nextIdx])
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("next_scene_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = "Adegan Berikutnya",
            )
          }
        }

        IconButton(
          onClick = onToggleSubtitles,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_subtitle_button"),
        ) {
          Icon(
            imageVector =
              if (uiState.isSubtitlesEnabled) Icons.Rounded.ClosedCaption
              else Icons.Rounded.ClosedCaptionDisabled,
            contentDescription = if (uiState.isSubtitlesEnabled) "Sembunyikan Subtitle" else "Tampilkan Subtitle",
            tint =
              if (uiState.isSubtitlesEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun SceneChaptersSection(
  scenes: List<VideoScene>,
  currentSceneId: Int,
  onSelectScene: (VideoScene) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Alur 5 Adegan Pembelajaran",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onBackground,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(scenes, key = { it.id }) { scene ->
        val selected = scene.id == currentSceneId
        Surface(
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(14.dp),
          border =
            androidx.compose.foundation.BorderStroke(
              width = if (selected) 1.5.dp else 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            ),
          modifier =
            Modifier.clip(RoundedCornerShape(14.dp))
              .clickable { onSelectScene(scene) }
              .minimumInteractiveComponentSize()
              .testTag("scene_chapter_${scene.id}"),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
              text = scene.timeRangeLabel,
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${scene.id}. ${scene.shortLabel}",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color =
                if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveNarrationCard(currentScene: VideoScene) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Text(
        text = "Narasi Guru — Adegan ${currentScene.id} (${currentScene.timeRangeLabel})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = currentScene.narrationId,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.TrigonoContentRepository
import com.example.model.VideoScene
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ScriptStoryboardScreen(
  scenes: List<VideoScene>,
  expandedSceneId: Int,
  onToggleSceneExpand: (Int) -> Unit,
  onPlaySceneNarration: (VideoScene) -> Unit,
  onCopySuccess: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isExpandedWidth = maxWidth >= 840.dp

    if (isExpandedWidth) {
      // Master-Detail Two-Pane Layout for Laptop / Wide Tablet
      val activeScene = scenes.firstOrNull { it.id == expandedSceneId } ?: scenes.first()

      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(0.38f).fillMaxHeight(),
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            ScriptHeaderCard(
              onCopyAll = {
                clipboardManager.setText(
                  AnnotatedString(TrigonoContentRepository.formatAllScriptAndPromptsMarkdown())
                )
                onCopySuccess("Seluruh naskah & prompt berhasil disalin")
              }
            )
          }
          items(scenes, key = { it.id }) { scene ->
            val selected = scene.id == activeScene.id
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              shape = MaterialTheme.shapes.large,
              border =
                BorderStroke(
                  width = if (selected) 1.5.dp else 1.dp,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.large)
                  .clickable { onToggleSceneExpand(scene.id) }
                  .minimumInteractiveComponentSize()
                  .testTag("storyboard_master_${scene.id}"),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "Adegan ${scene.id} • ${scene.timeRangeLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  fontFamily = JetBrainsMonoFontFamily,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = scene.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        LazyColumn(
          modifier = Modifier.weight(0.62f).fillMaxHeight(),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          item {
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Text(
                    text = "Adegan ${activeScene.id} • ${activeScene.timeRangeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = activeScene.title,
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))
                SceneDetailBody(
                  scene = activeScene,
                  onPlayVo = { onPlaySceneNarration(activeScene) },
                  onCopyPrompt = {
                    clipboardManager.setText(AnnotatedString(activeScene.videoGeneratorPromptEn))
                    onCopySuccess("Prompt Adegan ${activeScene.id} disalin")
                  },
                  onCopyNarration = {
                    clipboardManager.setText(AnnotatedString(activeScene.narrationId))
                    onCopySuccess("Narasi Adegan ${activeScene.id} disalin")
                  },
                )
              }
            }
          }
        }
      }
    } else {
      // Compact Phone Accordion List
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          ScriptHeaderCard(
            onCopyAll = {
              clipboardManager.setText(
                AnnotatedString(TrigonoContentRepository.formatAllScriptAndPromptsMarkdown())
              )
              onCopySuccess("Seluruh naskah & prompt berhasil disalin")
            }
          )
        }

        items(scenes, key = { it.id }) { scene ->
          val expanded = scene.id == expandedSceneId
          SceneStoryboardCard(
            scene = scene,
            expanded = expanded,
            onToggleExpand = { onToggleSceneExpand(scene.id) },
            onPlayVo = { onPlaySceneNarration(scene) },
            onCopyPrompt = {
              clipboardManager.setText(AnnotatedString(scene.videoGeneratorPromptEn))
              onCopySuccess("Prompt Adegan ${scene.id} disalin")
            },
            onCopyNarration = {
              clipboardManager.setText(AnnotatedString(scene.narrationId))
              onCopySuccess("Narasi Adegan ${scene.id} disalin")
            },
          )
        }
      }
    }
  }
}

@Composable
private fun ScriptHeaderCard(onCopyAll: () -> Unit) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Text(
        text = "Bagian 1: Naskah & Storyboard Video",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text =
          "Durasi ±3 menit 45 detik • 5 adegan terstruktur lengkap dengan Voice Over (laki-laki tenang), deskripsi animasi, subtitle ID, dan prompt video generator bahasa Inggris.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
      )
      Spacer(modifier = Modifier.height(12.dp))
      FilledTonalButton(
        onClick = onCopyAll,
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_all_script_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Salin Semua Naskah & Prompt")
      }
    }
  }
}

@Composable
private fun SceneStoryboardCard(
  scene: VideoScene,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onPlayVo: () -> Unit,
  onCopyPrompt: () -> Unit,
  onCopyNarration: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth().testTag("storyboard_card_${scene.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onToggleExpand() }
            .padding(16.dp)
            .minimumInteractiveComponentSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = "Adegan ${scene.id} • ${scene.timeRangeLabel}",
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = scene.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Tutup detail adegan" else "Buka detail adegan",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
          SceneDetailBody(
            scene = scene,
            onPlayVo = onPlayVo,
            onCopyPrompt = onCopyPrompt,
            onCopyNarration = onCopyNarration,
          )
        }
      }
    }
  }
}

@Composable
private fun SceneDetailBody(
  scene: VideoScene,
  onPlayVo: () -> Unit,
  onCopyPrompt: () -> Unit,
  onCopyNarration: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

    SectionHeaderRow(
      icon = Icons.Rounded.RecordVoiceOver,
      title = "Narasi Guru (VO Laki-laki Tenang)",
      actionContent = {
        Row {
          OutlinedButton(
            onClick = onPlayVo,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("listen_vo_scene_${scene.id}"),
          ) {
            Text("Dengar VO", style = MaterialTheme.typography.labelMedium)
          }
          IconButton(
            onClick = onCopyNarration,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "Salin Narasi",
              modifier = Modifier.size(18.dp),
            )
          }
        }
      },
    )
    Text(
      text = scene.narrationId,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )

    SectionHeaderRow(
      icon = Icons.Rounded.MovieCreation,
      title = "Deskripsi Visual & Animasi",
    )
    Text(
      text = scene.visualAnimationDesc,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    SectionHeaderRow(
      icon = Icons.Rounded.Subtitles,
      title = "Subtitle Bahasa Indonesia",
    )
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(12.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        scene.subtitles.forEach { cue ->
          Text(
            text =
              "[${TrigonoContentRepository.formatSeconds(cue.startSec)}–${TrigonoContentRepository.formatSeconds(cue.endSec)}] ${cue.text}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    SectionHeaderRow(
      icon = Icons.Rounded.AutoAwesome,
      title = "Prompt Generator Video (English)",
      actionContent = {
        FilledTonalButton(
          onClick = onCopyPrompt,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("copy_prompt_scene_${scene.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salin Prompt", style = MaterialTheme.typography.labelMedium)
        }
      },
    )
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
      Text(
        text = scene.videoGeneratorPromptEn,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = JetBrainsMonoFontFamily,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth().padding(12.dp),
      )
    }
  }
}

@Composable
private fun SectionHeaderRow(
  icon: ImageVector,
  title: String,
  actionContent: @Composable (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    if (actionContent != null) {
      actionContent()
    }
  }
}

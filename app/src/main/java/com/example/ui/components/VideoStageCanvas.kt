package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SceneVisualMode
import com.example.model.VideoScene
import com.example.ui.theme.ChalkInk
import com.example.ui.theme.ChalkMuted
import com.example.ui.theme.ChalkboardDeep
import com.example.ui.theme.ChalkboardElevated
import com.example.ui.theme.ChalkboardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StudioAmberLight
import com.example.ui.theme.StudioBlueLight
import com.example.ui.theme.StudioCoralLight
import com.example.ui.theme.StudioEmeraldLight

@Composable
fun VideoStageCanvas(
  scene: VideoScene,
  currentTimeSec: Int,
  currentSubtitle: String,
  isPlaying: Boolean,
  isVoiceActive: Boolean,
  isSubtitlesEnabled: Boolean,
  isFullscreen: Boolean,
  isAngleSwappedInDemo: Boolean,
  onToggleAngleSwap: () -> Unit,
  onToggleFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
  constrainAspectRatio: Boolean = !isFullscreen,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "stage_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val textMeasurer = rememberTextMeasurer()

  val stageShape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(22.dp)
  val stageSizingModifier =
    if (isFullscreen) {
      modifier.fillMaxSize().background(ChalkboardDeep)
    } else if (constrainAspectRatio) {
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 10f)
        .clip(stageShape)
        .background(ChalkboardDeep)
        .border(1.dp, ChalkboardElevated, stageShape)
    } else {
      modifier
        .fillMaxWidth()
        .clip(stageShape)
        .background(ChalkboardDeep)
        .border(1.dp, ChalkboardElevated, stageShape)
    }

  Box(modifier = stageSizingModifier.testTag("video_stage_box")) {
    // Background Grid & Geometric Visual Layer
    when (scene.visualMode) {
      SceneVisualMode.REAL_WORLD_HOOK -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawBlueprintGrid()
          drawRealWorldTreeHook(textMeasurer, pulseAlpha)
        }
      }
      SceneVisualMode.TRIANGLE_SIDES -> {
        val autoSwapByTimeline = currentTimeSec >= 56
        val showTopAngle = isAngleSwappedInDemo || autoSwapByTimeline
        val activeSideHighlight =
          when {
            currentTimeSec in 33..40 -> 3 // Mi
            currentTimeSec in 41..48 -> 1 // De
            currentTimeSec in 49..55 -> 2 // Sa
            else -> 0
          }
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawBlueprintGrid()
          drawLabeledRightTriangle(
            textMeasurer = textMeasurer,
            topAngleMode = showTopAngle,
            highlightSide = activeSideHighlight,
            pulseAlpha = pulseAlpha,
          )
        }
        TextButton(
          onClick = onToggleAngleSwap,
          modifier =
            Modifier.align(Alignment.TopStart)
              .padding(start = 12.dp, top = 44.dp)
              .testTag("swap_angle_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapVert,
            contentDescription = null,
            tint = StudioBlueLight,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (showTopAngle) "α di Puncak (Pindah)" else "α di Alas (Pindah)",
            style = MaterialTheme.typography.labelSmall,
            color = StudioBlueLight,
          )
        }
      }
      SceneVisualMode.FORMULAS_MNEMONIC -> {
        Row(
          modifier =
            Modifier.fillMaxSize()
              .padding(
                horizontal = if (isFullscreen) 32.dp else 14.dp,
                vertical = if (isFullscreen) 56.dp else 42.dp,
              ),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Canvas(modifier = Modifier.weight(0.44f).fillMaxHeight()) {
            drawBlueprintGrid()
            drawCompactReferenceTriangle(textMeasurer)
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(
            modifier = Modifier.weight(0.56f),
            verticalArrangement = Arrangement.spacedBy(if (isFullscreen) 12.dp else 6.dp),
          ) {
            val activeFormula =
              when {
                currentTimeSec in 73..82 -> 1
                currentTimeSec in 83..92 -> 2
                currentTimeSec in 93..102 -> 3
                else -> 0
              }
            StageFormulaRow(
              name = "sin(α)",
              num = "De",
              numColor = StudioCoralLight,
              den = "Mi",
              denColor = StudioAmberLight,
              mnemonic = "DeMi",
              highlighted = activeFormula == 1 || currentTimeSec >= 103,
            )
            StageFormulaRow(
              name = "cos(α)",
              num = "Sa",
              numColor = StudioEmeraldLight,
              den = "Mi",
              denColor = StudioAmberLight,
              mnemonic = "SaMi",
              highlighted = activeFormula == 2 || currentTimeSec >= 103,
            )
            StageFormulaRow(
              name = "tan(α)",
              num = "De",
              numColor = StudioCoralLight,
              den = "Sa",
              denColor = StudioEmeraldLight,
              mnemonic = "DeSa",
              highlighted = activeFormula == 3 || currentTimeSec >= 103,
            )
          }
        }
      }
      SceneVisualMode.WORKED_EXAMPLES -> {
        val showTreeExample = currentTimeSec >= 148
        Row(
          modifier =
            Modifier.fillMaxSize()
              .padding(
                horizontal = if (isFullscreen) 32.dp else 14.dp,
                vertical = if (isFullscreen) 56.dp else 42.dp,
              ),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Canvas(modifier = Modifier.weight(0.46f).fillMaxHeight()) {
            drawBlueprintGrid()
            if (!showTreeExample) {
              drawExample345Triangle(textMeasurer)
            } else {
              drawExampleTreeTriangle(textMeasurer)
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(
            modifier = Modifier.weight(0.54f),
            verticalArrangement = Arrangement.spacedBy(if (isFullscreen) 10.dp else 6.dp),
          ) {
            if (!showTreeExample) {
              Text(
                text = "CONTOH 1: SEGITIGA 3-4-5",
                color = StudioBlueLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily,
              )
              StageStepPill("sin(α) = De/Mi = 3/5", StudioCoralLight)
              StageStepPill("cos(α) = Sa/Mi = 4/5", StudioEmeraldLight)
              StageStepPill("tan(α) = De/Sa = 3/4", StudioAmberLight)
            } else {
              Text(
                text = "CONTOH 2: TINGGI POHON",
                color = StudioBlueLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily,
              )
              StageStepPill("tan(30°) = h / 12", StudioBlueLight)
              StageStepPill("h = 12 × (√3 / 3)", StudioEmeraldLight)
              StageStepPill("h = 4√3 ≈ 6,93 m", StudioAmberLight)
            }
          }
        }
      }
      SceneVisualMode.SUMMARY_CTA -> {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .padding(
                horizontal = if (isFullscreen) 40.dp else 16.dp,
                vertical = if (isFullscreen) 64.dp else 44.dp,
              ),
          verticalArrangement = Arrangement.spacedBy(if (isFullscreen) 12.dp else 8.dp),
        ) {
          StageSummaryCard("1", "Tentukan sudut acuan α lebih dulu", StudioBlueLight)
          StageSummaryCard("2", "Ingat: Sin DeMi • Cos SaMi • Tan DeSa", StudioAmberLight)
          StageSummaryCard("3", "Uji diri di tab Bank Soal (5 soal)", StudioEmeraldLight)
        }
      }
    }

    // Top-left Scene Badge
    Row(
      modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        color = ChalkboardSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ChalkboardElevated),
      ) {
        Text(
          text = "Adegan ${scene.id} • ${scene.timeRangeLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = StudioBlueLight,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Text(
        text = scene.shortLabel,
        style = MaterialTheme.typography.labelLarge,
        color = ChalkInk,
        fontSize = 12.sp,
      )
    }

    // Top-right Teacher Presenter Avatar + Fullscreen Toggle Button
    Row(
      modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(contentAlignment = Alignment.BottomCenter) {
        val ringColor =
          if (isPlaying && isVoiceActive) {
            StudioEmeraldLight.copy(alpha = pulseAlpha)
          } else {
            StudioBlueLight.copy(alpha = 0.7f)
          }
        Box(
          modifier =
            Modifier.size(if (isFullscreen) 56.dp else 46.dp)
              .clip(CircleShape)
              .border(2.5.dp, ringColor, CircleShape)
              .background(ChalkboardSurface)
        ) {
          Image(
            painter = painterResource(id = R.drawable.teacher_avatar),
            contentDescription = stringResource(id = R.string.teacher_avatar_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        if (isPlaying && isVoiceActive) {
          Surface(
            color = StudioEmeraldLight,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.padding(top = if (isFullscreen) 44.dp else 34.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = ChalkboardDeep,
                modifier = Modifier.size(10.dp),
              )
              Text(
                text = "VO",
                color = ChalkboardDeep,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Surface(
        color = ChalkboardSurface.copy(alpha = 0.85f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChalkboardElevated),
      ) {
        IconButton(
          onClick = onToggleFullscreen,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("fullscreen_toggle_button"),
        ) {
          Icon(
            imageVector =
              if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
            contentDescription = if (isFullscreen) "Keluar Layar Penuh" else "Layar Penuh",
            tint = ChalkInk,
          )
        }
      }
    }

    // Bottom Live Indonesian Subtitle Overlay
    AnimatedVisibility(
      visible = isSubtitlesEnabled && currentSubtitle.isNotBlank(),
      enter = fadeIn(tween(200)),
      exit = fadeOut(tween(200)),
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(
            start = 14.dp,
            end = 14.dp,
            bottom = if (isFullscreen) 12.dp else 10.dp,
          )
          .testTag("video_subtitle_overlay"),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.82f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
      ) {
        Text(
          text = currentSubtitle,
          color = Color.White,
          fontSize = if (isFullscreen) 14.sp else 12.sp,
          lineHeight = if (isFullscreen) 19.sp else 16.sp,
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
      }
    }
  }
}

@Composable
private fun StageFormulaRow(
  name: String,
  num: String,
  numColor: Color,
  den: String,
  denColor: Color,
  mnemonic: String,
  highlighted: Boolean,
) {
  Surface(
    color = if (highlighted) ChalkboardElevated else ChalkboardSurface.copy(alpha = 0.85f),
    shape = RoundedCornerShape(12.dp),
    border =
      androidx.compose.foundation.BorderStroke(
        width = if (highlighted) 1.5.dp else 1.dp,
        color = if (highlighted) StudioBlueLight else ChalkboardElevated,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "$name = ",
          color = ChalkInk,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = JetBrainsMonoFontFamily,
        )
        Text(
          text = num,
          color = numColor,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = JetBrainsMonoFontFamily,
        )
        Text(
          text = "/",
          color = ChalkMuted,
          fontSize = 13.sp,
          fontFamily = JetBrainsMonoFontFamily,
        )
        Text(
          text = den,
          color = denColor,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = JetBrainsMonoFontFamily,
        )
      }
      Surface(color = StudioBlueLight.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp)) {
        Text(
          text = mnemonic,
          color = StudioBlueLight,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = SpaceGroteskFontFamily,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun StageStepPill(text: String, accent: Color) {
  Surface(
    color = ChalkboardSurface,
    shape = RoundedCornerShape(10.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
  ) {
    Text(
      text = text,
      color = ChalkInk,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = JetBrainsMonoFontFamily,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun StageSummaryCard(number: String, text: String, accent: Color) {
  Surface(
    color = ChalkboardSurface,
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(22.dp).clip(CircleShape).background(accent),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = number,
          color = ChalkboardDeep,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        color = ChalkInk,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

private fun DrawScope.drawBlueprintGrid() {
  val step = 28.dp.toPx()
  val gridColor = Color(0xFF1E293B).copy(alpha = 0.65f)
  var x = 0f
  while (x < size.width) {
    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    x += step
  }
  var y = 0f
  while (y < size.height) {
    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    y += step
  }
}

private fun DrawScope.drawRealWorldTreeHook(textMeasurer: TextMeasurer, pulseAlpha: Float) {
  val groundY = size.height * 0.72f
  val observerX = size.width * 0.20f
  val treeX = size.width * 0.74f
  val treeTopY = size.height * 0.24f

  drawLine(
    color = Color(0xFF92400E),
    start = Offset(treeX, groundY),
    end = Offset(treeX, size.height * 0.44f),
    strokeWidth = 10.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawCircle(
    color = StudioEmeraldLight.copy(alpha = 0.30f),
    radius = size.height * 0.14f,
    center = Offset(treeX, size.height * 0.34f),
  )
  drawCircle(
    color = StudioEmeraldLight.copy(alpha = 0.45f),
    radius = size.height * 0.10f,
    center = Offset(treeX - 14.dp.toPx(), size.height * 0.37f),
  )

  drawCircle(
    color = StudioBlueLight,
    radius = 7.dp.toPx(),
    center = Offset(observerX, groundY - 26.dp.toPx()),
  )
  drawLine(
    color = StudioBlueLight,
    start = Offset(observerX, groundY - 19.dp.toPx()),
    end = Offset(observerX, groundY),
    strokeWidth = 4.dp.toPx(),
    cap = StrokeCap.Round,
  )

  drawLine(
    color = StudioEmeraldLight,
    start = Offset(observerX, groundY),
    end = Offset(treeX, groundY),
    strokeWidth = 3.5.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = StudioCoralLight.copy(alpha = pulseAlpha),
    start = Offset(treeX, groundY),
    end = Offset(treeX, treeTopY),
    strokeWidth = 4.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = StudioAmberLight,
    start = Offset(observerX, groundY),
    end = Offset(treeX, treeTopY),
    strokeWidth = 3.dp.toPx(),
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
  )

  drawArc(
    color = StudioBlueLight,
    startAngle = -35f,
    sweepAngle = 35f,
    useCenter = false,
    topLeft = Offset(observerX - 24.dp.toPx(), groundY - 24.dp.toPx()),
    size = Size(48.dp.toPx(), 48.dp.toPx()),
    style = Stroke(width = 2.5.dp.toPx()),
  )

  drawCanvasBadge(textMeasurer, "h = ?", Offset(treeX + 12.dp.toPx(), (groundY + treeTopY) / 2f), StudioCoralLight)
  drawCanvasBadge(textMeasurer, "Jarak (Sa)", Offset((observerX + treeX) / 2f - 28.dp.toPx(), groundY + 6.dp.toPx()), StudioEmeraldLight)
  drawCanvasBadge(textMeasurer, "α", Offset(observerX + 28.dp.toPx(), groundY - 22.dp.toPx()), StudioBlueLight)
}

private fun DrawScope.drawLabeledRightTriangle(
  textMeasurer: TextMeasurer,
  topAngleMode: Boolean,
  highlightSide: Int,
  pulseAlpha: Float,
) {
  val leftX = size.width * 0.28f
  val rightX = size.width * 0.72f
  val topY = size.height * 0.24f
  val bottomY = size.height * 0.72f

  val topVertex = Offset(leftX, topY)
  val rightAngleVertex = Offset(leftX, bottomY)
  val bottomRightVertex = Offset(rightX, bottomY)

  val path =
    Path().apply {
      moveTo(topVertex.x, topVertex.y)
      lineTo(rightAngleVertex.x, rightAngleVertex.y)
      lineTo(bottomRightVertex.x, bottomRightVertex.y)
      close()
    }
  drawPath(path, color = ChalkboardSurface.copy(alpha = 0.72f))

  val boxSize = 18.dp.toPx()
  drawLine(StudioBlueLight, Offset(leftX, bottomY - boxSize), Offset(leftX + boxSize, bottomY - boxSize), 2.5.dp.toPx())
  drawLine(StudioBlueLight, Offset(leftX + boxSize, bottomY - boxSize), Offset(leftX + boxSize, bottomY), 2.5.dp.toPx())

  val verticalColor = if (topAngleMode) StudioEmeraldLight else StudioCoralLight
  val horizontalColor = if (topAngleMode) StudioCoralLight else StudioEmeraldLight
  val verticalLabel = if (topAngleMode) "Samping (Sa)" else "Depan (De)"
  val horizontalLabel = if (topAngleMode) "Depan (De)" else "Samping (Sa)"

  val vertWidth = if ((topAngleMode && highlightSide == 2) || (!topAngleMode && highlightSide == 1)) 6.dp.toPx() else 4.dp.toPx()
  val horizWidth = if ((topAngleMode && highlightSide == 1) || (!topAngleMode && highlightSide == 2)) 6.dp.toPx() else 4.dp.toPx()
  val hypWidth = if (highlightSide == 3) 6.dp.toPx() else 4.dp.toPx()

  drawLine(
    color = verticalColor.copy(alpha = if (highlightSide == 1 && !topAngleMode) pulseAlpha else 1f),
    start = topVertex,
    end = rightAngleVertex,
    strokeWidth = vertWidth,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = horizontalColor.copy(alpha = if (highlightSide == 2 && !topAngleMode) pulseAlpha else 1f),
    start = rightAngleVertex,
    end = bottomRightVertex,
    strokeWidth = horizWidth,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = StudioAmberLight.copy(alpha = if (highlightSide == 3) pulseAlpha else 1f),
    start = topVertex,
    end = bottomRightVertex,
    strokeWidth = hypWidth,
    cap = StrokeCap.Round,
  )

  if (!topAngleMode) {
    drawArc(
      color = StudioBlueLight,
      startAngle = 180f,
      sweepAngle = 48f,
      useCenter = false,
      topLeft = Offset(rightX - 30.dp.toPx(), bottomY - 30.dp.toPx()),
      size = Size(60.dp.toPx(), 60.dp.toPx()),
      style = Stroke(width = 3.dp.toPx()),
    )
    drawCanvasBadge(textMeasurer, "α", Offset(rightX - 42.dp.toPx(), bottomY - 24.dp.toPx()), StudioBlueLight)
  } else {
    drawArc(
      color = StudioBlueLight,
      startAngle = 42f,
      sweepAngle = 48f,
      useCenter = false,
      topLeft = Offset(leftX - 28.dp.toPx(), topY - 28.dp.toPx()),
      size = Size(56.dp.toPx(), 56.dp.toPx()),
      style = Stroke(width = 3.dp.toPx()),
    )
    drawCanvasBadge(textMeasurer, "α", Offset(leftX + 12.dp.toPx(), topY + 28.dp.toPx()), StudioBlueLight)
  }

  drawCanvasBadge(textMeasurer, verticalLabel, Offset(leftX - 88.dp.toPx(), (topY + bottomY) / 2f - 8.dp.toPx()), verticalColor)
  drawCanvasBadge(textMeasurer, horizontalLabel, Offset((leftX + rightX) / 2f - 38.dp.toPx(), bottomY + 6.dp.toPx()), horizontalColor)
  drawCanvasBadge(textMeasurer, "Miring (Mi)", Offset((leftX + rightX) / 2f + 10.dp.toPx(), (topY + bottomY) / 2f - 24.dp.toPx()), StudioAmberLight)
  drawCanvasBadge(textMeasurer, "90°", Offset(leftX + 20.dp.toPx(), bottomY - 22.dp.toPx()), ChalkMuted)
}

private fun DrawScope.drawCompactReferenceTriangle(textMeasurer: TextMeasurer) {
  val leftX = size.width * 0.22f
  val rightX = size.width * 0.88f
  val topY = size.height * 0.16f
  val bottomY = size.height * 0.80f

  drawLine(StudioCoralLight, Offset(leftX, topY), Offset(leftX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(StudioEmeraldLight, Offset(leftX, bottomY), Offset(rightX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(StudioAmberLight, Offset(leftX, topY), Offset(rightX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawCanvasBadge(textMeasurer, "De", Offset(leftX - 24.dp.toPx(), (topY + bottomY) / 2f - 6.dp.toPx()), StudioCoralLight)
  drawCanvasBadge(textMeasurer, "Sa", Offset((leftX + rightX) / 2f - 8.dp.toPx(), bottomY + 4.dp.toPx()), StudioEmeraldLight)
  drawCanvasBadge(textMeasurer, "Mi", Offset((leftX + rightX) / 2f + 4.dp.toPx(), (topY + bottomY) / 2f - 18.dp.toPx()), StudioAmberLight)
  drawCanvasBadge(textMeasurer, "α", Offset(rightX - 26.dp.toPx(), bottomY - 22.dp.toPx()), StudioBlueLight)
}

private fun DrawScope.drawExample345Triangle(textMeasurer: TextMeasurer) {
  val leftX = size.width * 0.20f
  val rightX = size.width * 0.86f
  val topY = size.height * 0.20f
  val bottomY = size.height * 0.78f

  drawLine(StudioCoralLight, Offset(leftX, topY), Offset(leftX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(StudioEmeraldLight, Offset(leftX, bottomY), Offset(rightX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(StudioAmberLight, Offset(leftX, topY), Offset(rightX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawCanvasBadge(textMeasurer, "3 cm", Offset(leftX - 32.dp.toPx(), (topY + bottomY) / 2f - 8.dp.toPx()), StudioCoralLight)
  drawCanvasBadge(textMeasurer, "4 cm", Offset((leftX + rightX) / 2f - 14.dp.toPx(), bottomY + 4.dp.toPx()), StudioEmeraldLight)
  drawCanvasBadge(textMeasurer, "5 cm", Offset((leftX + rightX) / 2f + 2.dp.toPx(), (topY + bottomY) / 2f - 20.dp.toPx()), StudioAmberLight)
  drawCanvasBadge(textMeasurer, "α", Offset(rightX - 26.dp.toPx(), bottomY - 22.dp.toPx()), StudioBlueLight)
}

private fun DrawScope.drawExampleTreeTriangle(textMeasurer: TextMeasurer) {
  val leftX = size.width * 0.14f
  val rightX = size.width * 0.84f
  val topY = size.height * 0.20f
  val bottomY = size.height * 0.78f

  drawLine(StudioEmeraldLight, Offset(leftX, bottomY), Offset(rightX, bottomY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(StudioCoralLight, Offset(rightX, bottomY), Offset(rightX, topY), 4.dp.toPx(), StrokeCap.Round)
  drawLine(
    StudioAmberLight,
    Offset(leftX, bottomY),
    Offset(rightX, topY),
    3.dp.toPx(),
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
  )
  drawCanvasBadge(textMeasurer, "12 m", Offset((leftX + rightX) / 2f - 16.dp.toPx(), bottomY + 4.dp.toPx()), StudioEmeraldLight)
  drawCanvasBadge(textMeasurer, "h = ?", Offset(rightX - 34.dp.toPx(), (topY + bottomY) / 2f - 10.dp.toPx()), StudioCoralLight)
  drawCanvasBadge(textMeasurer, "30°", Offset(leftX + 18.dp.toPx(), bottomY - 22.dp.toPx()), StudioBlueLight)
}

private fun DrawScope.drawCanvasBadge(
  textMeasurer: TextMeasurer,
  text: String,
  topLeft: Offset,
  color: Color,
) {
  val layoutResult =
    textMeasurer.measure(
      text = text,
      style =
        TextStyle(
          color = color,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = JetBrainsMonoFontFamily,
        ),
    )
  val clampedX = topLeft.x.coerceIn(4f, (size.width - layoutResult.size.width - 4f).coerceAtLeast(4f))
  val clampedY = topLeft.y.coerceIn(4f, (size.height - layoutResult.size.height - 4f).coerceAtLeast(4f))
  drawText(
    textLayoutResult = layoutResult,
    topLeft = Offset(clampedX, clampedY),
  )
}

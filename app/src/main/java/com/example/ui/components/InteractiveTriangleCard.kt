package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChalkboardDeep
import com.example.ui.theme.ChalkboardElevated
import com.example.ui.theme.ChalkboardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioAmberLight
import com.example.ui.theme.StudioBlueLight
import com.example.ui.theme.StudioCoralLight
import com.example.ui.theme.StudioEmeraldLight
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

@Composable
fun InteractiveTriangleCard(
  angleDeg: Int,
  onAngleChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rad = Math.toRadians(angleDeg.toDouble())
  val sinVal = sin(rad)
  val cosVal = cos(rad)
  val tanVal = tan(rad)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Laboratorium Segitiga Interaktif",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Geser sudut α untuk melihat perubahan De, Sa, dan rasio",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = "α = $angleDeg°",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ChalkboardDeep)
            .border(1.dp, ChalkboardElevated, RoundedCornerShape(14.dp))
      ) {
        val paddingH = size.width * 0.16f
        val baseY = size.height * 0.84f
        val maxH = size.height * 0.68f
        val maxW = size.width - paddingH * 2f

        // Keep triangle fitted cleanly while preserving accurate angle proportions
        val desiredRatio = tanVal.toFloat()
        val baseLen: Float
        val heightLen: Float
        if (maxW * desiredRatio <= maxH) {
          baseLen = maxW * 0.72f
          heightLen = baseLen * desiredRatio
        } else {
          heightLen = maxH
          baseLen = (heightLen / desiredRatio).coerceAtLeast(36f)
        }

        val rightX = (size.width + baseLen) / 2f
        val leftX = rightX - baseLen
        val topY = baseY - heightLen

        val path =
          Path().apply {
            moveTo(rightX, topY)
            lineTo(rightX, baseY)
            lineTo(leftX, baseY)
            close()
          }
        drawPath(path, ChalkboardSurface.copy(alpha = 0.75f))

        // 90 deg mark at bottom-right
        val sq = 12.dp.toPx().coerceAtMost(heightLen * 0.35f).coerceAtMost(baseLen * 0.35f)
        drawLine(StudioBlueLight, Offset(rightX - sq, baseY), Offset(rightX - sq, baseY - sq), 2.dp.toPx())
        drawLine(StudioBlueLight, Offset(rightX - sq, baseY - sq), Offset(rightX, baseY - sq), 2.dp.toPx())

        // Sa (bottom), De (right vertical), Mi (hypotenuse)
        drawLine(StudioEmeraldLight, Offset(leftX, baseY), Offset(rightX, baseY), 4.dp.toPx(), StrokeCap.Round)
        drawLine(StudioCoralLight, Offset(rightX, baseY), Offset(rightX, topY), 4.dp.toPx(), StrokeCap.Round)
        drawLine(StudioAmberLight, Offset(leftX, baseY), Offset(rightX, topY), 4.dp.toPx(), StrokeCap.Round)

        // Angle arc at bottom-left
        val arcRadius = 26.dp.toPx().coerceAtMost(baseLen * 0.5f)
        drawArc(
          color = StudioBlueLight,
          startAngle = -angleDeg.toFloat(),
          sweepAngle = angleDeg.toFloat(),
          useCenter = false,
          topLeft = Offset(leftX - arcRadius, baseY - arcRadius),
          size = Size(arcRadius * 2, arcRadius * 2),
          style = Stroke(width = 2.5.dp.toPx()),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Slider(
        value = angleDeg.toFloat(),
        onValueChange = { onAngleChange(it.toInt()) },
        valueRange = 15f..75f,
        colors =
          SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
          ),
        modifier = Modifier.testTag("angle_explorer_slider"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RatioChip(
          label = "sin($angleDeg°)",
          value = String.format(Locale("id", "ID"), "%.2f", sinVal),
          accent = Color(0xFFDC2626),
          modifier = Modifier.weight(1f),
        )
        RatioChip(
          label = "cos($angleDeg°)",
          value = String.format(Locale("id", "ID"), "%.2f", cosVal),
          accent = Color(0xFF059669),
          modifier = Modifier.weight(1f),
        )
        RatioChip(
          label = "tan($angleDeg°)",
          value = String.format(Locale("id", "ID"), "%.2f", tanVal),
          accent = Color(0xFFD97706),
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun RatioChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = accent.copy(alpha = 0.09f),
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = accent,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

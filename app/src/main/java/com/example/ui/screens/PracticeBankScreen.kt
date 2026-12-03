package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PracticeQuestion
import com.example.model.QuestionType
import com.example.model.TrigonoContentRepository
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.QuizMode
import com.example.viewmodel.TrigonoUiState

@Composable
fun PracticeBankScreen(
  uiState: TrigonoUiState,
  questions: List<PracticeQuestion>,
  onSetQuizMode: (QuizMode) -> Unit,
  onSelectMcqOption: (Int, Int) -> Unit,
  onUpdateEssayNote: (Int, String) -> Unit,
  onToggleSolution: (Int) -> Unit,
  onSubmitQuiz: () -> Unit,
  onResetQuiz: () -> Unit,
  onCopySuccess: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isExpandedWidth = maxWidth >= 840.dp
    val horizontalPad = if (isExpandedWidth) 20.dp else 16.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Bagian 2: Bank Soal Kelas 10",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = "3 Pilihan Ganda + 2 Uraian + Kunci & Pembahasan",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
              }
              FilledTonalButton(
                onClick = {
                  clipboardManager.setText(
                    AnnotatedString(TrigonoContentRepository.formatAllQuestionsMarkdown())
                  )
                  onCopySuccess("Bank soal & pembahasan disalin")
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_all_quiz_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = "Salin Semua Soal",
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Salin")
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              SegmentedButton(
                selected = uiState.quizMode == QuizMode.INTERAKTIF,
                onClick = { onSetQuizMode(QuizMode.INTERAKTIF) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mode_interaktif_button"),
              ) {
                Text("Latihan Interaktif")
              }
              SegmentedButton(
                selected = uiState.quizMode == QuizMode.KUNCI_PEMBAHASAN,
                onClick = { onSetQuizMode(QuizMode.KUNCI_PEMBAHASAN) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mode_kunci_button"),
              ) {
                Text("Kunci & Pembahasan")
              }
            }
          }
        }
      }

      if (uiState.quizMode == QuizMode.INTERAKTIF && uiState.quizSubmitted) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Skor Pilihan Ganda: ${uiState.mcqCorrectCount} / ${uiState.mcqTotalCount}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Text(
                    text = "Cocokkan juga langkah jawaban Uraian nomor 4 & 5 di bawah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
              OutlinedButton(
                onClick = onResetQuiz,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_quiz_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ulangi")
              }
            }
          }
        }
      }

      if (isExpandedWidth) {
        // 2-Column Balanced Grid on Laptop / Wide Screens
        val rows = questions.chunked(2)
        items(rows) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
          ) {
            pair.forEach { question ->
              Box(modifier = Modifier.weight(1f)) {
                QuestionCard(
                  question = question,
                  isKeyMode = uiState.quizMode == QuizMode.KUNCI_PEMBAHASAN,
                  selectedOptionIndex = uiState.selectedMcqAnswers[question.id],
                  essayNote = uiState.essayNotes[question.id].orEmpty(),
                  isSubmitted = uiState.quizSubmitted,
                  isSolutionVisible =
                    uiState.quizMode == QuizMode.KUNCI_PEMBAHASAN ||
                      question.id in uiState.revealedQuestionIds,
                  onSelectOption = { optIdx -> onSelectMcqOption(question.id, optIdx) },
                  onEssayNoteChange = { text -> onUpdateEssayNote(question.id, text) },
                  onToggleSolution = { onToggleSolution(question.id) },
                )
              }
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      } else {
        items(questions, key = { it.id }) { question ->
          QuestionCard(
            question = question,
            isKeyMode = uiState.quizMode == QuizMode.KUNCI_PEMBAHASAN,
            selectedOptionIndex = uiState.selectedMcqAnswers[question.id],
            essayNote = uiState.essayNotes[question.id].orEmpty(),
            isSubmitted = uiState.quizSubmitted,
            isSolutionVisible =
              uiState.quizMode == QuizMode.KUNCI_PEMBAHASAN ||
                question.id in uiState.revealedQuestionIds,
            onSelectOption = { optIdx -> onSelectMcqOption(question.id, optIdx) },
            onEssayNoteChange = { text -> onUpdateEssayNote(question.id, text) },
            onToggleSolution = { onToggleSolution(question.id) },
          )
        }
      }

      if (uiState.quizMode == QuizMode.INTERAKTIF && !uiState.quizSubmitted) {
        item {
          Button(
            onClick = onSubmitQuiz,
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .testTag("submit_quiz_button"),
            shape = MaterialTheme.shapes.medium,
          ) {
            Icon(
              imageVector = Icons.Rounded.Quiz,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Periksa Semua Jawaban & Pembahasan",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuestionCard(
  question: PracticeQuestion,
  isKeyMode: Boolean,
  selectedOptionIndex: Int?,
  essayNote: String,
  isSubmitted: Boolean,
  isSolutionVisible: Boolean,
  onSelectOption: (Int) -> Unit,
  onEssayNoteChange: (String) -> Unit,
  onToggleSolution: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth().testTag("question_card_${question.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color =
            if (question.type == QuestionType.PILIHAN_GANDA) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.tertiaryContainer
            },
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text =
              "Soal ${question.id} • ${if (question.type == QuestionType.PILIHAN_GANDA) "Pilihan Ganda" else "Uraian"}",
            style = MaterialTheme.typography.labelSmall,
            color =
              if (question.type == QuestionType.PILIHAN_GANDA) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.onTertiaryContainer
              },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = question.topicTag,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 8.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = question.questionText,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (question.type == QuestionType.PILIHAN_GANDA) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          question.options.forEachIndexed { idx, option ->
            val isSelected = selectedOptionIndex == idx
            val isCorrect = question.correctOptionIndex == idx
            val highlightBorder =
              when {
                (isSubmitted || isKeyMode) && isCorrect -> Color(0xFF059669)
                isSubmitted && isSelected && !isCorrect -> Color(0xFFDC2626)
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
              }
            val bgColor =
              when {
                (isSubmitted || isKeyMode) && isCorrect -> Color(0xFF059669).copy(alpha = 0.10f)
                isSubmitted && isSelected && !isCorrect -> Color(0xFFDC2626).copy(alpha = 0.10f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.surface
              }

            Surface(
              color = bgColor,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, highlightBorder),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(enabled = !isKeyMode) { onSelectOption(idx) }
                  .minimumInteractiveComponentSize()
                  .testTag("question_${question.id}_option_$idx"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(
                  selected = if (isKeyMode) isCorrect else isSelected,
                  onClick = if (isKeyMode) null else ({ onSelectOption(idx) }),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = option,
                  style = MaterialTheme.typography.bodyMedium,
                  fontFamily = JetBrainsMonoFontFamily,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      } else if (!isKeyMode) {
        OutlinedTextField(
          value = essayNote,
          onValueChange = onEssayNoteChange,
          label = { Text("Tulis langkah & jawabanmu di sini (opsional)") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("essay_input_${question.id}"),
        )
      }

      if (!isKeyMode) {
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
          onClick = onToggleSolution,
          modifier =
            Modifier.align(Alignment.End)
              .minimumInteractiveComponentSize()
              .testTag("toggle_solution_${question.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Lightbulb,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isSolutionVisible) "Sembunyikan Pembahasan" else "Lihat Kunci & Pembahasan")
        }
      }

      AnimatedVisibility(visible = isSolutionVisible) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
          )
          Surface(
            color = Color(0xFF059669).copy(alpha = 0.10f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.30f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Kunci Jawaban: ${question.shortAnswerKey}",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF065F46),
                fontWeight = FontWeight.Bold,
              )
              question.stepByStepSolution.forEach { step ->
                Text(
                  text = step,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}

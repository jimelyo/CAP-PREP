package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.CapScoreCalculator
import com.example.domain.ExamResult
import com.example.ui.state.ReviewFilter
import com.example.ui.theme.CapMonoTextStyle
import com.example.ui.theme.CapTheme

@Composable
fun ResultScreen(
    result: ExamResult,
    onOpenReview: (ReviewFilter) -> Unit,
    onRetryWrong: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler { onGoHome() }

    val verdictBg = if (result.passed) CapTheme.colors.correctContainer else CapTheme.colors.wrongContainer
    val verdictFg = if (result.passed) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer
    val verdictAccent = if (result.passed) CapTheme.colors.correct else CapTheme.colors.wrong

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.statusBars),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 20.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = verdictBg,
                        border = BorderStroke(1.5.dp, verdictAccent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (result.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = verdictAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (result.passed) "APTO" else "NO APTO",
                                style = MaterialTheme.typography.displaySmall,
                                color = verdictFg
                            )
                            Text(
                                text = result.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = verdictFg.copy(alpha = 0.85f)
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = CapScoreCalculator.formatScore(result.score),
                                    style = CapMonoTextStyle.copy(
                                        fontSize = MaterialTheme.typography.displaySmall.fontSize,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = verdictFg
                                )
                                Text(
                                    text = "/ ${CapScoreCalculator.formatScore(result.maxScore)} pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = verdictFg.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                            Text(
                                text = "Mínimo para aprobar: ${CapScoreCalculator.formatScore(result.passThreshold)} · Tiempo: ${CapScoreCalculator.formatDuration(result.elapsedSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = verdictFg.copy(alpha = 0.82f)
                            )
                        }
                    }
                }

                // Official stat grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ResultStatTile(
                            label = "Aciertos",
                            value = "${result.correctCount}",
                            points = "+${result.correctCount}",
                            color = CapTheme.colors.correct,
                            modifier = Modifier.weight(1f)
                        )
                        ResultStatTile(
                            label = "Fallos",
                            value = "${result.wrongCount}",
                            points = "−${CapScoreCalculator.formatScore(result.wrongCount * 0.5)}",
                            color = CapTheme.colors.wrong,
                            modifier = Modifier.weight(1f)
                        )
                        ResultStatTile(
                            label = "En blanco",
                            value = "${result.blankCount}",
                            points = "0",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (result.commonCount > 0 && result.specialtyCount > 0) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Distribución oficial del examen",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${result.commonCount} comunes (Secc. 1ª) + ${result.specialtyCount} de especialidad · todos los objetivos cubiertos.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Text(
                                    text = "${result.commonCount}+${result.specialtyCount}",
                                    style = CapMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Actions
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenReview(ReviewFilter.ALL) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("result_review_all_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Outlined.Visibility, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ver respuestas y explicaciones")
                        }

                        if (result.wrongQuestionIds.isNotEmpty()) {
                            Button(
                                onClick = onRetryWrong,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("result_retry_wrong_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CapTheme.colors.signalAmber,
                                    contentColor = CapTheme.colors.onSignalAmber
                                )
                            ) {
                                Icon(imageVector = Icons.Outlined.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Repasar ${result.wrongQuestionIds.size} falladas ahora")
                            }
                        }

                        OutlinedButton(
                            onClick = onGoHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("result_home_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Outlined.Home, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Volver al inicio")
                        }
                    }
                }

                // Breakdown by objective
                item {
                    Text(
                        text = "Rendimiento por objetivo",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(result.breakdown, key = { it.objectiveCode }) { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, CapTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Obj. ${item.objectiveCode} · ${item.categoryLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${item.correct}/${item.total} (${item.accuracyPercent}%)",
                                    style = CapMonoTextStyle,
                                    color = if (item.accuracyPercent >= 50) CapTheme.colors.correct else CapTheme.colors.wrong
                                )
                            }
                            LinearProgressIndicator(
                                progress = { item.accuracyPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = if (item.accuracyPercent >= 50) CapTheme.colors.correct else CapTheme.colors.wrong,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
            }
        }
    }
}

@Composable
private fun ResultStatTile(
    label: String,
    value: String,
    points: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CapTheme.colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = CapMonoTextStyle.copy(
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$points pts",
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.85f)
            )
        }
    }
}

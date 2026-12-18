package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CapScoreCalculator
import com.example.domain.CorrectionMode
import com.example.domain.ExamSession
import com.example.ui.components.ConfirmExitDialog
import com.example.ui.components.ConfirmFinishDialog
import com.example.ui.components.QuestionGridSheet
import com.example.ui.theme.CapMonoTextStyle
import com.example.ui.theme.CapTheme

@Composable
fun ExamScreen(
    session: ExamSession,
    bookmarkedIds: Set<String>,
    isDarkTheme: Boolean,
    showQuestionGrid: Boolean,
    showExitDialog: Boolean,
    showFinishDialog: Boolean,
    onToggleTheme: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onClearAnswer: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onJumpToIndex: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onShowGrid: (Boolean) -> Unit,
    onShowExitDialog: (Boolean) -> Unit,
    onShowFinishDialog: (Boolean) -> Unit,
    onConfirmExit: () -> Unit,
    onConfirmFinish: () -> Unit
) {
    BackHandler {
        onShowExitDialog(true)
    }

    val item = session.currentItem
    val question = item.question
    val selectedOption = session.answers[question.id]
    val isRevealed = session.isCurrentRevealed
    val isSaved = question.id in bookmarkedIds
    val isLast = session.currentIndex == session.items.lastIndex
    val progress by animateFloatAsState(
        targetValue = (session.currentIndex + 1).toFloat() / session.totalCount.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "exam_progress"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onShowExitDialog(true) },
                            modifier = Modifier.testTag("exam_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Salir del examen"
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${session.currentIndex + 1} / ${session.totalCount}",
                                    style = CapMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (session.correctionMode == CorrectionMode.IMMEDIATE) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        CapTheme.colors.signalAmberContainer
                                    }
                                ) {
                                    Text(
                                        text = if (session.correctionMode == CorrectionMode.IMMEDIATE) "INMEDIATA" else "AL FINAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (session.correctionMode == CorrectionMode.IMMEDIATE) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            CapTheme.colors.onSignalAmberContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            val timeLimit = session.timeLimitSeconds
                            val remainingSeconds = timeLimit?.let { (it - session.elapsedSeconds).coerceAtLeast(0L) }
                            val isLowTime = remainingSeconds != null && remainingSeconds <= 5L * 60L
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = if (isLowTime) CapTheme.colors.wrong else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = CapScoreCalculator.formatDuration(remainingSeconds ?: session.elapsedSeconds) +
                                        " · ${session.answeredCount} resp.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLowTime) CapTheme.colors.wrong else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("exam_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (isDarkTheme) "Cambiar a tema claro" else "Cambiar a tema oscuro",
                                tint = if (isDarkTheme) CapTheme.colors.signalAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("exam_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Quitar de guardadas" else "Guardar pregunta",
                                tint = if (isSaved) CapTheme.colors.signalAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onShowGrid(true) },
                            modifier = Modifier.testTag("exam_grid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GridView,
                                contentDescription = "Abrir mapa de preguntas"
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = CapTheme.colors.signalAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    HorizontalDivider(color = CapTheme.colors.cardBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPrevious,
                            enabled = session.currentIndex > 0,
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("exam_prev_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Anterior")
                        }

                        if (session.correctionMode == CorrectionMode.DEFERRED && selectedOption != null) {
                            TextButton(
                                onClick = onClearAnswer,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("exam_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Limpiar")
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (isLast) {
                            Button(
                                onClick = { onShowFinishDialog(true) },
                                modifier = Modifier
                                    .weight(if (session.correctionMode == CorrectionMode.DEFERRED && selectedOption != null) 1f else 1.2f)
                                    .heightIn(min = 50.dp)
                                    .testTag("exam_finish_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CapTheme.colors.signalAmber,
                                    contentColor = CapTheme.colors.onSignalAmber
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Corregir", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onNext,
                                modifier = Modifier
                                    .weight(if (session.correctionMode == CorrectionMode.DEFERRED && selectedOption != null) 1f else 1.1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("exam_next_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Siguiente")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = session.currentIndex,
                transitionSpec = {
                    fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith
                        fadeOut(spring(stiffness = Spring.StiffnessMedium))
                },
                label = "question_transition"
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Question Card echoing the official Ministry COD format
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, CapTheme.colors.cardBorder),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "COD: ${question.cod}",
                                        style = CapMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Obj. ${question.objective} · ${question.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }

                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Answer options A / B / C / D
                    val letters = listOf("a", "b", "c", "d")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEachIndexed { idx, optionText ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == question.correctIndex

                            AnswerOptionCard(
                                letter = letters.getOrElse(idx) { "${idx + 1}" },
                                text = optionText,
                                isSelected = isSelected,
                                isCorrect = isCorrect,
                                isRevealed = isRevealed,
                                onClick = { onSelectAnswer(idx) },
                                testTag = "option_${idx}"
                            )
                        }
                    }

                    // Immediate-mode explanation card
                    AnimatedVisibility(
                        visible = isRevealed,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        val userWasRight = selectedOption == question.correctIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (userWasRight) CapTheme.colors.correctContainer else CapTheme.colors.wrongContainer,
                            border = BorderStroke(
                                1.dp,
                                if (userWasRight) CapTheme.colors.correct.copy(alpha = 0.5f)
                                else CapTheme.colors.wrong.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (userWasRight) Icons.Rounded.CheckCircle else Icons.Outlined.Lightbulb,
                                        contentDescription = null,
                                        tint = if (userWasRight) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (userWasRight) {
                                            "¡Correcto! (+1,0 punto)"
                                        } else {
                                            "Respuesta correcta: ${letters.getOrElse(question.correctIndex) { "" }.uppercase()} (−0,5 punto)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (userWasRight) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer
                                    )
                                }
                                Text(
                                    text = "Norma / Referencia oficial:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = (if (userWasRight) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer)
                                        .copy(alpha = 0.8f)
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (userWasRight) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer
                                )
                                Text(
                                    text = "Obj. ${question.objective} · ${question.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = (if (userWasRight) CapTheme.colors.onCorrectContainer else CapTheme.colors.onWrongContainer)
                                        .copy(alpha = 0.72f)
                                )
                            }
                        }
                    }

                    // Subtle finish button accessible before the last question
                    if (!isLast && session.answeredCount > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = { onShowFinishDialog(true) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("exam_early_finish_button")
                            ) {
                                Text("Finalizar y corregir ahora (${session.answeredCount}/${session.totalCount})")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuestionGrid) {
        QuestionGridSheet(
            session = session,
            bookmarkedIds = bookmarkedIds,
            onSelectIndex = onJumpToIndex,
            onDismiss = { onShowGrid(false) },
            onFinishClick = {
                onShowGrid(false)
                onShowFinishDialog(true)
            }
        )
    }

    if (showExitDialog) {
        ConfirmExitDialog(
            answeredCount = session.answeredCount,
            totalCount = session.totalCount,
            onDismiss = { onShowExitDialog(false) },
            onConfirmExit = onConfirmExit
        )
    }

    if (showFinishDialog) {
        ConfirmFinishDialog(
            answeredCount = session.answeredCount,
            totalCount = session.totalCount,
            isImmediate = session.correctionMode == CorrectionMode.IMMEDIATE,
            onDismiss = { onShowFinishDialog(false) },
            onConfirmFinish = onConfirmFinish
        )
    }
}

@Composable
private fun AnswerOptionCard(
    letter: String,
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isRevealed: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val targetBg: Color
    val targetBorder: Color
    val badgeBg: Color
    val badgeFg: Color
    val textColor: Color

    when {
        isRevealed && isCorrect -> {
            targetBg = CapTheme.colors.correctContainer
            targetBorder = CapTheme.colors.correct
            badgeBg = CapTheme.colors.correct
            badgeFg = Color.White
            textColor = CapTheme.colors.onCorrectContainer
        }
        isRevealed && isSelected && !isCorrect -> {
            targetBg = CapTheme.colors.wrongContainer
            targetBorder = CapTheme.colors.wrong
            badgeBg = CapTheme.colors.wrong
            badgeFg = Color.White
            textColor = CapTheme.colors.onWrongContainer
        }
        !isRevealed && isSelected -> {
            targetBg = MaterialTheme.colorScheme.primaryContainer
            targetBorder = MaterialTheme.colorScheme.primary
            badgeBg = MaterialTheme.colorScheme.primary
            badgeFg = MaterialTheme.colorScheme.onPrimary
            textColor = MaterialTheme.colorScheme.onPrimaryContainer
        }
        else -> {
            targetBg = MaterialTheme.colorScheme.surface
            targetBorder = CapTheme.colors.cardBorder
            badgeBg = MaterialTheme.colorScheme.surfaceVariant
            badgeFg = MaterialTheme.colorScheme.onSurfaceVariant
            textColor = MaterialTheme.colorScheme.onSurface
        }
    }

    val animatedBg by animateColorAsState(targetBg, spring(stiffness = Spring.StiffnessMediumLow), label = "opt_bg")
    val animatedBorder by animateColorAsState(targetBorder, spring(stiffness = Spring.StiffnessMediumLow), label = "opt_border")

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = animatedBg,
        border = BorderStroke(if (isSelected || (isRevealed && isCorrect)) 1.5.dp else 1.dp, animatedBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = badgeBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter.uppercase(),
                        style = CapMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            if (isRevealed && isCorrect) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Respuesta correcta",
                    tint = CapTheme.colors.correct,
                    modifier = Modifier.size(22.dp)
                )
            } else if (isRevealed && isSelected && !isCorrect) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Respuesta incorrecta",
                    tint = CapTheme.colors.wrong,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

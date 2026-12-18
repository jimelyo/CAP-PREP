package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CapSpecialty
import com.example.domain.CorrectionMode
import com.example.domain.ExamSession
import com.example.ui.theme.CapMonoTextStyle
import com.example.ui.theme.CapTheme

@Composable
fun ThemeToggleButton(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, CapTheme.colors.cardBorder)
    ) {
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button")
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = if (isDarkTheme) "Cambiar a tema claro" else "Cambiar a tema oscuro",
                tint = if (isDarkTheme) CapTheme.colors.signalAmber else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CorrectionModeSelector(
    selectedMode: CorrectionMode,
    onSelectMode: (CorrectionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ModeOptionCard(
            title = CorrectionMode.IMMEDIATE.label,
            subtitle = "Solución al instante",
            icon = Icons.Outlined.Bolt,
            selected = selectedMode == CorrectionMode.IMMEDIATE,
            onClick = { onSelectMode(CorrectionMode.IMMEDIATE) },
            testTag = "mode_immediate_card",
            modifier = Modifier.weight(1f)
        )
        ModeOptionCard(
            title = CorrectionMode.DEFERRED.label,
            subtitle = "Al terminar el test",
            icon = Icons.Outlined.AssignmentTurnedIn,
            selected = selectedMode == CorrectionMode.DEFERRED,
            onClick = { onSelectMode(CorrectionMode.DEFERRED) },
            testTag = "mode_deferred_card",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mode_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mode_border"
    )
    val contentTint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 76.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Seleccionado",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) contentTint.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SpecialtySelectorRow(
    selectedSpecialty: CapSpecialty,
    onSelectSpecialty: (CapSpecialty) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SpecialtyPillCard(
            label = "Mercancías",
            icon = Icons.Outlined.LocalShipping,
            selected = selectedSpecialty == CapSpecialty.MERCANCIAS,
            onClick = { onSelectSpecialty(CapSpecialty.MERCANCIAS) },
            testTag = "specialty_goods_button",
            modifier = Modifier.weight(1f)
        )
        SpecialtyPillCard(
            label = "Viajeros",
            icon = Icons.Outlined.DirectionsBus,
            selected = selectedSpecialty == CapSpecialty.VIAJEROS,
            onClick = { onSelectSpecialty(CapSpecialty.VIAJEROS) },
            testTag = "specialty_passengers_button",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SpecialtyPillCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "spec_bg"
    )
    val content by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "spec_content"
    )
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CapTheme.colors.signalAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionGridSheet(
    session: ExamSession,
    bookmarkedIds: Set<String>,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit,
    onFinishClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mapa de preguntas",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${session.answeredCount} de ${session.totalCount} respondidas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onFinishClick,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("grid_finish_button")
                ) {
                    Text("Corregir")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = MaterialTheme.colorScheme.primary, label = "Respondida")
                if (session.correctionMode == CorrectionMode.IMMEDIATE) {
                    LegendDot(color = CapTheme.colors.correct, label = "Bien")
                    LegendDot(color = CapTheme.colors.wrong, label = "Mal")
                }
                LegendDot(color = MaterialTheme.colorScheme.surfaceVariant, label = "Sin resp.")
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(session.items, key = { it.question.id }) { item ->
                    val selectedOption = session.answers[item.question.id]
                    val isCurrent = item.index == session.currentIndex
                    val isSaved = item.question.id in bookmarkedIds

                    val bgColor: Color
                    val fgColor: Color
                    when {
                        selectedOption != null && session.correctionMode == CorrectionMode.IMMEDIATE -> {
                            if (selectedOption == item.question.correctIndex) {
                                bgColor = CapTheme.colors.correctContainer
                                fgColor = CapTheme.colors.onCorrectContainer
                            } else {
                                bgColor = CapTheme.colors.wrongContainer
                                fgColor = CapTheme.colors.onWrongContainer
                            }
                        }
                        selectedOption != null -> {
                            bgColor = MaterialTheme.colorScheme.primary
                            fgColor = MaterialTheme.colorScheme.onPrimary
                        }
                        else -> {
                            bgColor = MaterialTheme.colorScheme.surfaceVariant
                            fgColor = MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    }

                    val borderColor = if (isCurrent) MaterialTheme.colorScheme.secondary else Color.Transparent

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .clickable { onSelectIndex(item.index) }
                            .then(
                                if (isCurrent) Modifier.background(Color.Transparent) else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.matchParentSize(),
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(if (isCurrent) 2.dp else 0.dp, borderColor)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${item.index + 1}",
                                    style = CapMonoTextStyle.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = fgColor
                                )
                                if (isSaved) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bookmark,
                                        contentDescription = "Guardada",
                                        tint = CapTheme.colors.signalAmber,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ConfirmExitDialog(
    answeredCount: Int,
    totalCount: Int,
    onDismiss: () -> Unit,
    onConfirmExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Salir del examen?") },
        text = {
            Text(
                "Has respondido $answeredCount de $totalCount preguntas. " +
                    "Si sales ahora, esta sesión no se guardará en el historial."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmExit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_exit_button")
            ) {
                Text("Salir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Continuar")
            }
        }
    )
}

@Composable
fun ConfirmFinishDialog(
    answeredCount: Int,
    totalCount: Int,
    isImmediate: Boolean,
    onDismiss: () -> Unit,
    onConfirmFinish: () -> Unit
) {
    val unanswered = (totalCount - answeredCount).coerceAtLeast(0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Finalizar y corregir?") },
        text = {
            Text(
                buildString {
                    append("Has contestado $answeredCount de $totalCount preguntas.")
                    if (unanswered > 0) {
                        append(" Te quedan $unanswered sin responder (no penalizan).")
                    }
                    if (!isImmediate) {
                        append(" Se aplicará la corrección oficial: +1 acierto, -0,5 error.")
                    }
                }
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmFinish,
                modifier = Modifier.testTag("confirm_finish_button")
            ) {
                Text("Corregir examen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir revisando")
            }
        }
    )
}

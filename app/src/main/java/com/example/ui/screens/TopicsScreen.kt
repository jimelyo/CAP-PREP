package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CapObjectiveInfo
import com.example.domain.CapScoreCalculator
import com.example.domain.CapSection
import com.example.domain.CorrectionMode
import com.example.ui.components.CorrectionModeSelector
import com.example.ui.components.ThemeToggleButton
import com.example.ui.state.MainUiState
import com.example.ui.theme.CapMonoTextStyle
import com.example.ui.theme.CapTheme

@Composable
fun TopicsScreen(
    state: MainUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectCorrectionMode: (CorrectionMode) -> Unit,
    onObjectiveClick: (CapObjectiveInfo) -> Unit,
    onDismissPicker: () -> Unit,
    onStartObjectiveWithLimit: (CapObjectiveInfo, Int?) -> Unit,
    contentPadding: PaddingValues
) {
    val grouped = state.objectives.groupBy { it.section }
    val sectionsOrder = listOf(
        CapSection.COMUN,
        CapSection.MERCANCIAS,
        CapSection.VIAJEROS,
        CapSection.COMP_MERCANCIAS,
        CapSection.COMP_COMUN,
        CapSection.COMP_VIAJEROS
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Objetivos CAP · Marzo 2026",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${CapScoreCalculator.formatCount(state.questionBank.size)} preguntas oficiales en ${state.objectives.size} bloques",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CapTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Modo de corrección para estos tests",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CorrectionModeSelector(
                            selectedMode = state.selectedCorrectionMode,
                            onSelectMode = onSelectCorrectionMode
                        )
                    }
                }
            }

            sectionsOrder.forEach { section ->
                val list = grouped[section].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = "header_${section.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when (section) {
                                    CapSection.COMUN -> Icons.Outlined.MenuBook
                                    CapSection.MERCANCIAS -> Icons.Outlined.LocalShipping
                                    CapSection.VIAJEROS -> Icons.Outlined.DirectionsBus
                                    else -> Icons.Outlined.Extension
                                },
                                contentDescription = null,
                                tint = if (section.isMandatory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            if (section.isMandatory) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CapTheme.colors.signalAmberContainer
                                ) {
                                    Text(
                                        text = "EXAMEN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CapTheme.colors.onSignalAmberContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(list, key = { it.code }) { objective ->
                        ObjectiveRowCard(
                            objective = objective,
                            onClick = { onObjectiveClick(objective) }
                        )
                    }
                }
            }
        }
    }

    val pending = state.pendingObjective
    if (pending != null) {
        ObjectiveSizePickerSheet(
            objective = pending,
            selectedMode = state.selectedCorrectionMode,
            onSelectMode = onSelectCorrectionMode,
            onStartWithLimit = { limit -> onStartObjectiveWithLimit(pending, limit) },
            onDismiss = onDismissPicker
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObjectiveSizePickerSheet(
    objective: CapObjectiveInfo,
    selectedMode: CorrectionMode,
    onSelectMode: (CorrectionMode) -> Unit,
    onStartWithLimit: (Int?) -> Unit,
    onDismiss: () -> Unit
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
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Objetivo ${objective.code} · ${objective.questionCount} preguntas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = objective.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            CorrectionModeSelector(
                selectedMode = selectedMode,
                onSelectMode = onSelectMode
            )

            Text(
                text = "Número de preguntas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (objective.questionCount > 25) {
                    Button(
                        onClick = { onStartWithLimit(25) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("topic_size_25"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CapTheme.colors.signalAmber,
                            contentColor = CapTheme.colors.onSignalAmber
                        )
                    ) {
                        Icon(imageVector = Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test rápido · 25 preguntas", fontWeight = FontWeight.Bold)
                    }
                }
                if (objective.questionCount > 50) {
                    OutlinedButton(
                        onClick = { onStartWithLimit(50) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("topic_size_50"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Sesión media · 50 preguntas")
                    }
                }
                if (objective.questionCount > 100) {
                    OutlinedButton(
                        onClick = { onStartWithLimit(100) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("topic_size_100"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Formato completo · 100 preguntas")
                    }
                }
                OutlinedButton(
                    onClick = { onStartWithLimit(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("topic_size_all"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Todas las preguntas (${objective.questionCount})")
                }
            }
        }
    }
}

@Composable
private fun ObjectiveRowCard(
    objective: CapObjectiveInfo,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .testTag("objective_card_${objective.code}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CapTheme.colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (objective.section.isMandatory) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = objective.code,
                    style = CapMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (objective.section.isMandatory) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = objective.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${objective.questionCount} preguntas oficiales",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Empezar objetivo ${objective.code}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

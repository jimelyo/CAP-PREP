package com.example.domain

import kotlin.math.roundToInt

/**
 * Portable domain models for Spanish CAP exam simulation (Marzo 2026 bank).
 * Official format:
 * - Complete exam: 100 multiple-choice questions (4 options, 1 correct)
 *   = 75 Common (Sección 1ª) + 25 Specialty (Sección 2ª Mercancías or Sección 3ª Viajeros),
 *   guaranteeing at least 1 question from every official mandatory objective.
 * - Expansion exam (Mercancías <-> Viajeros): 25 questions solely from the target specialty,
 *   guaranteeing at least 1 question from every objective of that specialty.
 */
enum class CapSection(val label: String, val isMandatory: Boolean) {
    COMUN("Sección 1ª · Común (Obligatoria)", true),
    MERCANCIAS("Sección 2ª · Mercancías (Obligatoria)", true),
    VIAJEROS("Sección 3ª · Viajeros (Obligatoria)", true),
    COMP_MERCANCIAS("Sección 4ª · Complementaria Mercancías", false),
    COMP_COMUN("Secciones 4ª y 5ª · Complementaria Común", false),
    COMP_VIAJEROS("Sección 5ª · Complementaria Viajeros", false)
}

enum class CapSpecialty(val label: String, val shortLabel: String, val licenseLabel: String) {
    MERCANCIAS("Mercancías (Secc. 1ª + 2ª)", "Mercancías", "Camión C / C+E"),
    VIAJEROS("Viajeros (Secc. 1ª + 3ª)", "Viajeros", "Autobús D / D+E")
}

enum class ExamType(val title: String, val subtitle: String, val questionCount: Int, val minutes: Int) {
    INITIAL_100("CAP inicial", "100 preguntas · 2 horas", 100, 120),
    EXPANSION_25("Ampliación / promoción", "25 preguntas · 30 minutos", 25, 30)
}

enum class CorrectionMode(val label: String, val description: String) {
    IMMEDIATE(
        label = "Inmediata",
        description = "Muestra la respuesta correcta y la norma oficial al instante tras cada pregunta."
    ),
    DEFERRED(
        label = "Al finalizar",
        description = "Simula el examen oficial: las respuestas se corrigen todas al entregar."
    )
}

data class CapQuestion(
    val id: String,
    val cod: Int,
    val section: String,
    val objective: String,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val reference: String,
    val isMandatory: Boolean = true,
    val isReserve: Boolean = false
) {
    val capSection: CapSection
        get() = when (section) {
            "MERCANCIAS" -> CapSection.MERCANCIAS
            "VIAJEROS" -> CapSection.VIAJEROS
            "COMP_MERCANCIAS" -> CapSection.COMP_MERCANCIAS
            "COMP_COMUN" -> CapSection.COMP_COMUN
            "COMP_VIAJEROS" -> CapSection.COMP_VIAJEROS
            else -> CapSection.COMUN
        }
}

data class CapObjectiveInfo(
    val code: String,
    val title: String,
    val section: CapSection,
    val questionCount: Int
)

data class ExamQuestionItem(
    val index: Int,
    val question: CapQuestion
)

data class ExamSession(
    val id: String,
    val title: String,
    val specialty: CapSpecialty?,
    val correctionMode: CorrectionMode,
    val isOfficialExam: Boolean,
    val items: List<ExamQuestionItem>,
    val answers: Map<String, Int> = emptyMap(),
    val currentIndex: Int = 0,
    val elapsedSeconds: Long = 0L,
    val timeLimitSeconds: Long? = if (isOfficialExam) 120L * 60L else null
) {
    val totalCount: Int get() = items.size
    val answeredCount: Int get() = items.count { answers.containsKey(it.question.id) }
    val currentItem: ExamQuestionItem get() = items[currentIndex.coerceIn(0, items.lastIndex)]
    val isCurrentRevealed: Boolean
        get() = correctionMode == CorrectionMode.IMMEDIATE && answers.containsKey(currentItem.question.id)
}

data class ObjectiveBreakdown(
    val objectiveCode: String,
    val categoryLabel: String,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val blank: Int
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((correct.toFloat() / total.toFloat()) * 100f).roundToInt()
}

data class ExamResult(
    val title: String,
    val specialty: CapSpecialty?,
    val correctionMode: CorrectionMode,
    val isOfficialExam: Boolean,
    val items: List<ExamQuestionItem>,
    val answers: Map<String, Int>,
    val scoredCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val blankCount: Int,
    val commonCount: Int,
    val specialtyCount: Int,
    val score: Double,
    val maxScore: Double,
    val passThreshold: Double,
    val passed: Boolean,
    val elapsedSeconds: Long,
    val breakdown: List<ObjectiveBreakdown>
) {
    val wrongQuestionIds: List<String>
        get() = items.mapNotNull { item ->
            val selected = answers[item.question.id]
            if (selected != null && selected != item.question.correctIndex) item.question.id else null
        }

    val blankQuestionIds: List<String>
        get() = items.mapNotNull { item ->
            if (!answers.containsKey(item.question.id)) item.question.id else null
        }
}

object CapScoreCalculator {
    const val OFFICIAL_TOTAL_COUNT = 100
    const val OFFICIAL_COMMON_COUNT = 75
    const val OFFICIAL_SPECIALTY_COUNT = 25
    const val EXPANSION_COUNT = 25
    const val POINTS_CORRECT = 1.0
    const val PENALTY_WRONG = 0.5
    const val OFFICIAL_PASS_SCORE = 50.0

    /**
     * Computes official Spanish CAP score:
     * +1.0 per correct, -0.5 per wrong, 0.0 per unanswered.
     * Pass threshold is 50% (50.0 / 100 for complete exam, 12.5 / 25 for expansion).
     */
    fun evaluate(session: ExamSession): ExamResult {
        var correct = 0
        var wrong = 0
        var blank = 0
        var commonCount = 0
        var specialtyCount = 0

        session.items.forEach { item ->
            if (item.question.section == "COMUN") {
                commonCount++
            } else if (item.question.section == "MERCANCIAS" || item.question.section == "VIAJEROS") {
                specialtyCount++
            }

            when (val selected = session.answers[item.question.id]) {
                null -> blank++
                item.question.correctIndex -> correct++
                else -> wrong++
            }
        }

        val rawScore = (correct * POINTS_CORRECT) - (wrong * PENALTY_WRONG)
        val roundedScore = (rawScore * 10.0).roundToInt() / 10.0
        val maxScore = session.items.size.toDouble()
        val passThreshold = if (session.isOfficialExam) OFFICIAL_PASS_SCORE else maxScore * 0.5
        val passed = roundedScore >= passThreshold

        val breakdown = session.items
            .groupBy { it.question.objective }
            .map { (code, groupItems) ->
                var c = 0
                var w = 0
                var b = 0
                groupItems.forEach { item ->
                    when (val selected = session.answers[item.question.id]) {
                        null -> b++
                        item.question.correctIndex -> c++
                        else -> w++
                    }
                }
                ObjectiveBreakdown(
                    objectiveCode = code,
                    categoryLabel = groupItems.first().question.category,
                    total = groupItems.size,
                    correct = c,
                    wrong = w,
                    blank = b
                )
            }
            .sortedBy { it.objectiveCode }

        return ExamResult(
            title = session.title,
            specialty = session.specialty,
            correctionMode = session.correctionMode,
            isOfficialExam = session.isOfficialExam,
            items = session.items,
            answers = session.answers,
            scoredCount = session.items.size,
            correctCount = correct,
            wrongCount = wrong,
            blankCount = blank,
            commonCount = commonCount,
            specialtyCount = specialtyCount,
            score = roundedScore,
            maxScore = maxScore,
            passThreshold = passThreshold,
            passed = passed,
            elapsedSeconds = session.elapsedSeconds,
            breakdown = breakdown
        )
    }

    fun formatScore(score: Double): String {
        return if (score % 1.0 == 0.0) {
            score.toInt().toString()
        } else {
            val tenths = ((score * 10.0).roundToInt() / 10.0)
            tenths.toString().replace('.', ',')
        }
    }

    fun formatDuration(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    fun formatCount(value: Int): String {
        val s = value.toString()
        return if (s.length > 3) {
            s.reversed().chunked(3).joinToString(".").reversed()
        } else {
            s
        }
    }
}

object CapExamBuilder {

    /**
     * Picks exactly [totalNeeded] distinct questions from [pool], guaranteeing
     * at least one question from every official objective present in [pool].
     */
    private fun pickWithObjectiveCoverage(
        pool: List<CapQuestion>,
        totalNeeded: Int,
        shuffle: Boolean
    ): List<CapQuestion> {
        val byObjective = pool.groupBy { it.objective }
        val selected = ArrayList<CapQuestion>(totalNeeded)
        val selectedIds = HashSet<String>(totalNeeded)

        val objectiveKeys = byObjective.keys.let {
            if (shuffle) it.shuffled() else it.sorted()
        }
        for (objKey in objectiveKeys) {
            if (selected.size >= totalNeeded) break
            val group = byObjective[objKey].orEmpty()
            if (group.isEmpty()) continue
            val picked = if (shuffle) group.random() else group.first()
            if (selectedIds.add(picked.id)) {
                selected.add(picked)
            }
        }

        if (selected.size < totalNeeded) {
            val remaining = pool.filter { it.id !in selectedIds }.let {
                if (shuffle) it.shuffled() else it
            }
            selected.addAll(remaining.take(totalNeeded - selected.size))
        }

        return selected
    }

    /**
     * Builds an official-format 100-question exam using ONLY mandatory questions:
     * - 75 questions from Sección 1ª (Común), with >= 1 from every common objective (1.1..3.6)
     * - 25 questions from Sección 2ª (Mercancías) or Sección 3ª (Viajeros),
     *   with >= 1 from every specialty objective (1.4, 2.2, 3.7 or 1.5, 1.6, 2.3, 3.8)
     */
    fun buildOfficial100(
        bank: List<CapQuestion>,
        specialty: CapSpecialty,
        correctionMode: CorrectionMode,
        shuffle: Boolean = true,
        sessionId: String
    ): ExamSession {
        val specialtyKey = if (specialty == CapSpecialty.MERCANCIAS) "MERCANCIAS" else "VIAJEROS"
        val commonPool = bank.filter { it.section == "COMUN" && it.isMandatory }
        val specialtyPool = bank.filter { it.section == specialtyKey && it.isMandatory }

        val mainCommon = pickWithObjectiveCoverage(
            pool = commonPool,
            totalNeeded = CapScoreCalculator.OFFICIAL_COMMON_COUNT,
            shuffle = shuffle
        )
        val mainSpecialty = pickWithObjectiveCoverage(
            pool = specialtyPool,
            totalNeeded = CapScoreCalculator.OFFICIAL_SPECIALTY_COUNT,
            shuffle = shuffle
        )

        val combined = (mainCommon + mainSpecialty).let {
            if (shuffle) it.shuffled() else it
        }

        return ExamSession(
            id = sessionId,
            title = "Examen CAP · ${specialty.shortLabel}",
            specialty = specialty,
            correctionMode = correctionMode,
            isOfficialExam = true,
            items = combined.mapIndexed { idx, q -> ExamQuestionItem(index = idx, question = q) }
        )
    }

    /**
     * Official 25-question expansion exam (Mercancías <-> Viajeros),
     * guaranteeing at least 1 question from every objective of that specialty.
     */
    fun buildExpansion25(
        bank: List<CapQuestion>,
        specialty: CapSpecialty,
        correctionMode: CorrectionMode,
        shuffle: Boolean = true,
        sessionId: String
    ): ExamSession {
        val specialtyKey = if (specialty == CapSpecialty.MERCANCIAS) "MERCANCIAS" else "VIAJEROS"
        val specialtyPool = bank.filter { it.section == specialtyKey && it.isMandatory }
        val picked = pickWithObjectiveCoverage(
            pool = specialtyPool,
            totalNeeded = CapScoreCalculator.EXPANSION_COUNT,
            shuffle = shuffle
        ).let { if (shuffle) it.shuffled() else it }

        return ExamSession(
            id = sessionId,
            title = "Ampliación (25) · ${specialty.shortLabel}",
            specialty = specialty,
            correctionMode = correctionMode,
            isOfficialExam = false,
            items = picked.mapIndexed { idx, q -> ExamQuestionItem(index = idx, question = q) },
            timeLimitSeconds = 30L * 60L
        )
    }

    fun buildQuickDrill(
        bank: List<CapQuestion>,
        specialty: CapSpecialty,
        correctionMode: CorrectionMode,
        count: Int = 20,
        sessionId: String
    ): ExamSession {
        val specialtyKey = if (specialty == CapSpecialty.MERCANCIAS) "MERCANCIAS" else "VIAJEROS"
        val pool = bank.filter { it.isMandatory && (it.section == "COMUN" || it.section == specialtyKey) }
            .shuffled()
            .take(count)

        return ExamSession(
            id = sessionId,
            title = "Test exprés (${pool.size}) · ${specialty.shortLabel}",
            specialty = specialty,
            correctionMode = correctionMode,
            isOfficialExam = false,
            items = pool.mapIndexed { idx, q -> ExamQuestionItem(index = idx, question = q) }
        )
    }

    fun buildByObjective(
        bank: List<CapQuestion>,
        objectiveCode: String,
        objectiveTitle: String,
        correctionMode: CorrectionMode,
        limit: Int? = null,
        sessionId: String
    ): ExamSession {
        val fullPool = bank.filter { it.objective == objectiveCode }.shuffled()
        val selected = if (limit != null && limit > 0) fullPool.take(limit) else fullPool
        return ExamSession(
            id = sessionId,
            title = "Obj. $objectiveCode (${selected.size}) · $objectiveTitle",
            specialty = null,
            correctionMode = correctionMode,
            isOfficialExam = false,
            items = selected.mapIndexed { idx, q -> ExamQuestionItem(index = idx, question = q) }
        )
    }

    fun buildCustomSubset(
        title: String,
        questions: List<CapQuestion>,
        correctionMode: CorrectionMode,
        sessionId: String
    ): ExamSession {
        return ExamSession(
            id = sessionId,
            title = title,
            specialty = null,
            correctionMode = correctionMode,
            isOfficialExam = false,
            items = questions.shuffled().mapIndexed { idx, q ->
                ExamQuestionItem(index = idx, question = q)
            }
        )
    }

    fun objectiveSummaries(bank: List<CapQuestion>): List<CapObjectiveInfo> {
        val counts = bank.groupingBy { it.objective }.eachCount()
        val catalog = listOf(
            // Sección 1ª · Común (Obligatoria)
            Triple("1.1", "Cadena cinemática", CapSection.COMUN),
            Triple("1.2", "Dispositivos de seguridad", CapSection.COMUN),
            Triple("1.3", "Optimizar consumo de carburante", CapSection.COMUN),
            Triple("1.3 bis", "Anticipar y evaluar riesgos del tráfico", CapSection.COMUN),
            Triple("2.1", "Entorno social y reglamentación", CapSection.COMUN),
            Triple("3.1", "Riesgos y accidentes de trabajo", CapSection.COMUN),
            Triple("3.2", "Delincuencia y tráfico clandestino", CapSection.COMUN),
            Triple("3.3", "Riesgos físicos y ergonomía", CapSection.COMUN),
            Triple("3.4", "Aptitud física y mental", CapSection.COMUN),
            Triple("3.5", "Situaciones de emergencia", CapSection.COMUN),
            Triple("3.6", "Imagen de marca y entorno económico", CapSection.COMUN),
            // Sección 2ª · Mercancías (Obligatoria)
            Triple("1.4", "Carga, estiba y seguridad", CapSection.MERCANCIAS),
            Triple("2.2", "Reglamentación de mercancías", CapSection.MERCANCIAS),
            Triple("3.7", "Entorno económico de mercancías", CapSection.MERCANCIAS),
            // Sección 3ª · Viajeros (Obligatoria)
            Triple("1.5", "Seguridad y confort", CapSection.VIAJEROS),
            Triple("1.6", "Carga y equipaje", CapSection.VIAJEROS),
            Triple("2.3", "Reglamentación de viajeros", CapSection.VIAJEROS),
            Triple("3.8", "Entorno económico de viajeros", CapSection.VIAJEROS),
            // Sección 4ª · Complementaria Mercancías
            Triple("M1", "Bloque complementario M1", CapSection.COMP_MERCANCIAS),
            Triple("M2", "Bloque complementario M2", CapSection.COMP_MERCANCIAS),
            Triple("M3", "Bloque complementario M3", CapSection.COMP_MERCANCIAS),
            Triple("M4", "Bloque complementario M4", CapSection.COMP_MERCANCIAS),
            Triple("M5", "Bloque complementario M5", CapSection.COMP_MERCANCIAS),
            Triple("M6", "Bloque complementario M6", CapSection.COMP_MERCANCIAS),
            Triple("M9", "Bloque complementario M9", CapSection.COMP_MERCANCIAS),
            // Secciones 4ª y 5ª · Complementaria Común
            Triple("M7V4", "Bloque común M7 / V4", CapSection.COMP_COMUN),
            Triple("M8V5", "Bloque común M8 / V5", CapSection.COMP_COMUN),
            // Sección 5ª · Complementaria Viajeros
            Triple("V1", "Bloque complementario V1", CapSection.COMP_VIAJEROS),
            Triple("V2", "Bloque complementario V2", CapSection.COMP_VIAJEROS),
            Triple("V3", "Bloque complementario V3", CapSection.COMP_VIAJEROS),
            Triple("V6", "Bloque complementario V6", CapSection.COMP_VIAJEROS),
            Triple("V7", "Bloque complementario V7", CapSection.COMP_VIAJEROS),
            Triple("V8", "Bloque complementario V8", CapSection.COMP_VIAJEROS)
        )
        return catalog.mapNotNull { (code, title, section) ->
            val count = counts[code] ?: 0
            if (count > 0) CapObjectiveInfo(code, title, section, count) else null
        }
    }
}

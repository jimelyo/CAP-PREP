package com.example

import com.example.domain.CapExamBuilder
import com.example.domain.CapQuestion
import com.example.domain.CapScoreCalculator
import com.example.domain.CapSpecialty
import com.example.domain.CorrectionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapExamBuilderTest {

    private val commonObjectives = listOf(
        "1.1", "1.2", "1.3", "1.3 bis", "2.1",
        "3.1", "3.2", "3.3", "3.4", "3.5", "3.6"
    )
    private val goodsObjectives = listOf("1.4", "2.2", "3.7")
    private val passengerObjectives = listOf("1.5", "1.6", "2.3", "3.8")

    private fun buildSyntheticBank(): List<CapQuestion> {
        val list = mutableListOf<CapQuestion>()
        var cod = 1
        fun addGroup(section: String, objectives: List<String>, perObj: Int, mandatory: Boolean = true) {
            objectives.forEach { obj ->
                repeat(perObj) {
                    list += CapQuestion(
                        id = "${section}_${obj}_$cod",
                        cod = cod++,
                        section = section,
                        objective = obj,
                        category = "Cat $obj",
                        question = "Pregunta $cod",
                        options = listOf("A", "B", "C", "D"),
                        correctIndex = 0,
                        explanation = "Norma",
                        reference = "Ref",
                        isMandatory = mandatory
                    )
                }
            }
        }
        addGroup("COMUN", commonObjectives, 15, mandatory = true)
        addGroup("MERCANCIAS", goodsObjectives, 15, mandatory = true)
        addGroup("VIAJEROS", passengerObjectives, 15, mandatory = true)
        addGroup("COMP_MERCANCIAS", listOf("M1", "M2"), 10, mandatory = false)
        return list
    }

    @Test
    fun official100Goods_hasExact75CommonAnd25Goods_andCoversEveryObjective() {
        val bank = buildSyntheticBank()
        repeat(10) {
            val session = CapExamBuilder.buildOfficial100(
                bank = bank,
                specialty = CapSpecialty.MERCANCIAS,
                correctionMode = CorrectionMode.DEFERRED,
                shuffle = true,
                sessionId = "test-$it"
            )
            assertEquals(100, session.items.size)
            assertEquals(100, session.items.map { item -> item.question.id }.toSet().size)
            assertTrue(session.items.all { item -> item.question.isMandatory })
            assertEquals(75, session.items.count { item -> item.question.section == "COMUN" })
            assertEquals(25, session.items.count { item -> item.question.section == "MERCANCIAS" })

            val presentObjectives = session.items.map { item -> item.question.objective }.toSet()
            assertTrue(presentObjectives.containsAll(commonObjectives))
            assertTrue(presentObjectives.containsAll(goodsObjectives))
        }
    }

    @Test
    fun official100Passengers_hasExact75CommonAnd25Passengers_andCoversEveryObjective() {
        val bank = buildSyntheticBank()
        val session = CapExamBuilder.buildOfficial100(
            bank = bank,
            specialty = CapSpecialty.VIAJEROS,
            correctionMode = CorrectionMode.IMMEDIATE,
            shuffle = true,
            sessionId = "test-viajeros"
        )
        assertEquals(100, session.items.size)
        assertEquals(75, session.items.count { it.question.section == "COMUN" })
        assertEquals(25, session.items.count { it.question.section == "VIAJEROS" })
        val presentObjectives = session.items.map { it.question.objective }.toSet()
        assertTrue(presentObjectives.containsAll(commonObjectives))
        assertTrue(presentObjectives.containsAll(passengerObjectives))
    }

    @Test
    fun expansion25_usesOnlyTargetSpecialty_andCoversEveryObjective() {
        val bank = buildSyntheticBank()
        val goods = CapExamBuilder.buildExpansion25(bank, CapSpecialty.MERCANCIAS, CorrectionMode.DEFERRED, sessionId = "exp-m")
        assertEquals(25, goods.items.size)
        assertTrue(goods.items.all { it.question.section == "MERCANCIAS" })
        assertTrue(goods.items.map { it.question.objective }.toSet().containsAll(goodsObjectives))

        val pax = CapExamBuilder.buildExpansion25(bank, CapSpecialty.VIAJEROS, CorrectionMode.DEFERRED, sessionId = "exp-v")
        assertEquals(25, pax.items.size)
        assertTrue(pax.items.all { it.question.section == "VIAJEROS" })
        assertTrue(pax.items.map { it.question.objective }.toSet().containsAll(passengerObjectives))
    }

    @Test
    fun scoring_appliesOfficialRulesFor100And25() {
        val bank = buildSyntheticBank()
        val session100 = CapExamBuilder.buildOfficial100(bank, CapSpecialty.MERCANCIAS, CorrectionMode.DEFERRED, false, "s100")
        val answers100 = buildMap {
            session100.items.take(55).forEach { put(it.question.id, 0) } // +55
            session100.items.drop(55).take(10).forEach { put(it.question.id, 1) } // -5
            // remaining 35 blank -> 0
        }
        val result100 = CapScoreCalculator.evaluate(session100.copy(answers = answers100))
        assertEquals(50.0, result100.score, 0.001)
        assertTrue(result100.passed)
        assertEquals(75, result100.commonCount)
        assertEquals(25, result100.specialtyCount)

        val session25 = CapExamBuilder.buildExpansion25(bank, CapSpecialty.VIAJEROS, CorrectionMode.DEFERRED, false, "s25")
        val answers25 = buildMap {
            session25.items.take(14).forEach { put(it.question.id, 0) } // +14
            session25.items.drop(14).take(4).forEach { put(it.question.id, 1) } // -2
        }
        val result25 = CapScoreCalculator.evaluate(session25.copy(answers = answers25))
        assertEquals(12.0, result25.score, 0.001)
        assertFalse(result25.passed)
        assertEquals(12.5, result25.passThreshold, 0.001)
    }
}

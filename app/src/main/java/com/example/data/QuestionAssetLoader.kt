package com.example.data

import android.content.Context
import android.util.JsonReader
import com.example.domain.CapQuestion
import java.io.InputStreamReader

/**
 * Streaming loader for the full official March 2026 CAP bank (8,655 questions).
 * Uses Android's built-in JsonReader to minimize peak memory usage and keep startup fast.
 */
class QuestionAssetLoader(private val context: Context) {

    fun loadQuestions(): List<CapQuestion> {
        val result = ArrayList<CapQuestion>(8700)
        context.assets.open("cap_questions.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    result.add(readQuestion(reader))
                }
                reader.endArray()
            }
        }
        return result
    }

    private fun readQuestion(reader: JsonReader): CapQuestion {
        var id = ""
        var cod = 0
        var section = "COMUN"
        var objective = ""
        var category = ""
        var question = ""
        val options = ArrayList<String>(4)
        var correctIndex = 0
        var explanation = ""
        var reference = ""
        var isMandatory = true
        var isReserve = false

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextString()
                "cod" -> cod = reader.nextInt()
                "section" -> section = reader.nextString()
                "objective" -> objective = reader.nextString()
                "category" -> category = reader.nextString()
                "question" -> question = reader.nextString()
                "options" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        options.add(reader.nextString())
                    }
                    reader.endArray()
                }
                "correctIndex" -> correctIndex = reader.nextInt()
                "explanation" -> explanation = reader.nextString()
                "reference" -> reference = reader.nextString()
                "isMandatory" -> isMandatory = reader.nextBoolean()
                "isReserve" -> isReserve = reader.nextBoolean()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return CapQuestion(
            id = id,
            cod = cod,
            section = section,
            objective = objective,
            category = category,
            question = question,
            options = options,
            correctIndex = correctIndex,
            explanation = explanation,
            reference = reference,
            isMandatory = isMandatory,
            isReserve = isReserve
        )
    }
}

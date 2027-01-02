package com.nerpy.dsa.data

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class InterviewMcq(
    val id: String,
    val number: Int,
    val category: String,
    val question: String,
    val options: Map<String, String>,
    @SerialName("correct_option") val correctOption: String,
    val explanation: String? = null
) {
    fun optionText(letter: String): String = options[letter].orEmpty()
    val orderedOptions: List<Pair<String, String>>
        get() = listOf("A", "B", "C", "D").mapNotNull { key ->
            options[key]?.let { key to it }
        }
}

/**
 * Fully offline repository reading the extracted 1,000-MCQ question bank
 * from app/src/main/assets/interview_mcqs.json.
 */
class InterviewChallengeRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var cached: List<InterviewMcq>? = null

    fun getAllQuestions(): List<InterviewMcq> {
        cached?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open("interview_mcqs.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<InterviewMcq>>(raw)
        }.getOrDefault(emptyList())
        cached = loaded
        return loaded
    }

    fun getQuestionById(id: String): InterviewMcq? =
        getAllQuestions().firstOrNull { it.id == id }
}

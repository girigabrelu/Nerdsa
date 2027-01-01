package com.nerpy.dsa.data

import android.content.Context
import kotlinx.serialization.json.Json

class PatternRepository(private val context: Context) {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private var cachedIndex: List<PatternIndexItem>? = null
    private val cachedPatterns = mutableMapOf<String, PatternDetail>()

    fun getPatternIndex(): List<PatternIndexItem> {
        cachedIndex?.let { return it }
        val raw = context.assets.open("patterns/index.json").bufferedReader().use { it.readText() }
        val items = json.decodeFromString<List<PatternIndexItem>>(raw)
        cachedIndex = items
        return items
    }

    fun getPattern(patternId: String): PatternDetail? {
        cachedPatterns[patternId]?.let { return it }
        val entry = getPatternIndex().find { it.id == patternId } ?: return null
        return runCatching {
            val raw = context.assets.open("patterns/${entry.file}").bufferedReader().use { it.readText() }
            val detail = json.decodeFromString<PatternDetail>(raw)
            cachedPatterns[patternId] = detail
            detail
        }.getOrNull()
    }

    fun getProblem(problemId: String): Pair<PatternDetail, ProblemItem>? {
        for (entry in getPatternIndex()) {
            val pattern = getPattern(entry.id) ?: continue
            val problem = pattern.problems.find { it.id == problemId }
            if (problem != null) return pattern to problem
        }
        return null
    }

    fun getFirstProblem(): Pair<PatternDetail, ProblemItem>? {
        for (entry in getPatternIndex()) {
            val pattern = getPattern(entry.id) ?: continue
            val first = pattern.problems.firstOrNull()
            if (first != null) return pattern to first
        }
        return null
    }

    fun getTotalProblemCount(): Int {
        return getPatternIndex().sumOf { getPattern(it.id)?.problems?.size ?: it.problemCount }
    }

    fun getProblemIdsByPattern(): Map<String, List<String>> {
        return getPatternIndex().associate { entry ->
            entry.id to (getPattern(entry.id)?.problems?.map { it.id } ?: emptyList())
        }
    }

    fun encodeProblemSpec(problem: ProblemItem): String {
        return json.encodeToString(ProblemItem.serializer(), problem)
    }
}

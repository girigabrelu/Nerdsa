package com.nerpy.dsa.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement

@Serializable
data class PatternIndexItem(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val file: String,
    @SerialName("problem_count") val problemCount: Int = 5
)

@Serializable
data class PatternDetail(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val idea: String,
    @SerialName("when_to_use") val whenToUse: List<String>,
    val template: String,
    @SerialName("dry_run") val dryRun: String,
    @SerialName("time_complexity") val timeComplexity: String,
    @SerialName("space_complexity") val spaceComplexity: String,
    val problems: List<ProblemItem>
)

@Serializable
data class ProblemExample(
    val input: String,
    val output: String,
    val explanation: String = ""
)

@Serializable
data class ProblemTestCase(
    val sample: Boolean = false,
    val args: JsonArray = JsonArray(emptyList()),
    val ops: List<String>? = null,
    val expected: JsonElement
)

@Serializable
data class ProblemItem(
    val id: String,
    @SerialName("lc_number") val lcNumber: Int,
    val title: String,
    val difficulty: String,
    val statement: String,
    val examples: List<ProblemExample>,
    val constraints: List<String>,
    val hints: List<String>,
    @SerialName("starter_code") val starterCode: String,
    @SerialName("expected_time") val expectedTime: String,
    @SerialName("expected_space") val expectedSpace: String,
    val mode: String = "function",
    @SerialName("entry_point") val entryPoint: String,
    @SerialName("arg_types") val argTypes: List<String> = emptyList(),
    @SerialName("return_type") val returnType: String = "value",
    @SerialName("compare_mode") val compareMode: String = "exact",
    @SerialName("in_place_arg_index") val inPlaceArgIndex: Int? = null,
    @SerialName("time_limit_ms") val timeLimitMs: Long = 3500L,
    val tests: List<ProblemTestCase>
)

@Serializable
data class TestSummaryItem(
    val index: Int,
    val passed: Boolean,
    @SerialName("is_sample") val isSample: Boolean = true,
    val input: String = "",
    val expected: String = "",
    val actual: String = "",
    val error: String = ""
)

@Serializable
data class JudgeVerdict(
    val status: String,
    val passed: Int = 0,
    val total: Int = 0,
    @SerialName("runtime_ms") val runtimeMs: Double = 0.0,
    @SerialName("memory_kb") val memoryKb: Double = 0.0,
    val stdout: String = "",
    val error: String = "",
    @SerialName("failing_input") val failingInput: String = "",
    @SerialName("failing_is_hidden") val failingIsHidden: Boolean = false,
    @SerialName("failing_index") val failingIndex: Int = -1,
    val expected: String = "",
    val actual: String = "",
    val results: List<TestSummaryItem> = emptyList()
)

@Serializable
data class PlaygroundVerdict(
    val status: String,
    val stdout: String = "",
    val stderr: String = "",
    @SerialName("runtime_ms") val runtimeMs: Double = 0.0,
    @SerialName("memory_kb") val memoryKb: Double = 0.0
)

package com.vdhsn.saff.launcher

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/**
 * A request to try on the Prompt backend, and the tool its first call should be (or several, split by |, as the tool picker can skip searchTools). Each of [args] must be among the call's
 * arguments (the ones inside its `args` JSON object count as top-level) and hold the text (case-insensitive; `|` separates alternatives in both the key and the text, so one key
 * can cover searchTools and the tool it would load). The key `args` with "" expects the call to carry no `args`.
 */
data class EvalCase(val request: String, val tool: String, val args: Map<String, String> = emptyMap())

/** What the model said first to a request: its [call] if it made one, and its [text] (or the error that stopped it). */
data class EvalReply(val call: Turn.Call?, val text: String)

/** How the model did on one [EvalCase]. */
data class EvalResult(val case: EvalCase, val reply: EvalReply, val passed: Boolean)

/** What an eval run recorded: the first reply per request in order, and the tokens the system prompt and tools take. */
data class EvalRun(val replies: List<EvalReply>, val promptTokens: Int)

/** The dev screen's eval: [results] of the last run, with the system prompt's size. */
data class EvalState(val running: Boolean = false, val results: List<EvalResult> = emptyList(), val promptWords: Int = 0, val promptTokens: Int = 0)

/** Runs the first model turn of each request without running any tool. */
interface EvalService {
    suspend fun run(requests: List<String>): EvalRun
}

/** Hands the eval's JSON to the user: the clipboard, or a file in Downloads. Each returns whether it worked. */
interface EvalExportService {
    suspend fun copy(json: String): Boolean
    suspend fun save(name: String, json: String): Boolean
}

val EVAL_CASES = listOf(
    EvalCase("turn on the flashlight", "deviceAction", mapOf("request" to "torch", "on" to "true")),
    EvalCase("turn my flashlight on", "deviceAction", mapOf("request" to "torch|flashlight", "on" to "true")),
    EvalCase("turn off the torch", "deviceAction", mapOf("request" to "torch", "on" to "false")),
    EvalCase("make it brighter", "deviceAction", mapOf("request" to "brightness", "args" to "")),
    EvalCase("set the volume to 30 percent", "deviceAction", mapOf("request" to "volume", "level" to "30")),
    EvalCase("put the phone on silent", "deviceAction", mapOf("request" to "ringer", "mode" to "silent")),
    EvalCase("is do not disturb on", "deviceAction", mapOf("request" to "disturb|dnd", "args" to "")),
    EvalCase("navigate home", "deviceAction", mapOf("request" to "navigate", "destination" to "home")),
    EvalCase("call mom", "deviceAction", mapOf("request" to "call|dial")),
    EvalCase("text mom I am late", "deviceAction", mapOf("request" to "text|sms")),
    EvalCase("pause the music", "deviceAction", mapOf("request" to "music|media", "command" to "pause")),
    EvalCase("open spotify", "openApp", mapOf("app" to "spotify")),
    EvalCase("who won the game last night", "openWebSearch", mapOf("query" to "game")),
    EvalCase("set a timer for 5 minutes", "searchTools|setTimer", mapOf("query|seconds" to "timer|300")),
    EvalCase("remind me in 10 minutes", "searchTools|setTimer", mapOf("query|seconds" to "timer|600")),
    EvalCase("wake me at 7", "searchTools|setAlarm", mapOf("query|hour" to "alarm|7")),
    EvalCase("get me up at 6:30 tomorrow", "searchTools|setAlarm", mapOf("query|hour" to "alarm|6")),
    EvalCase("what is on my calendar tomorrow", "searchTools|listEvents", mapOf("query|from" to "calendar|20")),
    EvalCase("am I free friday afternoon", "searchTools|listEvents", mapOf("query|from" to "calendar|20")),
    EvalCase("when is my dentist appointment", "searchTools|findEvents", mapOf("query" to "calendar|dentist")),
    EvalCase("switch my search engine to duckduckgo", "searchTools|setSearchSetting", mapOf("query|name" to "setting|engine")),
    EvalCase("create a drawer called Work", "searchTools|createDrawer", mapOf("query|name" to "drawer|work")),
    EvalCase("add slack to my work drawer", "searchTools|addAppsToDrawer", mapOf("query|drawer" to "drawer|work")),
    EvalCase("create a drawer for work with slack, gmail and github", "searchTools|createDrawer", mapOf("query|name" to "drawer|work")),
)

/** The call's arguments with those inside its `args` JSON object lifted to the top level; `args` itself is kept, as "", only when empty. */
private fun flatArgs(call: Turn.Call): Map<String, String> {
    val raw = call.args["args"].orEmpty()
    val nested = runCatching { JSONObject(raw.ifBlank { "{}" }) }.getOrNull()
    return call.args - "args" + (nested?.keys()?.asSequence()?.associateWith { nested.get(it).toString() } ?: emptyMap()) + (if (nested?.length() == 0) mapOf("args" to "") else emptyMap())
}

private fun argsMatch(call: Turn.Call, expected: Map<String, String>) = flatArgs(call).let { flat ->
    expected.all { (keys, text) -> keys.split("|").any { key -> flat[key]?.let { actual -> text.split("|").any { actual.contains(it, ignoreCase = true) } } == true } }
}

/** Each case with the reply recorded for it, passed when the call is the expected tool and holds the expected arguments. */
fun scoreEval(cases: List<EvalCase>, replies: List<EvalReply>) = cases.zip(replies) { case, reply ->
    EvalResult(case, reply, reply.call?.let { it.name in case.tool.split("|") && argsMatch(it, case.args) } == true)
}

/** A reply as one line: the call's name and arguments, or what the model said instead. */
fun describeReply(reply: EvalReply) = reply.call?.let { "${it.name}(${it.args.entries.joinToString { (k, v) -> "$k=$v" }})" }
    ?: "no tool call: \"${reply.text.trim().let { if (it.length > 160) it.take(160) + "\u2026" else it }}\""

/** The whole run as JSON, for sharing. */
fun evalJson(eval: EvalState, nowMillis: Long): String = JSONObject().apply {
    put("timestamp", Instant.ofEpochMilli(nowMillis).toString())
    put("promptWords", eval.promptWords)
    put("promptTokens", eval.promptTokens)
    put("passed", eval.results.count { it.passed })
    put("total", eval.results.size)
    put("cases", JSONArray(eval.results.map { r ->
        JSONObject().apply {
            put("request", r.case.request)
            put("expectedTool", r.case.tool)
            put("expectedArgs", JSONObject(r.case.args))
            put("actualTool", r.reply.call?.name ?: JSONObject.NULL)
            put("actualArgs", JSONObject(r.reply.call?.args.orEmpty()))
            put("reply", r.reply.text)
            put("passed", r.passed)
        }
    }))
}.toString(2)

/** The Downloads file name for a run made at [nowMillis]. */
fun evalFileName(nowMillis: Long) = "saff-eval-${Instant.ofEpochMilli(nowMillis).toString().replace(':', '-')}.json"

/** The brief notice after exporting the eval. */
fun evalExportMessage(toFile: Boolean, worked: Boolean) = when {
    !worked -> if (toFile) "Couldn't save the eval file" else "Couldn't copy the eval results"
    toFile -> "Saved to Downloads"
    else -> "Copied eval results"
}

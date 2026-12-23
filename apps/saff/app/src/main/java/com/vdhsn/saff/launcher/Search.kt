package com.vdhsn.saff.launcher

import java.net.URLEncoder
import kotlin.math.pow

/** Keep the setSearchSetting KDoc in AssistantTools in step with these. */
enum class SearchTab { All, Apps, Actions, Assistant }

/** The tabs to show; the assistant's only when it is [assistantAvailable]. */
fun visibleTabs(assistantAvailable: Boolean) = SearchTab.entries.filter { it != SearchTab.Assistant || assistantAvailable }

/** Web search engines; [url] holds %s where the query goes. Keep the setSearchSetting KDoc in AssistantTools in step with these (Custom excluded). */
enum class WebEngine(val label: String, val url: String) {
    Google("Google", "https://www.google.com/search?q=%s"),
    DuckDuckGo("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    Bing("Bing", "https://www.bing.com/search?q=%s"),
    Brave("Brave", "https://search.brave.com/search?q=%s"),
    Perplexity("Perplexity", "https://www.perplexity.ai/search?q=%s"),
    Custom("Custom", ""),
}

/** Which assistant tools ask first: every change, only destructive ones, or none. */
enum class AssistantApproval(val short: String, val label: String) { All("Always", "Ask before every change"), Destructive("Deleting", "Ask before deleting or renaming"), Never("Never", "Never ask (YOLO)") }

/** When opening search starts a new chat instead of resuming the last one: [timeoutMillis] after its last message; Never always does. */
enum class ChatResume(val short: String, val label: String, val timeoutMillis: Long?) {
    Always("Keep", "Always continue the last chat", null), After30s("30s", "Start a new chat after 30 seconds away", 30_000), After1m("1m", "Start a new chat after 1 minute away", 60_000),
    After5m("5m", "Start a new chat after 5 minutes away", 300_000), Never("Never", "Always start a new chat", null)
}

/** How many saved chats to keep; [max] null keeps all. */
enum class HistoryLimit(val label: String, val max: Int?) { None("0", 0), Thirty("30", 30), Hundred("100", 100), All("All", null) }

/** The newest [limit] of [chats], which are newest first, whose title has [query] in it. */
fun visibleHistory(chats: List<ChatSummary>, limit: HistoryLimit, query: String = "") =
    (limit.max?.let { chats.take(it) } ?: chats).filter { it.title.contains(query.trim(), ignoreCase = true) }

/** What the user chose on the Search settings page. */
data class SearchSettings(
    val engine: WebEngine = WebEngine.Google,
    val customUrl: String = "",
    val apps: Boolean = true,
    val actions: Boolean = true,
    val web: Boolean = true,
    val defaultTab: SearchTab = SearchTab.All,
    /** How fast launches stop counting toward an app's rank. */
    val halfLife: HalfLife = HalfLife.Week,
    /** Home's hot bar shows the most used apps instead of the picked ones. */
    val hotBarMostUsed: Boolean = false,
    /** Columns: app results in a grid; Rows: one app per row. */
    val appLayout: DrawerLayout = DrawerLayout.COLUMNS,
    /** Which assistant tools ask the user first. */
    val assistantApproval: AssistantApproval = AssistantApproval.Destructive,
    /** The user's own instructions for the assistant, added to its system prompt. */
    val assistantPrompt: String = "",
    /** Shows diagnostics, such as why the assistant is unavailable. */
    val devMode: Boolean = false,
    /** Which Gemini Nano 4 model the assistant runs on. */
    val modelSpeed: ModelSpeed = ModelSpeed.Flash,
    /** How many saved chats to keep. */
    val historyLimit: HistoryLimit = HistoryLimit.Hundred,
    /** Saves only chats with at least two questions. */
    val multiTurnOnly: Boolean = false,
    /** Whether opening search resumes the last chat. */
    val chatResume: ChatResume = ChatResume.Always,
    /** The apps on home's hot bar, in order; at most [HOT_BAR_MAX]. */
    val hotBar: List<AppId> = emptyList(),
    /** Shows the hot bar's "+" and, while empty, its hint. */
    val hotBarAdd: Boolean = true,
    /** Focus the text field and show the keyboard when search is opened by a swipe, as a tap on the bar does. */
    val focusOnSwipe: Boolean = true,
    /** False once the model has refused a photo, which hides the attach button. */
    val imagesSupported: Boolean = true,
    /** The model version that refused photos; a different one later means the model was updated, so photos are tried again. */
    val imagesModel: String? = null,
    /** The calendars the assistant may read; null means every visible one. */
    val calendarIds: Set<Long>? = null,
    /** Which engine runs the assistant. */
    val assistantBackend: AssistantBackend = AssistantBackend.Prompt,
    /** Swiping down on home opens the assistant. */
    val swipeDownAssistant: Boolean = true,
    /** The first-run walkthrough was finished or skipped. */
    val walkthroughSeen: Boolean = false,
    /** The Prompt backend asks the Decisions API which tools a question needs and loads them before the model's first reply. */
    val toolPicker: Boolean = false,
)

/** Flash is quicker and lighter; Thinking is smarter, slower and uses more memory. */
enum class ModelSpeed { Flash, Thinking }

/** What runs the assistant: ML Kit's agent runner, or our own chat loop on the Prompt API, which can continue a saved chat. */
enum class AssistantBackend { Agent, Prompt }

/** The engine's URL with %s for the query; null when web results are off or a custom URL lacks %s. */
fun webTemplate(settings: SearchSettings) = (if (settings.engine == WebEngine.Custom) settings.customUrl else settings.engine.url).takeIf { settings.web && "%s" in it }

/** The web search for [query]; null when it is blank or [webTemplate] is null. */
fun webSearchUrl(settings: SearchSettings, query: String) =
    query.trim().takeIf { it.isNotEmpty() }?.let { q -> webTemplate(settings)?.replace("%s", URLEncoder.encode(q, "UTF-8")) }

/** How long it takes a launch to count half as much. */
enum class HalfLife(val label: String, val days: Long) { ThreeDays("3 days", 3), Week("7 days", 7), Month("30 days", 30) }

/** How many launch times are kept per app. */
const val LAUNCH_HISTORY = 100

/** How many search queries keep the app picked for them. */
private const val SEARCH_PICKS = 100

/** [picks], oldest first, with [id] as the app now picked for [query], keeping the latest [SEARCH_PICKS]; a blank query is not kept. */
fun withPick(picks: Map<String, AppId>, query: String, id: AppId): Map<String, AppId> {
    val needle = fold(query.trim())
    return if (needle.isEmpty()) picks else (picks - needle + (needle to id)).entries.toList().takeLast(SEARCH_PICKS).associate { it.key to it.value }
}

/** The usage score of an app launched at [times]: each launch counts 1, halved for every [halfLife] since. */
fun score(times: List<Long>, now: Long, halfLife: HalfLife) = times.sumOf { 0.5.pow((now - it).toDouble() / (halfLife.days * 86_400_000L)) }

/** [times] with a launch at [now] added, keeping the latest [LAUNCH_HISTORY]. */
fun launchedAt(times: List<Long>?, now: Long) = (times.orEmpty() + now).takeLast(LAUNCH_HISTORY)

/** Highest score first, then most recent launch; the sort is stable, so ties keep the A–Z order of the apps. */
private fun byUsage(recents: Map<AppId, List<Long>>, now: Long, halfLife: HalfLife) =
    compareByDescending<AppEntry> { recents[it.id]?.let { times -> score(times, now, halfLife) } ?: 0.0 }.thenByDescending { recents[it.id]?.lastOrNull() ?: 0L }

/** The launched [apps], most used first. */
fun mostUsed(apps: List<AppEntry>, recents: Map<AppId, List<Long>>, now: Long, halfLife: HalfLife) = apps.filter { it.id in recents }.sortedWith(byUsage(recents, now, halfLife))

/** The apps the hot bar shows: the most used when that is on and any are recorded, else the picked ones. */
fun hotBarApps(apps: List<AppEntry>, recents: Map<AppId, List<Long>>, now: Long, settings: SearchSettings) =
    (if (settings.hotBarMostUsed) mostUsed(apps, recents, now, settings.halfLife).take(HOT_BAR_MAX) else emptyList())
        .ifEmpty { settings.hotBar.mapNotNull { id -> apps.find { it.id == id } } }

/** Endings that make a dotted word a web address; others, such as "notes.txt", stay searches. */
private val topLevelDomains = setOf("com", "org", "net", "io", "dev", "app", "co", "ai", "edu", "gov", "me", "uk", "us", "ca", "au", "de", "fr", "nl", "es", "it", "jp", "in", "br")

private val webLink = Regex("(?i)https?://[^\\s/?#]+\\S*")
/** Host, optional port, then optional path, query or fragment; an "@" (an email) is not a host. */
private val address = Regex("([\\p{L}\\p{N}.-]+)(?::(\\d{1,5}))?(?:[/?#]\\S*)?")

/** The address [query] opens when it is a URL, adding https://, or http:// for local addresses and host:port; null when it is a search. */
fun urlOf(query: String): String? {
    val text = query.trim()
    if (webLink.matches(text)) return text
    val (host, port) = address.matchEntire(text)?.destructured ?: return null
    val labels = host.lowercase().split('.')
    if (labels.any { it.isEmpty() } || port.isNotEmpty() && port.toInt() !in 1..65535) return null
    val numeric = labels.all { label -> label.all(Char::isDigit) }
    val local = host.equals("localhost", ignoreCase = true) || numeric && labels.size == 4 && labels.all { it.length <= 3 && it.toInt() <= 255 }
    val domain = labels.size > 1 && (labels.last() in topLevelDomains || labels.first() == "www")
    return when {
        local -> "http://$text"
        domain -> "https://$text"
        // A host needs a letter, so a time such as 12:30 stays a search.
        port.isNotEmpty() && host.any(Char::isLetter) -> "http://$text"
        else -> null
    }
}

sealed interface SearchResult {
    /** Opens [url], which the query spells. */
    data class Url(val url: String) : SearchResult
    data class App(val app: AppEntry) : SearchResult
    data class Action(val action: SearchAction) : SearchResult
    data class Web(val query: String) : SearchResult
    data class Assistant(val query: String) : SearchResult
}

val nonWord = Regex("[^\\p{L}\\p{N}]+")

/** 0 exact, 1 prefix, 2 word start, 3 substring; null when [needle] is not in [text]. */
private fun matchRank(text: String, needle: String): Int? = foldedRank(fold(text), needle)

/** [matchRank] for text that is already folded. */
private fun foldedRank(folded: String, needle: String): Int? {
    return when {
        folded == needle -> 0
        folded.startsWith(needle) -> 1
        folded.split(nonWord).any { it.startsWith(needle) } -> 2
        needle in folded -> 3
        else -> null
    }
}

private const val SUGGESTIONS = 4

private val stopWords = setOf("to", "the", "a", "an", "my", "me", "of", "for")

/** The words of the folded [needle] that say something; all of it when none do. */
private fun queryWords(needle: String) = needle.split(nonWord).filter { it.isNotEmpty() && it !in stopWords }.ifEmpty { listOf(needle) }

private val spaces = Regex("\\s+")

/** The query starts [action]: its first meaningful word starts a word of the label or a keyword. */
private fun starts(needle: String, action: SearchAction) = queryWords(needle).first().let { word -> (listOf(action.label) + action.keywords).any { (matchRank(it, word) ?: 3) < 3 } }

/**
 * The [actions] whose label or keywords match any word of [query] (short stop words ignored), best first: more matched words, then the better [matchRank].
 * The returned rank is the best word's [matchRank].
 */
fun rankedActions(actions: List<SearchAction>, query: String): List<Pair<Int, SearchAction>> {
    val words = queryWords(fold(query.trim()))
    return actions.mapNotNull { action ->
        val ranks = words.mapNotNull { word -> (listOf(action.label) + action.keywords).mapNotNull { matchRank(it, word) }.minOrNull() }
        if (ranks.isEmpty()) null else Triple(action, ranks.size, ranks)
    }.sortedWith(compareBy({ -it.second }, { it.third.sum() })).map { it.third.min() to it.first }
}

/** How well [app], one of [filterApps]'s matches, matches [needle]: exact, prefix, word start, words or initials, substring, then package name. */
private fun appRank(app: AppEntry, needle: String): Int {
    val rank = foldedRank(app.folded, needle)
    return when {
        rank != null && rank < 3 -> rank
        app.wordsFit(needle) || app.initialsFit(needle) -> 3
        rank != null -> 4
        else -> 5
    }
}

/** A match: lower [rank] is better; among equals the app with the higher decayed [usage], then the more recent launch, comes first. */
private data class Hit(val rank: Int, val usage: Double, val launchedAt: Long, val result: SearchResult)

private val byRelevance = compareBy<Hit>({ it.rank }, { -it.usage }, { -it.launchedAt })

/**
 * Results for [query] on [tab]: one list by match quality then recency; All starts with a row opening the query when it is a URL, and ends with the web row, then the ask-the-assistant row when [assistantAvailable].
 * The app last opened from this query ([picks], by folded query) comes before every other match.
 * Else a query of two or more words puts the web row first instead, unless every word starts a word of some app's label or the query starts an action.
 * Result types switched off are left out. A blank query gives on All up to 4 most used apps and 4 actions, then every other app A–Z; on Apps all apps by usage; on Actions all actions.
 */
fun search(query: String, tab: SearchTab, apps: List<AppEntry>, actions: List<SearchAction>, recents: Map<AppId, List<Long>>, now: Long, settings: SearchSettings, assistantAvailable: Boolean = false, picks: Map<String, AppId> = emptyMap()): List<SearchResult> {
    val needle = fold(query.trim())
    val showApps = tab != SearchTab.Actions && settings.apps
    val showActions = tab != SearchTab.Apps && settings.actions
    if (needle.isEmpty()) {
        if (tab == SearchTab.Apps) return if (showApps) apps.sortedWith(byUsage(recents, now, settings.halfLife)).map { SearchResult.App(it) } else emptyList()
        if (tab == SearchTab.Actions) return if (showActions) actions.map { SearchResult.Action(it) } else emptyList()
        val recentApps = mostUsed(apps, recents, now, settings.halfLife).take(SUGGESTIONS)
        val recentIds = recentApps.mapTo(HashSet()) { it.id }
        val rest = apps.filter { it.id !in recentIds }
        return (if (showApps) recentApps.map { SearchResult.App(it) } else emptyList()) +
            (if (showActions) actions.take(SUGGESTIONS).map { SearchResult.Action(it) } else emptyList()) +
            (if (showApps) rest.map { SearchResult.App(it) } else emptyList())
    }
    // Apps that matched only by package name rank after every label match.
    val appHits = if (!showApps) emptyList() else filterApps(apps, query).map { Hit(appRank(it, needle), recents[it.id]?.let { times -> score(times, now, settings.halfLife) } ?: 0.0, recents[it.id]?.lastOrNull() ?: 0L, SearchResult.App(it)) }
    val actionHits = if (!showActions) emptyList() else rankedActions(actions, query).map { (rank, action) -> Hit(rank, 0.0, 0L, SearchResult.Action(action)) }
    val web = if (tab == SearchTab.All && webTemplate(settings) != null) listOf(SearchResult.Web(query.trim())) else emptyList()
    val assistant = if (tab == SearchTab.All && assistantAvailable) listOf(SearchResult.Assistant(query.trim())) else emptyList()
    val url = if (tab == SearchTab.All) listOfNotNull(urlOf(query)?.let { SearchResult.Url(it) }) else emptyList()
    val (picked, others) = (appHits + actionHits).sortedWith(byRelevance).map { it.result }.partition { it is SearchResult.App && it.app.id == picks[needle] }
    val webFirst = picked.isEmpty() && needle.split(spaces).size > 1 && !(showApps && apps.any { it.wordsFit(needle) }) && !(showActions && actions.any { starts(needle, it) })
    return url + picked + (if (webFirst) web + others else others + web) + assistant
}

/**
 * Column layout order for [results]: any leading URL and web rows stay on top, then the next result if it is an action (it outranks every app), then a first row of at most [cols] apps (on All only; with a blank query just the leading recent apps), then the other actions, the other apps, the web row and the assistant row.
 * Apps and Actions tabs keep their order, so apps there all fall in the grid below.
 */
fun columnsOrder(results: List<SearchResult>, tab: SearchTab, cols: Int, blank: Boolean): List<SearchResult> {
    val top = results.takeWhile { it is SearchResult.Url || it is SearchResult.Web }
    val rest = results.drop(top.size)
    val apps = rest.filterIsInstance<SearchResult.App>()
    val actions = rest.filterIsInstance<SearchResult.Action>()
    val best = if (rest.firstOrNull() is SearchResult.Action) 1 else 0
    val head = if (tab != SearchTab.All) 0 else if (blank) rest.takeWhile { it is SearchResult.App }.size.coerceAtMost(cols) else cols
    return top + actions.take(best) + apps.take(head) + actions.drop(best) + apps.drop(head) + rest.filterIsInstance<SearchResult.Web>() + rest.filterIsInstance<SearchResult.Assistant>()
}

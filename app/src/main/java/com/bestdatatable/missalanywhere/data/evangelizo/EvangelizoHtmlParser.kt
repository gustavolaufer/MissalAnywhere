package com.bestdatatable.missalanywhere.data.evangelizo

/**
 * Parses the raw text/HTML fragments returned by the Evangelizo reader feed.
 *
 * The feed mixes real newlines (one per verse) with redundant `<br />` tags meant for
 * browsers, plus HTML entities. Every `reading` response ends with a fixed 3-line
 * trailer: a blank separator, an attribution line (translation/rights credit -- its
 * wording is entirely different per language, and is blank for some languages such as
 * Greek), and a "subscribe by email" invitation that always contains exactly one link.
 * This trailer shape is identical across every language the feed offers, which is what
 * lets this parser stay language-agnostic.
 */
internal object EvangelizoHtmlParser {

    private const val TRAILER_LINE_COUNT = 3

    private val TAG_REGEX = Regex("<[^>]*>")
    private val NUMERIC_ENTITY_REGEX = Regex("&#(x?[0-9a-fA-F]+);")
    private val ANCHOR_REGEX = Regex("""<a\s+href="([^"]*)"[^>]*>([^<]*)</a>""")
    private val NAMED_ENTITIES = mapOf(
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "quot" to "\"",
        "apos" to "'",
        "nbsp" to " "
    )

    data class ParsedReadingBody(
        val text: String,
        val attributionLine: String?,
        val sourceUrl: String?,
        val sourceLabel: String?
    )

    /** True when the feed returned its usage/error page instead of real content. */
    fun looksLikeErrorPage(raw: String): Boolean {
        return raw.contains("<!DOCTYPE", ignoreCase = true) ||
            raw.contains("<html", ignoreCase = true) ||
            raw.contains("Error :", ignoreCase = true)
    }

    /** Cleans a single-line field such as `liturgic_t` or `reading_lt`. */
    fun parseSimpleField(raw: String): String = stripHtmlPreservingLines(raw).trim()

    /** Cleans a `reading` response: strips markup and removes its trailing credit/invite block. */
    fun parseReadingBody(raw: String): ParsedReadingBody {
        val inviteRawLine = raw.split("\n").lastOrNull().orEmpty()
        val anchorMatch = ANCHOR_REGEX.find(inviteRawLine)
        val sourceUrl = anchorMatch?.groupValues?.get(1)?.takeIf { it.isNotBlank() }
        val sourceLabel = anchorMatch?.groupValues?.get(2)
            ?.let { decodeHtmlEntities(it) }
            ?.takeIf { it.isNotBlank() }

        val cleanedLines = stripHtmlPreservingLines(raw).split("\n")
        val contentLines = cleanedLines.dropLast(TRAILER_LINE_COUNT)
        val attributionLine = cleanedLines.getOrNull(cleanedLines.size - 2)?.takeIf { it.isNotBlank() }
        val text = contentLines.joinToString("\n").trim()

        return ParsedReadingBody(
            text = text,
            attributionLine = attributionLine,
            sourceUrl = sourceUrl,
            sourceLabel = sourceLabel
        )
    }

    private fun stripHtmlPreservingLines(raw: String): String {
        return raw.split("\n").joinToString("\n") { line ->
            decodeHtmlEntities(TAG_REGEX.replace(line, "")).trim()
        }
    }

    private fun decodeHtmlEntities(text: String): String {
        var result = text
        for ((name, value) in NAMED_ENTITIES) {
            result = result.replace("&$name;", value)
        }
        return NUMERIC_ENTITY_REGEX.replace(result) { match ->
            val code = match.groupValues[1]
            val codePoint = if (code.startsWith("x") || code.startsWith("X")) {
                code.substring(1).toInt(16)
            } else {
                code.toInt()
            }
            codePoint.toChar().toString()
        }
    }
}

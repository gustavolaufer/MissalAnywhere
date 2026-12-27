package com.example.bibleanywhere.data.evangelizo

import com.example.bibleanywhere.data.ReadingsSource
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.model.Reading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Fetches a day's Catholic Mass readings from the Evangelizo reader feed
 * (https://feed.evangelizo.org/v2/reader.php). No API key is required.
 */
class EvangelizoReadingsSource : ReadingsSource {

    override suspend fun fetchReadings(date: LocalDate): DailyReadings = withContext(Dispatchers.IO) {
        val dateParam = date.format(DATE_FORMAT)

        val liturgicTitleDeferred = async { fetch(dateParam, TYPE_LITURGIC_TITLE) }
        val firstReadingRefDeferred = async { fetch(dateParam, TYPE_READING_LONG_TITLE, CONTENT_FIRST_READING) }
        val firstReadingTextDeferred = async { fetch(dateParam, TYPE_READING, CONTENT_FIRST_READING) }
        val psalmRefDeferred = async { fetch(dateParam, TYPE_READING_LONG_TITLE, CONTENT_PSALM) }
        val psalmTextDeferred = async { fetch(dateParam, TYPE_READING, CONTENT_PSALM) }
        val secondReadingRefDeferred = async { fetch(dateParam, TYPE_READING_LONG_TITLE, CONTENT_SECOND_READING) }
        val secondReadingTextDeferred = async { fetch(dateParam, TYPE_READING, CONTENT_SECOND_READING) }
        val gospelRefDeferred = async { fetch(dateParam, TYPE_READING_LONG_TITLE, CONTENT_GOSPEL) }
        val gospelTextDeferred = async { fetch(dateParam, TYPE_READING, CONTENT_GOSPEL) }

        val liturgicTitleRaw = liturgicTitleDeferred.await()
        val firstReadingRefRaw = firstReadingRefDeferred.await()
        val firstReadingTextRaw = firstReadingTextDeferred.await()
        val psalmRefRaw = psalmRefDeferred.await()
        val psalmTextRaw = psalmTextDeferred.await()
        val secondReadingRefRaw = secondReadingRefDeferred.await()
        val secondReadingTextRaw = secondReadingTextDeferred.await()
        val gospelRefRaw = gospelRefDeferred.await()
        val gospelTextRaw = gospelTextDeferred.await()

        val allRaw = listOf(
            liturgicTitleRaw, firstReadingRefRaw, firstReadingTextRaw, psalmRefRaw, psalmTextRaw,
            secondReadingRefRaw, secondReadingTextRaw, gospelRefRaw, gospelTextRaw
        )
        check(allRaw.none { EvangelizoHtmlParser.looksLikeErrorPage(it) }) {
            "Evangelizo feed returned an error page for $dateParam"
        }

        val liturgicalTitle = EvangelizoHtmlParser.parseSimpleField(liturgicTitleRaw)
        check(liturgicalTitle.isNotBlank()) { "Missing liturgical title for $dateParam" }

        val firstReading = requireReading(firstReadingRefRaw, firstReadingTextRaw, "first reading")
        val psalm = requireReading(psalmRefRaw, psalmTextRaw, "psalm")
        val gospel = requireReading(gospelRefRaw, gospelTextRaw, "gospel")
        val secondReading = optionalReading(secondReadingRefRaw, secondReadingTextRaw)

        val copyrightText = sequenceOf(firstReadingTextRaw, psalmTextRaw, secondReadingTextRaw, gospelTextRaw)
            .map { EvangelizoHtmlParser.parseReadingBody(it).copyrightLine }
            .firstOrNull { !it.isNullOrBlank() }
            ?: error("Missing copyright line for $dateParam")

        DailyReadings(
            date = date,
            liturgicalTitle = liturgicalTitle,
            firstReading = firstReading,
            psalm = psalm,
            secondReading = secondReading,
            gospel = gospel,
            copyrightText = copyrightText
        )
    }

    private fun requireReading(refRaw: String, textRaw: String, label: String): Reading {
        val reference = EvangelizoHtmlParser.parseSimpleField(refRaw)
        val body = EvangelizoHtmlParser.parseReadingBody(textRaw)
        check(reference.isNotBlank() && body.text.isNotBlank()) { "Missing $label" }
        return Reading(reference = reference, text = body.text)
    }

    private fun optionalReading(refRaw: String, textRaw: String): Reading? {
        val reference = EvangelizoHtmlParser.parseSimpleField(refRaw)
        val body = EvangelizoHtmlParser.parseReadingBody(textRaw)
        if (reference.isBlank() || body.text.isBlank()) return null
        return Reading(reference = reference, text = body.text)
    }

    private fun fetch(dateParam: String, type: String, content: String? = null): String {
        val url = buildString {
            append(BASE_URL)
            append("?date=").append(dateParam)
            append("&type=").append(type)
            append("&lang=").append(LANGUAGE)
            if (content != null) append("&content=").append(content)
        }
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.requestMethod = "GET"
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "HTTP ${connection.responseCode} for $url"
            }
            connection.inputStream.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val BASE_URL = "https://feed.evangelizo.org/v2/reader.php"

        /** AM = English. Kept as a single constant so a later version can offer other languages. */
        private const val LANGUAGE = "AM"

        private const val TIMEOUT_MS = 15_000

        private const val TYPE_LITURGIC_TITLE = "liturgic_t"
        private const val TYPE_READING_LONG_TITLE = "reading_lt"
        private const val TYPE_READING = "reading"

        private const val CONTENT_FIRST_READING = "FR"
        private const val CONTENT_PSALM = "PS"
        private const val CONTENT_SECOND_READING = "SR"
        private const val CONTENT_GOSPEL = "GSP"

        private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    }
}

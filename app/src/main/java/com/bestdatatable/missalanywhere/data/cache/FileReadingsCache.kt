package com.bestdatatable.missalanywhere.data.cache

import android.content.Context
import com.bestdatatable.missalanywhere.data.model.DailyReadings
import com.bestdatatable.missalanywhere.data.model.Reading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

private const val CACHE_FILE_NAME = "today_readings.json"
private const val KEY_DATE = "date"
private const val KEY_LANGUAGE_CODE = "languageCode"
private const val KEY_LITURGICAL_TITLE = "liturgicalTitle"
private const val KEY_FIRST_READING = "firstReading"
private const val KEY_PSALM = "psalm"
private const val KEY_SECOND_READING = "secondReading"
private const val KEY_GOSPEL = "gospel"
private const val KEY_ATTRIBUTION_TEXT = "attributionText"
private const val KEY_SOURCE_URL = "sourceUrl"
private const val KEY_SOURCE_LABEL = "sourceLabel"
private const val KEY_REFERENCE = "reference"
private const val KEY_TEXT = "text"

/** Stores only the most recently loaded (date, language) pair of readings. */
class FileReadingsCache(private val context: Context) : ReadingsCache {

    override suspend fun load(date: LocalDate, languageCode: String): DailyReadings? =
        withContext(Dispatchers.IO) {
            val file = cacheFile()
            if (!file.exists()) return@withContext null
            val json = runCatching { JSONObject(file.readText(Charsets.UTF_8)) }.getOrNull()
                ?: return@withContext null
            val storedDate = runCatching { LocalDate.parse(json.getString(KEY_DATE)) }.getOrNull()
            val storedLanguageCode = json.optStringOrNull(KEY_LANGUAGE_CODE)
            if (storedDate != date || storedLanguageCode != languageCode) return@withContext null
            runCatching { json.toDailyReadings(date) }.getOrNull()
        }

    override suspend fun save(readings: DailyReadings, languageCode: String): Unit =
        withContext(Dispatchers.IO) {
            cacheFile().writeText(readings.toJson(languageCode).toString(), Charsets.UTF_8)
        }

    private fun cacheFile(): File = File(context.filesDir, CACHE_FILE_NAME)
}

private fun JSONObject.optStringOrNull(key: String): String? =
    if (has(key) && !isNull(key)) getString(key) else null

private fun Reading.toJson(): JSONObject = JSONObject()
    .put(KEY_REFERENCE, reference)
    .put(KEY_TEXT, text)

private fun JSONObject.toReading(): Reading = Reading(
    reference = getString(KEY_REFERENCE),
    text = getString(KEY_TEXT)
)

private fun DailyReadings.toJson(languageCode: String): JSONObject = JSONObject()
    .put(KEY_DATE, date.toString())
    .put(KEY_LANGUAGE_CODE, languageCode)
    .put(KEY_LITURGICAL_TITLE, liturgicalTitle)
    .put(KEY_FIRST_READING, firstReading.toJson())
    .put(KEY_PSALM, psalm.toJson())
    .put(KEY_SECOND_READING, secondReading?.toJson())
    .put(KEY_GOSPEL, gospel.toJson())
    .put(KEY_ATTRIBUTION_TEXT, attributionText)
    .put(KEY_SOURCE_URL, sourceUrl)
    .put(KEY_SOURCE_LABEL, sourceLabel)

private fun JSONObject.toDailyReadings(date: LocalDate): DailyReadings = DailyReadings(
    date = date,
    liturgicalTitle = getString(KEY_LITURGICAL_TITLE),
    firstReading = getJSONObject(KEY_FIRST_READING).toReading(),
    psalm = getJSONObject(KEY_PSALM).toReading(),
    secondReading = optJSONObject(KEY_SECOND_READING)?.toReading(),
    gospel = getJSONObject(KEY_GOSPEL).toReading(),
    attributionText = optStringOrNull(KEY_ATTRIBUTION_TEXT),
    sourceUrl = getString(KEY_SOURCE_URL),
    sourceLabel = getString(KEY_SOURCE_LABEL)
)

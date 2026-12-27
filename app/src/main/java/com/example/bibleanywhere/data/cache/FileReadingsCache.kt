package com.example.bibleanywhere.data.cache

import android.content.Context
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.model.Reading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

private const val CACHE_FILE_NAME = "today_readings.json"
private const val KEY_DATE = "date"
private const val KEY_LITURGICAL_TITLE = "liturgicalTitle"
private const val KEY_FIRST_READING = "firstReading"
private const val KEY_PSALM = "psalm"
private const val KEY_SECOND_READING = "secondReading"
private const val KEY_GOSPEL = "gospel"
private const val KEY_COPYRIGHT_TEXT = "copyrightText"
private const val KEY_REFERENCE = "reference"
private const val KEY_TEXT = "text"

/** Stores only the most recently loaded day's readings, keyed by their date. */
class FileReadingsCache(private val context: Context) : ReadingsCache {

    override suspend fun load(date: LocalDate): DailyReadings? = withContext(Dispatchers.IO) {
        val file = cacheFile()
        if (!file.exists()) return@withContext null
        val json = runCatching { JSONObject(file.readText(Charsets.UTF_8)) }.getOrNull()
            ?: return@withContext null
        val storedDate = runCatching { LocalDate.parse(json.getString(KEY_DATE)) }.getOrNull()
        if (storedDate != date) return@withContext null
        runCatching { json.toDailyReadings(date) }.getOrNull()
    }

    override suspend fun save(readings: DailyReadings): Unit = withContext(Dispatchers.IO) {
        cacheFile().writeText(readings.toJson().toString(), Charsets.UTF_8)
    }

    private fun cacheFile(): File = File(context.filesDir, CACHE_FILE_NAME)
}

private fun Reading.toJson(): JSONObject = JSONObject()
    .put(KEY_REFERENCE, reference)
    .put(KEY_TEXT, text)

private fun JSONObject.toReading(): Reading = Reading(
    reference = getString(KEY_REFERENCE),
    text = getString(KEY_TEXT)
)

private fun DailyReadings.toJson(): JSONObject = JSONObject()
    .put(KEY_DATE, date.toString())
    .put(KEY_LITURGICAL_TITLE, liturgicalTitle)
    .put(KEY_FIRST_READING, firstReading.toJson())
    .put(KEY_PSALM, psalm.toJson())
    .put(KEY_SECOND_READING, secondReading?.toJson())
    .put(KEY_GOSPEL, gospel.toJson())
    .put(KEY_COPYRIGHT_TEXT, copyrightText)

private fun JSONObject.toDailyReadings(date: LocalDate): DailyReadings = DailyReadings(
    date = date,
    liturgicalTitle = getString(KEY_LITURGICAL_TITLE),
    firstReading = getJSONObject(KEY_FIRST_READING).toReading(),
    psalm = getJSONObject(KEY_PSALM).toReading(),
    secondReading = optJSONObject(KEY_SECOND_READING)?.toReading(),
    gospel = getJSONObject(KEY_GOSPEL).toReading(),
    copyrightText = getString(KEY_COPYRIGHT_TEXT)
)

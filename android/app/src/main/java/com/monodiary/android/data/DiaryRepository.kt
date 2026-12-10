package com.monodiary.android.data

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.model.Mood
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class DiaryRepository(private val context: Context) {
    private val entriesFile = AtomicFile(File(context.filesDir, "diary_entries.json"))
    private val photoDirectory = File(context.filesDir, "photos").apply { mkdirs() }

    @Synchronized
    fun loadEntries(): List<DiaryEntry> {
        if (!entriesFile.baseFile.exists()) return emptyList()

        return runCatching {
            val bytes = entriesFile.readFully()
            val array = JSONArray(bytes.toString(Charsets.UTF_8))
            buildList {
                for (index in 0 until array.length()) {
                    add(array.getJSONObject(index).toDiaryEntry())
                }
            }.sortedByDescending { it.date }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun saveEntries(entries: List<DiaryEntry>) {
        val array = JSONArray()
        entries.sortedByDescending { it.date }.forEach { array.put(it.toJson()) }

        var stream: java.io.FileOutputStream? = null
        try {
            stream = entriesFile.startWrite()
            stream.write(array.toString().toByteArray(Charsets.UTF_8))
            entriesFile.finishWrite(stream)
        } catch (error: Exception) {
            stream?.let(entriesFile::failWrite)
            throw error
        }
    }

    fun importPhoto(uri: Uri): String? {
        val name = "photo_${UUID.randomUUID()}.jpg"
        val destination = File(photoDirectory, name)
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            name
        }.getOrNull()
    }

    fun importCameraPhoto(source: File): String? {
        if (!source.exists()) return null
        val name = "photo_${UUID.randomUUID()}.jpg"
        val destination = File(photoDirectory, name)
        return runCatching {
            source.inputStream().use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
            source.delete()
            name
        }.getOrNull()
    }

    fun photoFile(name: String): File = File(photoDirectory, name)

    fun createCameraFile(): File {
        val directory = File(context.cacheDir, "camera").apply { mkdirs() }
        return File(directory, "camera_${UUID.randomUUID()}.jpg")
    }

    private fun DiaryEntry.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("content", content)
        put("mood", mood.name)
        put("date", date)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        put("location", location)
        put("photos", JSONArray(photos))
    }

    private fun JSONObject.toDiaryEntry(): DiaryEntry {
        val photoArray = optJSONArray("photos") ?: JSONArray()
        val photos = buildList {
            for (index in 0 until photoArray.length()) add(photoArray.getString(index))
        }
        return DiaryEntry(
            id = optString("id", UUID.randomUUID().toString()),
            title = optString("title"),
            content = optString("content"),
            mood = runCatching { Mood.valueOf(optString("mood")) }.getOrDefault(Mood.CALM),
            date = optLong("date", System.currentTimeMillis()),
            createdAt = optLong("createdAt", optLong("date", System.currentTimeMillis())),
            updatedAt = optLong("updatedAt", optLong("date", System.currentTimeMillis())),
            location = optString("location"),
            photos = photos
        )
    }
}

class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("mono_diary_settings", Context.MODE_PRIVATE)

    fun load(): StoredSettings = StoredSettings(
        appearance = preferences.getString("appearance", "system") ?: "system",
        isMonochrome = preferences.getBoolean("monochrome", false),
        accent = preferences.getString("accent", "cinnabar") ?: "cinnabar"
    )

    fun save(settings: StoredSettings) {
        preferences.edit()
            .putString("appearance", settings.appearance)
            .putBoolean("monochrome", settings.isMonochrome)
            .putString("accent", settings.accent)
            .apply()
    }
}

data class StoredSettings(
    val appearance: String,
    val isMonochrome: Boolean,
    val accent: String
)

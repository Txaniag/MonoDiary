package com.monodiary.android

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.monodiary.android.data.DiaryRepository
import com.monodiary.android.data.SettingsRepository
import com.monodiary.android.data.StoredSettings
import com.monodiary.android.model.DiaryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val diaryRepository = DiaryRepository(application)
    private val settingsRepository = SettingsRepository(application)

    private val _entries = MutableStateFlow(diaryRepository.loadEntries())
    val entries = _entries.asStateFlow()

    private val _settings = MutableStateFlow(settingsRepository.load())
    val settings = _settings.asStateFlow()

    fun saveEntry(entry: DiaryEntry) {
        val updated = _entries.value.filterNot { it.id == entry.id } + entry
        _entries.value = updated.sortedByDescending { it.date }
        diaryRepository.saveEntries(_entries.value)
    }

    fun deleteEntry(id: String) {
        val entry = _entries.value.firstOrNull { it.id == id } ?: return
        _entries.value = _entries.value.filterNot { it.id == id }
        diaryRepository.saveEntries(_entries.value)
        entry.photos.forEach { name -> diaryRepository.photoFile(name).delete() }
    }

    fun updateSettings(settings: StoredSettings) {
        _settings.value = settings
        settingsRepository.save(settings)
    }

    fun importPhoto(uri: Uri): String? = diaryRepository.importPhoto(uri)

    fun importCameraPhoto(file: File): String? = diaryRepository.importCameraPhoto(file)

    fun photoFile(name: String): File = diaryRepository.photoFile(name)

    fun createCameraFile(): File = diaryRepository.createCameraFile()
}

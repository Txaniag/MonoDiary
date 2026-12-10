package com.monodiary.android.model

import java.util.UUID

enum class Mood(val label: String) {
    CALM("平静"),
    HAPPY("开心"),
    SAD("难过"),
    MISS("思念"),
    TIRED("疲惫"),
    EXCITED("激动")
}

data class DiaryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val mood: Mood = Mood.CALM,
    val date: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val location: String = "",
    val photos: List<String> = emptyList()
) {
    val trimmedTitle: String
        get() = title.trim()

    val trimmedContent: String
        get() = content.trim()

    val displayTitle: String
        get() = trimmedTitle.ifEmpty { "无题" }

    val excerpt: String
        get() = if (trimmedContent.length <= 110) trimmedContent else trimmedContent.take(110) + "……"

    fun matches(query: String): Boolean {
        val text = query.trim()
        if (text.isEmpty()) return true
        return displayTitle.contains(text, ignoreCase = true) ||
            content.contains(text, ignoreCase = true)
    }
}

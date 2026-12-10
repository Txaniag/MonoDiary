package com.monodiary.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.ui.components.EntryRow
import com.monodiary.android.ui.components.ScaleButton
import com.monodiary.android.ui.components.Serif
import com.monodiary.android.ui.components.groupDateLabel
import com.monodiary.android.ui.theme.ThemeColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    entries: List<DiaryEntry>,
    colors: ThemeColors,
    onOpenSettings: () -> Unit,
    onCreateEntry: () -> Unit,
    onOpenEntry: (DiaryEntry) -> Unit,
    onDeleteEntry: (DiaryEntry) -> Unit
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val filtered = entries.filter { it.matches(searchText) }
    val grouped = filtered
        .groupBy { Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate() }
        .toSortedMap(compareByDescending { it })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScaleButton(onClick = onOpenSettings) {
                Icon(
                    Icons.Outlined.Tune,
                    contentDescription = "设置",
                    tint = colors.text,
                    modifier = Modifier.size(22.dp)
                )
            }
            ScaleButton(onClick = onCreateEntry) {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "写日记",
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        SearchField(
            value = searchText,
            onValueChange = { searchText = it },
            colors = colors,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "墨记",
                        color = colors.text,
                        fontFamily = Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 38.sp,
                        lineHeight = 42.sp
                    )
                    Text(
                        "${todayLabel()} · 已写 ${entries.size} 篇",
                        color = colors.secondaryText,
                        fontFamily = Serif,
                        fontSize = 15.sp
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(colors = colors, onCreateEntry = onCreateEntry)
                }
            } else {
                grouped.forEach { (day, dayEntries) ->
                    item(key = "section-$day") {
                        Text(
                            groupDateLabel(dayEntries.first().date),
                            color = colors.secondaryText,
                            fontFamily = Serif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    items(dayEntries, key = { it.id }) { entry ->
                        EntryRow(
                            entry = entry,
                            colors = colors,
                            onClick = { onOpenEntry(entry) },
                            onDelete = { onDeleteEntry(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(46.dp)
            .background(colors.surfaceSecondary, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Outlined.Search,
            contentDescription = null,
            tint = colors.secondaryText,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    "搜索日记",
                    color = colors.secondaryText,
                    fontFamily = Serif,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = colors.text,
                    fontFamily = Serif,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EmptyState(colors: ThemeColors, onCreateEntry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            Icons.Outlined.Book,
            contentDescription = null,
            tint = colors.tertiaryText,
            modifier = Modifier.size(38.dp)
        )
        Text(
            "今日无字，心亦安然",
            color = colors.text,
            fontFamily = Serif,
            fontSize = 21.sp
        )
        Text(
            "把此刻的心情写下来，它会成为未来的礼物。",
            color = colors.secondaryText,
            fontFamily = Serif,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        Spacer(Modifier.height(2.dp))
        ScaleButton(onClick = onCreateEntry) {
            Text(
                "写第一篇日记",
                color = colors.surface,
                fontFamily = Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier
                    .background(colors.text, RoundedCornerShape(50))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}

private fun todayLabel(): String = java.time.LocalDate.now()
    .format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.SIMPLIFIED_CHINESE))

package com.monodiary.android.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.model.Mood
import com.monodiary.android.ui.theme.ThemeColors
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val Serif = FontFamily.Serif

@Composable
fun MoodIcon(mood: Mood, tint: Color, modifier: Modifier = Modifier) {
    val icon: ImageVector = when (mood) {
        Mood.CALM -> Icons.Outlined.Air
        Mood.HAPPY -> Icons.Outlined.WbSunny
        Mood.SAD -> Icons.Outlined.Cloud
        Mood.MISS -> Icons.Outlined.NightlightRound
        Mood.TIRED -> Icons.Outlined.Bedtime
        Mood.EXCITED -> Icons.Outlined.AutoAwesome
    }
    Icon(icon, contentDescription = null, tint = tint, modifier = modifier)
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun ScaleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "buttonScale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun MoodTag(mood: Mood, colors: ThemeColors, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.accent.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MoodIcon(mood, colors.accent, Modifier.size(9.dp))
        Text(
            mood.label,
            color = colors.accent,
            fontFamily = Serif,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp
        )
    }
}

@Composable
fun SectionTitle(text: String, colors: ThemeColors) {
    Text(
        text = text,
        color = colors.secondaryText,
        fontFamily = Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        letterSpacing = 1.sp
    )
}

@Composable
fun PhotoThumbnail(
    file: File,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val bitmap = remember(file.absolutePath, file.lastModified()) {
        runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(modifier.background(Color(0xFFE8E3DA)))
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun EntryRow(
    entry: DiaryEntry,
    colors: ThemeColors,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(150),
        label = "rowScale"
    )

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
                .background(colors.surface, RoundedCornerShape(20.dp))
                .border(1.dp, colors.separator, RoundedCornerShape(20.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DateBlock(entry.date, colors)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.displayTitle,
                        color = colors.text,
                        fontFamily = Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (entry.trimmedContent.isNotEmpty()) {
                        Text(
                            "${entry.trimmedContent.length} 字",
                            color = colors.tertiaryText,
                            fontFamily = Serif,
                            fontSize = 10.sp
                        )
                    }
                }

                if (entry.trimmedContent.isNotEmpty()) {
                    Text(
                        entry.trimmedContent,
                        color = colors.secondaryText,
                        fontFamily = Serif,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MoodTag(entry.mood, colors)
                    if (entry.location.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = colors.secondaryText,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                entry.location,
                                color = colors.secondaryText,
                                fontFamily = Serif,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = colors.tertiaryText,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        androidx.compose.material3.DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("查看", fontFamily = Serif) },
                onClick = {
                    menuExpanded = false
                    onClick()
                }
            )
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("删除", color = Color(0xFFB3261E), fontFamily = Serif) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
private fun DateBlock(date: Long, colors: ThemeColors) {
    val zoned = Instant.ofEpochMilli(date).atZone(ZoneId.systemDefault())
    val month = zoned.format(DateTimeFormatter.ofPattern("M月", Locale.SIMPLIFIED_CHINESE))
    Column(
        modifier = Modifier
            .width(54.dp)
            .background(colors.surfaceSecondary, RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            zoned.dayOfMonth.toString(),
            color = colors.text,
            fontFamily = Serif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 30.sp
        )
        Text(
            month,
            color = colors.secondaryText,
            fontFamily = Serif,
            fontSize = 10.sp
        )
    }
}

fun groupDateLabel(date: Long): String {
    val zoned = Instant.ofEpochMilli(date).atZone(ZoneId.systemDefault())
    val today = java.time.LocalDate.now()
    return when (zoned.toLocalDate()) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        else -> zoned.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.SIMPLIFIED_CHINESE))
    }
}

fun fullDateLabel(date: Long): String {
    return Instant.ofEpochMilli(date)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.SIMPLIFIED_CHINESE))
}

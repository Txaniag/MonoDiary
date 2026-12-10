package com.monodiary.android.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.ui.components.MoodTag
import com.monodiary.android.ui.components.PhotoThumbnail
import com.monodiary.android.ui.components.ScaleButton
import com.monodiary.android.ui.components.Serif
import com.monodiary.android.ui.components.fullDateLabel
import com.monodiary.android.ui.theme.ThemeColors
import java.io.File

@Composable
fun DetailScreen(
    entry: DiaryEntry,
    colors: ThemeColors,
    photoFile: (String) -> File,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onGenerateCard: () -> Unit
) {
    var selectedPhoto by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScaleButton(onClick = onClose) {
                Icon(Icons.Outlined.ArrowBack, "返回", tint = colors.text, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            ScaleButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, "删除", tint = colors.secondaryText, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MoodTag(entry.mood, colors)
                Text(
                    fullDateLabel(entry.date),
                    color = colors.secondaryText,
                    fontFamily = Serif,
                    fontSize = 13.sp
                )
            }

            if (entry.location.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .background(colors.accent.copy(alpha = 0.10f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Outlined.LocationOn, null, tint = colors.accent, modifier = Modifier.size(12.dp))
                    Text(entry.location, color = colors.accent, fontFamily = Serif, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Text(
                entry.displayTitle,
                color = colors.text,
                fontFamily = Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = 39.sp
            )

            if (entry.trimmedContent.isNotEmpty()) {
                Text(
                    entry.trimmedContent,
                    color = colors.text,
                    fontFamily = Serif,
                    fontSize = 15.sp,
                    lineHeight = 26.sp
                )
            }

            if (entry.photos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(entry.photos, key = { it }) { name ->
                        ScaleButton(onClick = { selectedPhoto = name }) {
                            PhotoThumbnail(
                                file = photoFile(name),
                                modifier = Modifier
                                    .size(160.dp)
                                    .background(colors.surfaceSecondary, RoundedCornerShape(14.dp))
                                    .border(1.dp, colors.separator, RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.separator)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScaleButton(onClick = onGenerateCard, modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.text, RoundedCornerShape(14.dp))
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Image, null, tint = colors.surface, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(7.dp))
                        Text("生成图片", color = colors.surface, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }

                ScaleButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceSecondary, RoundedCornerShape(14.dp))
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Edit, null, tint = colors.text, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(7.dp))
                        Text("编辑", color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    selectedPhoto?.let { name ->
        Dialog(onDismissRequest = { selectedPhoto = null }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
            ) {
                PhotoThumbnail(
                    file = photoFile(name),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentScale = ContentScale.Fit
                )
                ScaleButton(
                    onClick = { selectedPhoto = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                ) {
                    Icon(Icons.Outlined.Close, "关闭", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

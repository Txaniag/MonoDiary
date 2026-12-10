package com.monodiary.android.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.ui.card.CardStyle
import com.monodiary.android.ui.card.DiaryCardRenderer
import com.monodiary.android.ui.components.MoodIcon
import com.monodiary.android.ui.components.ScaleButton
import com.monodiary.android.ui.components.Serif
import com.monodiary.android.ui.components.fullDateLabel
import com.monodiary.android.ui.theme.ThemeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun CardGeneratorScreen(
    entry: DiaryEntry,
    colors: ThemeColors,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var style by remember { mutableStateOf(CardStyle.MINIMAL) }
    var savedToast by remember { mutableStateOf(false) }

    fun saveImage() {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val bitmap = DiaryCardRenderer.render(entry, style, colors)
                saveBitmap(context, bitmap)
            }
            if (result) {
                savedToast = true
                delay(1600)
                savedToast = false
            }
        }
    }

    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) saveImage()
    }

    fun requestSave() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            saveImage()
        }
    }

    fun shareImage() {
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                val bitmap = DiaryCardRenderer.render(entry, style, colors)
                val directory = File(context.cacheDir, "shared").apply { mkdirs() }
                val file = File(directory, "MonoDiary_${entry.id.take(8)}.png")
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "分享日记卡片"))
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                Text("日记成图", color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.size(22.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                DiaryCardPreview(entry, style, colors)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardStyle.entries.forEach { option ->
                        val selected = style == option
                        ScaleButton(onClick = { style = option }, modifier = Modifier.weight(1f)) {
                            Text(
                                option.label,
                                color = if (selected) colors.surface else colors.secondaryText,
                                fontFamily = Serif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (selected) colors.text else colors.surfaceSecondary,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ScaleButton(onClick = ::requestSave, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.text, RoundedCornerShape(14.dp))
                                .padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.ArrowDownward, null, tint = colors.surface, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(7.dp))
                            Text("保存到相册", color = colors.surface, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                    ScaleButton(onClick = ::shareImage, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceSecondary, RoundedCornerShape(14.dp))
                                .padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Share, null, tint = colors.text, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(7.dp))
                            Text("分享给朋友", color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        AnimatedVisibility(
            visible = savedToast,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Text(
                "已保存到相册",
                color = colors.surface,
                fontFamily = Serif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .background(colors.text, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }
}

private fun saveBitmap(context: Context, bitmap: Bitmap): Boolean = runCatching {
    val displayName = "MonoDiary_${System.currentTimeMillis()}.png"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/墨记")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    } else {
        val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "墨记").apply { mkdirs() }
        val file = File(directory, displayName)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/png"), null)
    }
    true
}.getOrDefault(false)

@Composable
private fun DiaryCardPreview(entry: DiaryEntry, style: CardStyle, colors: ThemeColors) {
    val foreground = if (style == CardStyle.MIDNIGHT) colors.surface else colors.text
    val background = when (style) {
        CardStyle.MINIMAL -> colors.surface
        CardStyle.MIDNIGHT -> colors.text
        CardStyle.PAPER -> colors.background
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .shadow(18.dp, RoundedCornerShape(16.dp))
            .background(background, RoundedCornerShape(16.dp))
            .border(1.dp, colors.separator, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .padding(28.dp)
    ) {
        if (style == CardStyle.MIDNIGHT) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(260.dp)
                    .background(colors.surface.copy(alpha = 0.08f), androidx.compose.foundation.shape.CircleShape)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    fullDateLabel(entry.date),
                    color = foreground.copy(alpha = 0.68f),
                    fontFamily = Serif,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.weight(1f))
                MoodIcon(entry.mood, foreground.copy(alpha = 0.68f), Modifier.size(14.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "“",
                    color = foreground.copy(alpha = 0.35f),
                    fontFamily = Serif,
                    fontSize = 46.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    entry.displayTitle,
                    color = foreground,
                    fontFamily = Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 27.sp,
                    lineHeight = 34.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                if (entry.excerpt.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        entry.excerpt,
                        color = foreground.copy(alpha = 0.80f),
                        fontFamily = Serif,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 18.dp, height = 1.dp)
                        .background(foreground.copy(alpha = 0.6f))
                )
                Spacer(Modifier.size(8.dp))
                Text("墨记", color = foreground.copy(alpha = 0.68f), fontFamily = Serif, fontSize = 11.sp, letterSpacing = 4.sp)
                Spacer(Modifier.size(8.dp))
                Box(
                    modifier = Modifier
                        .size(width = 18.dp, height = 1.dp)
                        .background(foreground.copy(alpha = 0.6f))
                )
            }
        }

        if (style == CardStyle.PAPER) {
            Text(
                "记",
                color = colors.surface,
                fontFamily = Serif,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(colors.accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 3.dp)
            )
        }
    }
}

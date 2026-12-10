package com.monodiary.android.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.model.Mood
import com.monodiary.android.ui.components.MoodIcon
import com.monodiary.android.ui.components.PhotoThumbnail
import com.monodiary.android.ui.components.ScaleButton
import com.monodiary.android.ui.components.Serif
import com.monodiary.android.ui.components.fullDateLabel
import com.monodiary.android.ui.theme.ThemeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    entry: DiaryEntry?,
    colors: ThemeColors,
    photoFile: (String) -> File,
    onImportPhoto: (android.net.Uri) -> String?,
    onImportCameraPhoto: (File) -> String?,
    onCreateCameraFile: () -> File,
    onDismiss: () -> Unit,
    onSave: (DiaryEntry) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val cancellationSource = remember { CancellationTokenSource() }

    var title by rememberSaveable(entry?.id) { mutableStateOf(entry?.title.orEmpty()) }
    var content by rememberSaveable(entry?.id) { mutableStateOf(entry?.content.orEmpty()) }
    var mood by rememberSaveable(entry?.id) { mutableStateOf(entry?.mood ?: Mood.CALM) }
    var date by rememberSaveable(entry?.id) { mutableLongStateOf(entry?.date ?: System.currentTimeMillis()) }
    var location by rememberSaveable(entry?.id) { mutableStateOf(entry?.location.orEmpty()) }
    var isLocating by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val photos = remember(entry?.id) { mutableStateListOf<String>().apply { addAll(entry?.photos.orEmpty()) } }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var locationRequestVersion by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        uris.forEach { uri ->
            onImportPhoto(uri)?.let { name -> photos.add(name) }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null) {
            onImportCameraPhoto(file)?.let { name -> photos.add(name) }
        }
    }

    fun launchCamera() {
        val file = onCreateCameraFile()
        pendingCameraFile = file
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
    }

    fun requestCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) locationRequestVersion++ else isLocating = false
    }

    fun requestLocation() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            locationRequestVersion++
        } else {
            isLocating = true
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(entry?.id) {
        if (entry == null || entry.location.isBlank()) requestLocation()
    }

    LaunchedEffect(locationRequestVersion) {
        if (locationRequestVersion == 0) return@LaunchedEffect
        isLocating = true
        val current = runCatching {
            locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationSource.token).await()
                ?: locationClient.lastLocation.await()
        }.getOrNull()

        if (current == null) {
            isLocating = false
            return@LaunchedEffect
        }

        val resolved = withContext(Dispatchers.IO) { reverseGeocode(context, current) }
        if (resolved.isNotBlank()) location = resolved
        isLocating = false
    }

    val canSave = title.trim().isNotEmpty() || content.trim().isNotEmpty()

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
                .height(54.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScaleButton(onClick = onDismiss) {
                Text("取消", color = colors.secondaryText, fontFamily = Serif, fontSize = 15.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(
                if (entry == null) "写日记" else "编辑日记",
                color = colors.text,
                fontFamily = Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(Modifier.weight(1f))
            ScaleButton(
                enabled = canSave,
                onClick = {
                    if (!canSave) return@ScaleButton
                    val now = System.currentTimeMillis()
                    val result = if (entry == null) {
                        DiaryEntry(
                            title = title.trim(),
                            content = content.trim(),
                            mood = mood,
                            date = date,
                            createdAt = now,
                            updatedAt = now,
                            location = location.trim(),
                            photos = photos.toList()
                        )
                    } else {
                        entry.copy(
                            title = title.trim(),
                            content = content.trim(),
                            mood = mood,
                            date = date,
                            updatedAt = now,
                            location = location.trim(),
                            photos = photos.toList()
                        )
                    }
                    onSave(result)
                }
            ) {
                Text(
                    "保存",
                    color = if (canSave) colors.accent else colors.tertiaryText,
                    fontFamily = Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScaleButton(onClick = { showDatePicker = true }) {
                    Row(
                        modifier = Modifier
                            .background(colors.surfaceSecondary, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = colors.secondaryText, modifier = Modifier.size(14.dp))
                        Text(fullDateLabel(date), color = colors.secondaryText, fontFamily = Serif, fontSize = 13.sp)
                    }
                }

                LocationChip(
                    loading = isLocating,
                    location = location,
                    colors = colors,
                    onClick = { if (!isLocating) requestLocation() }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Mood.entries.forEach { option ->
                    ScaleButton(onClick = { mood = option }) {
                        Row(
                            modifier = Modifier
                                .background(
                                    if (mood == option) colors.text else colors.surfaceSecondary,
                                    CircleShape
                                )
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MoodIcon(
                                option,
                                if (mood == option) colors.surface else colors.secondaryText,
                                Modifier.size(11.dp)
                            )
                            Text(
                                option.label,
                                color = if (mood == option) colors.surface else colors.secondaryText,
                                fontFamily = Serif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Box {
                if (title.isEmpty()) {
                    Text("标题", color = colors.tertiaryText, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp)
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                if (content.isEmpty()) {
                    Text(
                        "写下此刻的心情、天气，或者任何你想记住的事……",
                        color = colors.tertiaryText,
                        fontFamily = Serif,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    )
                }
                BasicTextField(
                    value = content,
                    onValueChange = { content = it },
                    textStyle = TextStyle(color = colors.text, fontFamily = Serif, fontSize = 15.sp, lineHeight = 24.sp),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxSize()
                )
            }

            PhotoSection(
                photos = photos,
                colors = colors,
                photoFile = photoFile,
                onRemove = { photos.remove(it) },
                onPickPhotos = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onCamera = ::requestCamera
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = Instant.ofEpochMilli(date)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .atStartOfDay(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selected ->
                        val localDate = Instant.ofEpochMilli(selected)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        date = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    }
                    showDatePicker = false
                }) { Text("确定", color = colors.accent, fontFamily = Serif) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消", color = colors.secondaryText, fontFamily = Serif)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun LocationChip(
    loading: Boolean,
    location: String,
    colors: ThemeColors,
    onClick: () -> Unit
) {
    if (loading) {
        Row(
            modifier = Modifier
                .background(colors.surfaceSecondary, CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                color = colors.secondaryText,
                strokeWidth = 1.5.dp
            )
            Text("正在获取位置", color = colors.secondaryText, fontFamily = Serif, fontSize = 13.sp)
        }
    } else if (location.isNotBlank()) {
        ScaleButton(onClick = onClick) {
            Row(
                modifier = Modifier
                    .background(colors.accent.copy(alpha = 0.10f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Outlined.LocationOn, null, tint = colors.accent, modifier = Modifier.size(12.dp))
                Text(
                    location,
                    color = colors.accent,
                    fontFamily = Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PhotoSection(
    photos: List<String>,
    colors: ThemeColors,
    photoFile: (String) -> File,
    onRemove: (String) -> Unit,
    onPickPhotos: () -> Unit,
    onCamera: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "图片",
            color = colors.secondaryText,
            fontFamily = Serif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            letterSpacing = 1.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(photos, key = { it }) { name ->
                Box(modifier = Modifier.size(100.dp)) {
                    PhotoThumbnail(
                        file = photoFile(name),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.separator, RoundedCornerShape(14.dp))
                    )
                    ScaleButton(
                        onClick = { onRemove(name) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(colors.text.copy(alpha = 0.82f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Close, null, tint = colors.surface, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhotoAction("拍照", Icons.Outlined.AddAPhoto, colors, onCamera)
                    PhotoAction("相册", Icons.Outlined.PhotoLibrary, colors, onPickPhotos)
                }
            }
        }
    }
}

@Composable
private fun PhotoAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colors: ThemeColors,
    onClick: () -> Unit
) {
    ScaleButton(onClick = onClick) {
        Column(
            modifier = Modifier
                .width(78.dp)
                .height(100.dp)
                .background(colors.surfaceSecondary, RoundedCornerShape(14.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = colors.secondaryText, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, color = colors.secondaryText, fontFamily = Serif, fontSize = 12.sp)
        }
    }
}

private fun reverseGeocode(context: Context, location: Location): String {
    if (!Geocoder.isPresent()) {
        return String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)
    }

    val address = runCatching {
        Geocoder(context, Locale.getDefault())
            .getFromLocation(location.latitude, location.longitude, 1)
            ?.firstOrNull()
    }.getOrNull() ?: return String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)

    val street = listOfNotNull(address.thoroughfare, address.subThoroughfare)
        .joinToString("")
        .trim()

    return listOfNotNull(
        address.featureName,
        address.subLocality,
        street.takeIf { it.isNotBlank() },
        address.locality,
        address.adminArea
    )
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" ")
        .ifBlank { String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude) }
}

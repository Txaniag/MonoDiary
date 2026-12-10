package com.monodiary.android

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.monodiary.android.data.StoredSettings
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.ui.screens.CardGeneratorScreen
import com.monodiary.android.ui.screens.DetailScreen
import com.monodiary.android.ui.screens.EditorScreen
import com.monodiary.android.ui.screens.HomeScreen
import com.monodiary.android.ui.screens.SettingsScreen
import com.monodiary.android.ui.theme.ThemeColors
import com.monodiary.android.ui.theme.themeColors
import com.monodiary.android.ui.theme.toThemeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { MonoDiaryRoot() }
    }
}

@Composable
private fun MonoDiaryRoot(viewModel: DiaryViewModel = viewModel()) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val theme = settings.toThemeState(systemDark)
    val colors = animatedThemeColors(themeColors(theme))

    val context = LocalContext.current
    val view = LocalView.current
    LaunchedEffect(theme.isDark) {
        (context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !theme.isDark
                isAppearanceLightNavigationBars = !theme.isDark
            }
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
        }
    }

    var showSettings by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editorEntry by remember { mutableStateOf<DiaryEntry?>(null) }
    var showDetail by remember { mutableStateOf(false) }
    var detailEntry by remember { mutableStateOf<DiaryEntry?>(null) }
    var showCard by remember { mutableStateOf(false) }
    var cardEntry by remember { mutableStateOf<DiaryEntry?>(null) }

    fun openNewEntry() {
        editorEntry = null
        showEditor = true
    }

    fun openEditor(entry: DiaryEntry) {
        editorEntry = entry
        showEditor = true
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        HomeScreen(
            entries = entries,
            colors = colors,
            onOpenSettings = { showSettings = true },
            onCreateEntry = ::openNewEntry,
            onOpenEntry = { entry ->
                detailEntry = entry
                showDetail = true
            },
            onDeleteEntry = { viewModel.deleteEntry(it.id) }
        )

        SheetLayer(
            visible = showDetail,
            onDismiss = { showDetail = false },
            heightFraction = 0.94f
        ) {
            detailEntry?.let { entry ->
                DetailScreen(
                    entry = entry,
                    colors = colors,
                    photoFile = viewModel::photoFile,
                    onClose = { showDetail = false },
                    onDelete = {
                        viewModel.deleteEntry(entry.id)
                        showDetail = false
                    },
                    onEdit = { openEditor(entry) },
                    onGenerateCard = {
                        cardEntry = entry
                        showCard = true
                    }
                )
            }
        }

        SheetLayer(
            visible = showSettings,
            onDismiss = { showSettings = false },
            heightFraction = 0.92f
        ) {
            SettingsScreen(
                settings = settings,
                theme = theme,
                colors = colors,
                onSettingsChange = viewModel::updateSettings,
                onClose = { showSettings = false }
            )
        }

        AnimatedVisibility(
            visible = showEditor,
            enter = slideInVertically(animationSpec = tween(350), initialOffsetY = { it }),
            exit = slideOutVertically(animationSpec = tween(320), targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize().zIndex(30f)
        ) {
            EditorScreen(
                entry = editorEntry,
                colors = colors,
                photoFile = viewModel::photoFile,
                onImportPhoto = viewModel::importPhoto,
                onImportCameraPhoto = viewModel::importCameraPhoto,
                onCreateCameraFile = viewModel::createCameraFile,
                onDismiss = { showEditor = false },
                onSave = { entry ->
                    viewModel.saveEntry(entry)
                    if (detailEntry?.id == entry.id) detailEntry = entry
                    showEditor = false
                }
            )
        }

        SheetLayer(
            visible = showCard,
            onDismiss = { showCard = false },
            heightFraction = 0.98f
        ) {
            cardEntry?.let { entry ->
                CardGeneratorScreen(entry = entry, colors = colors, onClose = { showCard = false })
            }
        }
    }
}

@Composable
private fun animatedThemeColors(target: ThemeColors): ThemeColors {
    val spec = tween<Color>(durationMillis = 350)
    return ThemeColors(
        background = animateColorAsState(target.background, spec, label = "background").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        surfaceSecondary = animateColorAsState(target.surfaceSecondary, spec, label = "surfaceSecondary").value,
        text = animateColorAsState(target.text, spec, label = "text").value,
        secondaryText = animateColorAsState(target.secondaryText, spec, label = "secondaryText").value,
        tertiaryText = animateColorAsState(target.tertiaryText, spec, label = "tertiaryText").value,
        separator = animateColorAsState(target.separator, spec, label = "separator").value,
        accent = animateColorAsState(target.accent, spec, label = "accent").value
    )
}

@Composable
private fun BoxScope.SheetLayer(
    visible: Boolean,
    onDismiss: () -> Unit,
    heightFraction: Float,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(220)),
        modifier = Modifier.fillMaxSize().zIndex(10f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(animationSpec = tween(350), initialOffsetY = { it }),
        exit = slideOutVertically(animationSpec = tween(300), targetOffsetY = { it }),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .fillMaxHeight(heightFraction)
            .zIndex(20f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
        ) {
            content()
        }
    }
}

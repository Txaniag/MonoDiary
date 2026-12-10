package com.monodiary.android.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monodiary.android.data.StoredSettings
import com.monodiary.android.ui.components.ScaleButton
import com.monodiary.android.ui.components.SectionTitle
import com.monodiary.android.ui.components.Serif
import com.monodiary.android.ui.theme.AccentOption
import com.monodiary.android.ui.theme.AppThemeState
import com.monodiary.android.ui.theme.AppearanceMode
import com.monodiary.android.ui.theme.ThemeColors

@Composable
fun SettingsScreen(
    settings: StoredSettings,
    theme: AppThemeState,
    colors: ThemeColors,
    onSettingsChange: (StoredSettings) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Text("设置", color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Spacer(Modifier.weight(1f))
            ScaleButton(onClick = onClose) {
                Text("完成", color = colors.secondaryText, fontFamily = Serif, fontSize = 15.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            AppearanceSection(settings, theme, colors, onSettingsChange)
            MonochromeSection(settings, colors, onSettingsChange)
            AccentSection(settings, theme, colors, onSettingsChange)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("关于", colors)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface, RoundedCornerShape(18.dp))
                        .border(1.dp, colors.separator, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp)
                ) {
                    SettingsInfoRow("版本", "0.1.0 · Android 实验版", colors)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.separator))
                    SettingsInfoRow("设计", "黑白之间，记录日常", colors)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AppearanceSection(
    settings: StoredSettings,
    theme: AppThemeState,
    colors: ThemeColors,
    onSettingsChange: (StoredSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("外观", colors)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppearanceMode.entries.forEach { mode ->
                val selected = theme.appearance == mode
                ScaleButton(
                    onClick = { onSettingsChange(settings.copy(appearance = mode.rawValue)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) colors.text else colors.surfaceSecondary,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            when (mode) {
                                AppearanceMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                                AppearanceMode.LIGHT -> Icons.Outlined.LightMode
                                AppearanceMode.DARK -> Icons.Outlined.DarkMode
                            },
                            null,
                            tint = if (selected) colors.surface else colors.secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            mode.title,
                            color = if (selected) colors.surface else colors.secondaryText,
                            fontFamily = Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonochromeSection(
    settings: StoredSettings,
    colors: ThemeColors,
    onSettingsChange: (StoredSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("黑白模式", colors)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, RoundedCornerShape(18.dp))
                .border(1.dp, colors.separator, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colors.surfaceSecondary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Contrast, null, tint = colors.accent, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("黑白 UI", color = colors.text, fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("将整个界面还原为纯粹的黑与白。", color = colors.secondaryText, fontFamily = Serif, fontSize = 12.sp)
            }
            MonoToggle(
                checked = settings.isMonochrome,
                colors = colors,
                onCheckedChange = { onSettingsChange(settings.copy(isMonochrome = it)) }
            )
        }
    }
}

@Composable
private fun AccentSection(
    settings: StoredSettings,
    theme: AppThemeState,
    colors: ThemeColors,
    onSettingsChange: (StoredSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("主题色", colors)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccentOption.entries.forEach { option ->
                val selected = theme.accent == option
                ScaleButton(
                    onClick = { onSettingsChange(settings.copy(accent = option.rawValue)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) colors.surfaceSecondary else Color.Transparent,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(option.color, CircleShape)
                                .border(1.dp, colors.separator, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text(
                            option.title,
                            color = if (selected) colors.text else colors.secondaryText,
                            fontFamily = Serif,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        if (settings.isMonochrome) {
            Text("黑白模式下主题色会被隐藏。", color = colors.tertiaryText, fontFamily = Serif, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MonoToggle(checked: Boolean, colors: ThemeColors, onCheckedChange: (Boolean) -> Unit) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.text else colors.surfaceSecondary,
        animationSpec = tween(220),
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 2.dp,
        animationSpec = tween(220),
        label = "toggleThumb"
    )
    ScaleButton(onClick = { onCheckedChange(!checked) }) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 31.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(1.dp, colors.separator, CircleShape)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(start = thumbOffset)
                    .size(25.dp)
                    .background(if (checked) colors.surface else Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(title: String, value: String, colors: ThemeColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = colors.text, fontFamily = Serif, fontSize = 14.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = colors.secondaryText, fontFamily = Serif, fontSize = 14.sp)
    }
}

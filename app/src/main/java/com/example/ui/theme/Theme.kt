package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemeStyle(val displayName: String, val isDark: Boolean) {
    PETROMAINT_LIGHT("بترومنت الكلاسيكي (فاتح)", false),
    PETROMAINT_DARK("بترومنت الاحترافي (داكن)", true),
    WARM_DESERT("غروب الصحراء الدافئ", false),
    PROFESSIONAL_SLATE("الرمادي الاحترافي الهادئ", false)
}

private val PetromaintLightScheme = lightColorScheme(
    primary = Color(0xFF0D47A1), // Official Petromaint Blue
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color(0xFF0B3C8F),
    secondary = Color(0xFFD32F2F), // Flame Red Accent
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFEBEE),
    onSecondaryContainer = Color(0xFFC62828),
    tertiary = Color(0xFFFBC02D), // Gold Accent
    onTertiary = Color(0xFF000000),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF121824),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121824),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val PetromaintDarkScheme = darkColorScheme(
    primary = Color(0xFF64B5F6), // Electric Light Blue
    onPrimary = Color(0xFF0A1128),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFE3F2FD),
    secondary = Color(0xFFEF5350), // Bright Flame Red
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF7F1D1D),
    onSecondaryContainer = Color(0xFFFFEBEE),
    tertiary = Color(0xFFFDD835), // Bright Gold
    onTertiary = Color(0xFF000000),
    background = Color(0xFF0A1124),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF111E36),
    onSurface = Color(0xFFF1F5F9),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B)
)

private val WarmDesertScheme = lightColorScheme(
    primary = Color(0xFFD97706), // Desert Gold/Orange
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFFB91C1C), // Terracotta Red
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEE2E2),
    onSecondaryContainer = Color(0xFF7F1D1D),
    tertiary = Color(0xFF047857), // Oasis Green
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFDFBF7),
    onBackground = Color(0xFF292524),
    surface = Color(0xFFFAFAF9),
    onSurface = Color(0xFF292524),
    outline = Color(0xFFE7E5E4),
    outlineVariant = Color(0xFFF5F5F4)
)

private val ProfessionalSlateScheme = lightColorScheme(
    primary = Color(0xFF475569), // Slate Gray
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF1F5F9),
    onPrimaryContainer = Color(0xFF1E293B),
    secondary = Color(0xFF0F172A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF0EA5E9),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    outline = Color(0xFFE2E8F0),
    outlineVariant = Color(0xFFF1F5F9)
)

@Composable
fun MyApplicationTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.PETROMAINT_LIGHT,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeStyle) {
        AppThemeStyle.PETROMAINT_LIGHT -> PetromaintLightScheme
        AppThemeStyle.PETROMAINT_DARK -> PetromaintDarkScheme
        AppThemeStyle.WARM_DESERT -> WarmDesertScheme
        AppThemeStyle.PROFESSIONAL_SLATE -> ProfessionalSlateScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

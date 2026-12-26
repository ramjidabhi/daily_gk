package com.gujaratexam.quiz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gujaratexam.quiz.domain.model.ThemeMode

// Official EdTech Redesign Palette
val BrandBlue = Color(0xFF173B73)       // Primary
val BrandBlueLight = Color(0xFF315FCB)  // Secondary
val BrandAccent = Color(0xFFF2A541)     // Accent
val BrandBg = Color(0xFFF5F7FB)         // Background
val BrandCard = Color(0xFFFFFFFF)       // Card Background
val BrandSuccess = Color(0xFF16865C)    // Success
val BrandError = Color(0xFFD94B4B)      // Error

// Compatibility constants + semantic palette
val BrandAmberBg = Color(0xFFFFF6E6)
val BrandAmberBorder = Color(0xFFF2A541)
val BrandAmberText = Color(0xFF7D4E00)
val BrandPurpleBg = Color(0xFFF3EEFF)
val BrandPurpleAccent = Color(0xFF6B46C1)
val BrandBlueTintBg = Color(0xFFEDF3FC)

@Immutable
data class QuizSemanticColors(
    val amberBg: Color,
    val amberBorder: Color,
    val amberText: Color,
    val blueTintBg: Color,
    val blueTintBorder: Color,
    val blueAccent: Color,
    val purpleBg: Color,
    val purpleBorder: Color,
    val purpleAccent: Color,
    val successBg: Color,
    val successText: Color,
    val accent: Color
)

private val LightSemanticColors = QuizSemanticColors(
    amberBg = Color(0xFFFFF6E6),
    amberBorder = BrandAccent,
    amberText = Color(0xFF7D4E00),
    blueTintBg = Color(0xFFEEF3FC),
    blueTintBorder = Color(0xFFC8D9F5),
    blueAccent = BrandBlue,
    purpleBg = Color(0xFFF3EEFF),
    purpleBorder = Color(0xFFD9CCFA),
    purpleAccent = Color(0xFF6B46C1),
    successBg = Color(0xFFE3F7EF),
    successText = BrandSuccess,
    accent = BrandAccent
)

private val DarkSemanticColors = QuizSemanticColors(
    amberBg = Color(0xFF332710),
    amberBorder = Color(0xFFF2A541),
    amberText = Color(0xFFFFD89B),
    blueTintBg = Color(0xFF182844),
    blueTintBorder = Color(0xFF34528A),
    blueAccent = Color(0xFF8FB3FF),
    purpleBg = Color(0xFF2B1F47),
    purpleBorder = Color(0xFF5D4494),
    purpleAccent = Color(0xFFC4B5FD),
    successBg = Color(0xFF103828),
    successText = Color(0xFF6EE7B7),
    accent = Color(0xFFF2A541)
)

val LocalQuizColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3ECFC),
    onPrimaryContainer = Color(0xFF0E264D),
    secondary = BrandBlueLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F7EF),
    onSecondaryContainer = Color(0xFF09422B),
    tertiary = BrandAccent,
    onTertiary = Color(0xFF2B1A00),
    tertiaryContainer = BrandPurpleBg,
    onTertiaryContainer = Color(0xFF2F1766),
    error = BrandError,
    errorContainer = Color(0xFFFDEAEA),
    onErrorContainer = Color(0xFF641212),
    background = BrandBg,
    surface = BrandCard,
    surfaceVariant = Color(0xFFEAEEF6),
    onSurfaceVariant = Color(0xFF4B586E),
    outlineVariant = Color(0xFFD9E1EE)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FB3FF),
    onPrimary = Color(0xFF0D254B),
    primaryContainer = Color(0xFF173B73),
    onPrimaryContainer = Color(0xFFE3ECFC),
    secondary = Color(0xFF6EE7B7),
    onSecondary = Color(0xFF083823),
    secondaryContainer = Color(0xFF114732),
    onSecondaryContainer = Color(0xFFD9F7EB),
    tertiary = BrandAccent,
    onTertiary = Color(0xFF2B1A00),
    tertiaryContainer = Color(0xFF3B2475),
    onTertiaryContainer = Color(0xFFEDE9FE),
    error = Color(0xFFF28B82),
    errorContainer = Color(0xFF641B1B),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0D131F),
    surface = Color(0xFF161F30),
    surfaceVariant = Color(0xFF202B40),
    onSurfaceVariant = Color(0xFFB6C2D6),
    outlineVariant = Color(0xFF2D3A52)
)

val QuizShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val QuizTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun GujaratQuizTheme(
    themeMode: ThemeMode,
    largeText: Boolean,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = if (largeText) {
        Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale * 1.18f
        )
    } else {
        currentDensity
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalQuizColors provides if (useDark) DarkSemanticColors else LightSemanticColors
    ) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColors else LightColors,
            typography = QuizTypography,
            shapes = QuizShapes,
            content = content
        )
    }
}

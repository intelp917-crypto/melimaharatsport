package ir.ac.nmk.tarbiatbadani.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.ac.nmk.tarbiatbadani.R

// پالت ورزشی: سبز و آبی متوسط با نارنجی تاکیدی
val SportGreen = Color(0xFF0E3B2E)
val SportGreenMid = Color(0xFF1B6B4F)
val SportMint = Color(0xFF7FD8BE)
val SportMintSoft = Color(0xFFE3F4ED)
val SportBlue = Color(0xFF2C7DA0)
val SportOrange = Color(0xFFF6B93B)
val SportRed = Color(0xFFD64545)
val SurfaceSoft = Color(0xFFF5F8F6)

private val LightColors = lightColorScheme(
    primary = SportGreenMid,
    onPrimary = Color.White,
    primaryContainer = SportMintSoft,
    onPrimaryContainer = SportGreen,
    secondary = SportBlue,
    onSecondary = Color.White,
    tertiary = SportOrange,
    onTertiary = Color(0xFF3A2A00),
    background = SurfaceSoft,
    onBackground = Color(0xFF16211C),
    surface = Color.White,
    onSurface = Color(0xFF16211C),
    surfaceVariant = Color(0xFFE6EEEA),
    onSurfaceVariant = Color(0xFF44544C),
    outline = Color(0xFF9AA8A1),
    error = SportRed,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = SportMint,
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF0F4C3A),
    onPrimaryContainer = SportMintSoft,
    secondary = Color(0xFF8FC9E4),
    onSecondary = Color(0xFF00344A),
    tertiary = SportOrange,
    onTertiary = Color(0xFF3A2A00),
    background = Color(0xFF0B1512),
    onBackground = Color(0xFFE3EAE6),
    surface = Color(0xFF12201B),
    onSurface = Color(0xFFE3EAE6),
    surfaceVariant = Color(0xFF22302A),
    onSurfaceVariant = Color(0xFFB8C6C0),
    outline = Color(0xFF7C8B84),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0907),
)

private val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun Typography.withFont(family: FontFamily): Typography = copy(
    displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 52.sp),
    displayMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 42.sp),
    displaySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 34.sp),
    headlineLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 26.sp),
    headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 11.sp),
)

private val AppTypography = Typography().withFont(Vazir)

@Composable
fun FitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}

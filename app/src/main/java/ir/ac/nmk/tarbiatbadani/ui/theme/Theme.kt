package ir.ac.nmk.tarbiatbadani.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ac.nmk.tarbiatbadani.R

/**
 * سیستم طراحی «آرنا» — کبالت عمیق برای اقدام اصلی، تیل برای تأیید،
 * کهربایی سوخته برای هشدار و لیمویی روشن فقط به‌عنوان لهجه.
 */
val ArenaCobalt = Color(0xFF1F3CC4)
val ArenaCobaltDeep = Color(0xFF0F1E6E)
val ArenaPeriwinkle = Color(0xFFDCE3FF)
val ArenaPeriwinkleSoft = Color(0xFFEFF2FF)
val ArenaTeal = Color(0xFF0B7A68)
val ArenaTealSoft = Color(0xFFCFF5EC)
val ArenaAmber = Color(0xFFB45309)
val ArenaAmberSoft = Color(0xFFFFE6CF)
val ArenaLime = Color(0xFFC9F24D)
val ArenaInk = Color(0xFF10121C)
val ArenaCanvas = Color(0xFFF4F5FA)
val ArenaDarkCanvas = Color(0xFF080A12)
val ArenaDarkSurface = Color(0xFF11141F)
val ArenaDanger = Color(0xFFBE2F2F)

/*
 * نام‌های قدیمی حالا «معنایی» هستند و از تم خوانده می‌شوند؛
 * بنابراین هر صفحه‌ای که از این توکن‌ها استفاده می‌کند در تم روشن و تاریک
 * خودکار رنگ درست و خوانا می‌گیرد.
 */
val SportGreen: Color
    @Composable get() = MaterialTheme.colorScheme.onPrimaryContainer

val SportGreenMid: Color
    @Composable get() = MaterialTheme.colorScheme.primary

val SportMint: Color
    @Composable get() = MaterialTheme.colorScheme.primaryContainer

val SportMintSoft: Color
    @Composable get() = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)

val SportBlue: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

val SportOrange: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

val SportRed: Color
    @Composable get() = MaterialTheme.colorScheme.error

val SurfaceSoft: Color
    @Composable get() = MaterialTheme.colorScheme.background

private val LightColors = lightColorScheme(
    primary = ArenaCobalt,
    onPrimary = Color.White,
    primaryContainer = ArenaPeriwinkle,
    onPrimaryContainer = ArenaCobaltDeep,
    secondary = ArenaTeal,
    onSecondary = Color.White,
    secondaryContainer = ArenaTealSoft,
    onSecondaryContainer = Color(0xFF00332C),
    tertiary = ArenaAmber,
    onTertiary = Color.White,
    tertiaryContainer = ArenaAmberSoft,
    onTertiaryContainer = Color(0xFF3A1400),
    background = ArenaCanvas,
    onBackground = ArenaInk,
    surface = Color.White,
    onSurface = ArenaInk,
    surfaceVariant = Color(0xFFE9EBF5),
    onSurfaceVariant = Color(0xFF4C5265),
    outline = Color(0xFF8B90A6),
    outlineVariant = Color(0xFFD6D9E6),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    surfaceTint = ArenaCobalt,
    inverseSurface = Color(0xFF2C3040),
    inverseOnSurface = Color(0xFFF1F2F8),
    inversePrimary = Color(0xFFB8C4FF),
    scrim = Color(0xFF000000),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB3C0FF),
    onPrimary = Color(0xFF00175E),
    primaryContainer = Color(0xFF1B2F9E),
    onPrimaryContainer = Color(0xFFDDE2FF),
    secondary = Color(0xFF6FDCC7),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF005045),
    onSecondaryContainer = Color(0xFFC5F6EC),
    tertiary = Color(0xFFFFB68F),
    onTertiary = Color(0xFF3D1400),
    tertiaryContainer = Color(0xFF5C2A00),
    onTertiaryContainer = Color(0xFFFFDBCA),
    background = ArenaDarkCanvas,
    onBackground = Color(0xFFE6E9F4),
    surface = ArenaDarkSurface,
    onSurface = Color(0xFFE6E9F4),
    surfaceVariant = Color(0xFF1E2230),
    onSurfaceVariant = Color(0xFFAEB3C7),
    outline = Color(0xFF757B90),
    outlineVariant = Color(0xFF2C3142),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceTint = Color(0xFFB3C0FF),
    inverseSurface = Color(0xFFE6E9F4),
    inverseOnSurface = Color(0xFF11141F),
    inversePrimary = ArenaCobalt,
    scrim = Color(0xFF000000),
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
    titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 17.sp),
    titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 11.sp),
)

private val AppTypography = Typography().withFont(Vazir)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun FitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

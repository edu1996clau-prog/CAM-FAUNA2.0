package pe.reinodelmachetero.camfauna.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pe.reinodelmachetero.camfauna.R

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val DmSansFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.SemiBold),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

@Immutable
data class CamFaunaPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceHover: Color,
    val border: Color,
    val borderStrong: Color,
    val primary: Color,
    val primaryAccent: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val danger: Color,
    val dangerContainer: Color,
    val dangerBorder: Color,
    val success: Color,
    val successContainer: Color,
    val successBorder: Color,
    val warning: Color,
    val warningContainer: Color,
    val warningBorder: Color,
    val wildCamera: Color,
    val captivityCamera: Color,
    val mapPaper: Color,
    val mapGrid: Color,
    val mapFrame: Color,
    val mapTransect: Color,
    val mapSelectionHalo: Color
)

private val LightPalette = CamFaunaPalette(
    isDark = false,
    background = Color(0xFFF5F7F5),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFF8FBF8),
    surfaceHover = Color(0xFFEAF2EC),
    border = Color(0xFFD6E2D8),
    borderStrong = Color(0xFFC8D6CB),
    primary = Color(0xFF183D32),
    primaryAccent = Color(0xFF183D32),
    primaryContainer = Color(0xFFEAF2EC),
    onPrimary = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF17241E),
    textSecondary = Color(0xFF54655B),
    textMuted = Color(0xFF66776C),
    danger = Color(0xFF9D2922),
    dangerContainer = Color(0xFFFFF5F4),
    dangerBorder = Color(0xFFF0C9C6),
    success = Color(0xFF166534),
    successContainer = Color(0xFFECFDF3),
    successBorder = Color(0xFFBBF7D0),
    warning = Color(0xFF92400E),
    warningContainer = Color(0xFFFFFBEB),
    warningBorder = Color(0xFFFDE68A),
    wildCamera = Color(0xFF1F6F4C),
    captivityCamera = Color(0xFFB66B25),
    mapPaper = Color(0xFFF4F8F4),
    mapGrid = Color(0xFFDCE7DE),
    mapFrame = Color(0xFF9EB9A6),
    mapTransect = Color(0xFF8BB097),
    mapSelectionHalo = Color(0xFF183D32)
)

private val DarkPalette = CamFaunaPalette(
    isDark = true,
    background = Color(0xFF0B120E),
    surface = Color(0xFF121D17),
    surfaceSubtle = Color(0xFF17261E),
    surfaceHover = Color(0xFF1F3328),
    border = Color(0xFF24382D),
    borderStrong = Color(0xFF2F473A),
    primary = Color(0xFF235C49),
    primaryAccent = Color(0xFF7CD4A6),
    primaryContainer = Color(0xFF1B3126),
    onPrimary = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFEAF2EC),
    textSecondary = Color(0xFF96AB9E),
    textMuted = Color(0xFF7E9487),
    danger = Color(0xFFFCA5A5),
    dangerContainer = Color(0xFF2B1515),
    dangerBorder = Color(0xFF632926),
    success = Color(0xFF86EFAC),
    successContainer = Color(0xFF10261A),
    successBorder = Color(0xFF1F5135),
    warning = Color(0xFFFCD34D),
    warningContainer = Color(0xFF241C0B),
    warningBorder = Color(0xFF6B4F15),
    wildCamera = Color(0xFF2A8F62),
    captivityCamera = Color(0xFFD9843B),
    mapPaper = Color(0xFF0F1A14),
    mapGrid = Color(0xFF213529),
    mapFrame = Color(0xFF3A5D49),
    mapTransect = Color(0xFF4D8263),
    mapSelectionHalo = Color(0xFF7CD4A6)
)

val LocalCamFaunaPalette = staticCompositionLocalOf { LightPalette }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF183D32),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEAF2EC),
    onPrimaryContainer = Color(0xFF183D32),
    secondary = Color(0xFF2B6E57),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF5F7F5),
    onBackground = Color(0xFF17241E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17241E),
    surfaceVariant = Color(0xFFF8FBF8),
    onSurfaceVariant = Color(0xFF54655B),
    outline = Color(0xFFD6E2D8),
    error = Color(0xFF9D2922),
    onError = Color(0xFFFFFFFF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF235C49),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1B3126),
    onPrimaryContainer = Color(0xFF7CD4A6),
    secondary = Color(0xFF7CD4A6),
    onSecondary = Color(0xFF0B120E),
    background = Color(0xFF0B120E),
    onBackground = Color(0xFFEAF2EC),
    surface = Color(0xFF121D17),
    onSurface = Color(0xFFEAF2EC),
    surfaceVariant = Color(0xFF17261E),
    onSurfaceVariant = Color(0xFF96AB9E),
    outline = Color(0xFF24382D),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF2B1515)
)

val CamFaunaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DmSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun CamFaunaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val scheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalCamFaunaPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = CamFaunaTypography,
            content = content
        )
    }
}

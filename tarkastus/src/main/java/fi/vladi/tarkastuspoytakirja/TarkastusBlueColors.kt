package fi.vladi.tarkastuspoytakirja

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val TarkastusBlueColors = lightColorScheme(
    primary = Color(0xFF0067C8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E8FF),
    onPrimaryContainer = Color(0xFF083578),
    secondary = Color(0xFF365F85),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEBFA),
    onSecondaryContainer = Color(0xFF173B5B),
    tertiary = Color(0xFF176C92),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5EEFF),
    onTertiaryContainer = Color(0xFF123C56),
    background = Color(0xFFF8FBFF),
    onBackground = Color(0xFF172638),
    surface = Color(0xFFF8FBFF),
    onSurface = Color(0xFF172638),
    surfaceVariant = Color(0xFFE4F1FF),
    onSurfaceVariant = Color(0xFF40566D),
    outline = Color(0xFF758BA1),
    surfaceDim = Color(0xFFDCEAF7),
    surfaceBright = Color(0xFFF8FBFF),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F7FF),
    surfaceContainer = Color(0xFFEAF4FF),
    surfaceContainerHigh = Color(0xFFE4F1FF),
    surfaceContainerHighest = Color(0xFFE4F1FF),
    outlineVariant = Color(0xFFB9CDE0),
    inverseSurface = Color(0xFF25384B),
    inverseOnSurface = Color(0xFFEAF4FF),
    surfaceTint = Color(0xFF0067C8),
    inversePrimary = Color(0xFFA8D0FF)
)

// Keep TarkastusBlueColors for the unchanged greeting and first-launch artwork.
internal val SuiteProColors = lightColorScheme(
    primary = Color(0xFF17395C), onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EAF3), onPrimaryContainer = Color(0xFF17395C),
    secondary = Color(0xFF465954), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EAF3), onSecondaryContainer = Color(0xFF1C302C),
    tertiary = Color(0xFF23655D), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD2E9DE), onTertiaryContainer = Color(0xFF1C302C),
    background = Color(0xFFF1F4F8), onBackground = Color(0xFF1C302C),
    surface = Color.White, onSurface = Color(0xFF1C302C),
    surfaceVariant = Color(0xFFF1F4F8), onSurfaceVariant = Color(0xFF465954),
    outline = Color(0xFF62736E), outlineVariant = Color(0xFFD9E1EA),
    surfaceDim = Color(0xFFE7ECF3), surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFF1F4F8),
    surfaceContainerHighest = Color(0xFFF1F4F8),
    inverseSurface = Color(0xFF1C302C), inverseOnSurface = Color(0xFFF1F4F8),
    surfaceTint = Color(0xFF17395C), inversePrimary = Color(0xFFBCD7F5),
    error = Color(0xFFA82727), onError = Color.White,
    errorContainer = Color(0xFFFFE7E5), onErrorContainer = Color(0xFF6D201B),
)

package com.example.tripy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Correspondance tokens des maquettes -> rôles Material 3 :
// bg -> background, surface -> surface / surfaceContainer (barre du bas),
// surface2 -> surfaceVariant / surfaceContainerHigh, ink -> onSurface, sub -> onSurfaceVariant,
// line -> outline, accent -> primary, accentSoft -> primaryContainer / secondaryContainer (indicateur
// de la barre du bas), wish -> tertiary.
private val LightColors = lightColorScheme(
    primary = AccentLight,
    onPrimary = OnAccentLight,
    primaryContainer = AccentSoftLight,
    onPrimaryContainer = InkLight,
    secondary = AccentLight,
    onSecondary = OnAccentLight,
    secondaryContainer = AccentSoftLight,
    onSecondaryContainer = InkLight,
    tertiary = WishLight,
    onTertiary = OnAccentLight,
    background = BgLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = Surface2Light,
    onSurfaceVariant = SubLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = Surface2Light,
    surfaceContainerHighest = Surface2Light,
    outline = LineLight,
    outlineVariant = LineLight,
    inverseSurface = InkLight,
    inverseOnSurface = BgLight,
    inversePrimary = AccentDark,
)

private val DarkColors = darkColorScheme(
    primary = AccentDark,
    onPrimary = OnAccentDark,
    primaryContainer = AccentSoftDark,
    onPrimaryContainer = InkDark,
    secondary = AccentDark,
    onSecondary = OnAccentDark,
    secondaryContainer = AccentSoftDark,
    onSecondaryContainer = InkDark,
    tertiary = WishDark,
    onTertiary = BgDark,
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = Surface2Dark,
    onSurfaceVariant = SubDark,
    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = Surface2Dark,
    surfaceContainerHighest = Surface2Dark,
    outline = LineDark,
    outlineVariant = LineDark,
    inverseSurface = InkDark,
    inverseOnSurface = BgDark,
    inversePrimary = AccentLight,
)

/** Couleurs propres à l'app, sans équivalent Material 3. */
@Immutable
data class TripyColors(
    /** Ambre : favoris, priorité haute, épingle restaurant. */
    val wish: Color,
    /** Bleu : épingle activité. */
    val act: Color,
)

private val LightTripyColors = TripyColors(wish = WishLight, act = ActLight)
private val DarkTripyColors = TripyColors(wish = WishDark, act = ActDark)

private val LocalTripyColors = staticCompositionLocalOf { LightTripyColors }

/** Accès : `MaterialTheme.tripyColors.wish`. */
val MaterialTheme.tripyColors: TripyColors
    @Composable @ReadOnlyComposable get() = LocalTripyColors.current

/** Thème de l'app : clair ou sombre selon le réglage du téléphone (pas de couleurs dynamiques). */
@Composable
fun TripyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTripyColors provides if (darkTheme) DarkTripyColors else LightTripyColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}

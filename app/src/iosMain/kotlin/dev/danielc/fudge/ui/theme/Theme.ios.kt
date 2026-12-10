@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package dev.danielc.fudge.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalTonalElevationEnabled
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.cinterop.DoubleVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.UIKit.UIAccessibilityContrastHigh
import platform.UIKit.UIColor
import platform.UIKit.UITraitCollection
import platform.UIKit.UIUserInterfaceStyle.UIUserInterfaceStyleDark
import platform.UIKit.UIUserInterfaceStyle.UIUserInterfaceStyleLight
import platform.UIKit.labelColor
import platform.UIKit.resolvedColorWithTraitCollection
import platform.UIKit.secondaryLabelColor
import platform.UIKit.secondarySystemGroupedBackgroundColor
import platform.UIKit.separatorColor
import platform.UIKit.systemBlueColor
import platform.UIKit.systemGroupedBackgroundColor
import platform.UIKit.systemRedColor
import platform.UIKit.tertiarySystemFillColor
import platform.UIKit.tertiarySystemGroupedBackgroundColor

private fun UIColor.toComposeColor(traits: UITraitCollection): Color = memScoped {
    val red = alloc<DoubleVar>()
    val green = alloc<DoubleVar>()
    val blue = alloc<DoubleVar>()
    val alpha = alloc<DoubleVar>()
    resolvedColorWithTraitCollection(traits).getRed(red.ptr, green.ptr, blue.ptr, alpha.ptr)
    Color(red.value.toFloat(), green.value.toFloat(), blue.value.toFloat(), alpha.value.toFloat())
}

private fun iosColorScheme(darkTheme: Boolean): ColorScheme {
    val traits = UITraitCollection.traitCollectionWithUserInterfaceStyle(
        if (darkTheme) UIUserInterfaceStyleDark else UIUserInterfaceStyleLight
    )
    val background = UIColor.systemGroupedBackgroundColor.toComposeColor(traits)
    val surface = UIColor.secondarySystemGroupedBackgroundColor.toComposeColor(traits)
    val field = UIColor.tertiarySystemGroupedBackgroundColor.toComposeColor(traits)
    val primary = UIColor.systemBlueColor.toComposeColor(traits)
    val label = UIColor.labelColor.toComposeColor(traits)
    val secondaryLabel = UIColor.secondaryLabelColor.toComposeColor(traits)
    val separator = UIColor.separatorColor.toComposeColor(traits)
    val errorTraits = UITraitCollection.traitCollectionWithTraitsFromCollections(
        listOf(traits, UITraitCollection.traitCollectionWithAccessibilityContrast(UIAccessibilityContrastHigh))
    )
    val systemRed = UIColor.systemRedColor.toComposeColor(errorTraits)
    // The light system red needs a darker shade for body text on a light surface.
    val error = if (darkTheme) systemRed else label.copy(alpha = 0.14f).compositeOver(systemRed)
    val fill = UIColor.tertiarySystemFillColor.toComposeColor(traits)
    val scheme = if (darkTheme) darkColorScheme() else lightColorScheme()

    return scheme.copy(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = fill,
        onPrimaryContainer = label,
        inversePrimary = primary,
        secondary = primary,
        onSecondary = Color.White,
        secondaryContainer = fill,
        onSecondaryContainer = label,
        tertiary = primary,
        onTertiary = Color.White,
        tertiaryContainer = fill,
        onTertiaryContainer = label,
        background = background,
        onBackground = label,
        surface = surface,
        onSurface = label,
        surfaceVariant = field,
        onSurfaceVariant = secondaryLabel,
        surfaceTint = Color.Transparent,
        inverseSurface = label,
        inverseOnSurface = surface,
        error = error,
        onError = surface,
        // Material infers foreground colors by matching the container color.
        errorContainer = error.copy(alpha = 0.04f).compositeOver(surface),
        onErrorContainer = error,
        outline = separator,
        outlineVariant = separator,
        surfaceBright = surface,
        surfaceDim = background,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface,
    )
}

private fun systemText(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.Default,
    fontSize = size.sp,
    lineHeight = height.sp,
    fontWeight = weight,
)

private val iosTypography = Typography(
    displayLarge = systemText(34, 41, FontWeight.Bold),
    displayMedium = systemText(28, 34, FontWeight.Bold),
    displaySmall = systemText(22, 28, FontWeight.Bold),
    headlineLarge = systemText(34, 41, FontWeight.Bold),
    headlineMedium = systemText(28, 34, FontWeight.Bold),
    headlineSmall = systemText(22, 28, FontWeight.Bold),
    titleLarge = systemText(34, 41, FontWeight.Bold),
    titleMedium = systemText(17, 22, FontWeight.SemiBold),
    titleSmall = systemText(15, 20, FontWeight.SemiBold),
    bodyLarge = systemText(17, 22),
    bodyMedium = systemText(17, 22),
    bodySmall = systemText(13, 18),
    labelLarge = systemText(17, 22, FontWeight.SemiBold),
    labelMedium = systemText(15, 20),
    labelSmall = systemText(13, 18),
)

@Composable
actual fun FudgeTheme(darkTheme: Boolean, dynamicColor: Boolean, content: @Composable () -> Unit) {
    val colors = remember(darkTheme) { iosColorScheme(darkTheme) }
    CompositionLocalProvider(LocalTonalElevationEnabled provides false) {
        MaterialTheme(
            colorScheme = colors,
            typography = iosTypography,
            shapes = Shapes(medium = RoundedCornerShape(10.dp)),
            content = content,
        )
    }
}

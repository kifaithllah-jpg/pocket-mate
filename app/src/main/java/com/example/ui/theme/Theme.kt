package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PocketMateSemanticColors(
    val mint: Color,
    val onMint: Color,
    val mintContainer: Color,
    val onMintContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val cardBorder: Color,
    val upiBadgeBg: Color,
    val upiBadgeText: Color
)

val LocalPocketMateColors = staticCompositionLocalOf {
    PocketMateSemanticColors(
        mint = MintEmerald600,
        onMint = Color.White,
        mintContainer = MintEmerald50,
        onMintContainer = MintEmerald700,
        warning = AmberWarning500,
        warningContainer = AmberWarning50,
        onWarningContainer = AmberWarning800,
        danger = RoseAlert600,
        dangerContainer = RoseAlert50,
        onDangerContainer = RoseAlert600,
        heroStart = Slate900,
        heroMid = BrandIndigo950,
        heroEnd = Color(0xFF312E81),
        cardBorder = Slate200,
        upiBadgeBg = BrandIndigo50,
        upiBadgeText = BrandIndigo700
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BrandIndigo600,
    onPrimary = Color.White,
    primaryContainer = BrandIndigo100,
    onPrimaryContainer = BrandIndigo700,
    secondary = MintEmerald600,
    onSecondary = Color.White,
    secondaryContainer = MintEmerald100,
    onSecondaryContainer = MintEmerald700,
    tertiary = AmberWarning500,
    onTertiary = Slate950,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate300,
    error = RoseAlert600,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandIndigo400,
    onPrimary = Slate950,
    primaryContainer = BrandIndigo950,
    onPrimaryContainer = BrandIndigo200,
    secondary = MintEmerald400,
    onSecondary = Slate950,
    secondaryContainer = MintEmerald950,
    onSecondaryContainer = MintEmerald300,
    tertiary = AmberWarning400,
    onTertiary = Slate950,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate300,
    outline = Slate700,
    outlineVariant = Slate600,
    error = RoseAlert400,
    onError = Slate950
)

private val LightSemanticColors = PocketMateSemanticColors(
    mint = MintEmerald600,
    onMint = Color.White,
    mintContainer = MintEmerald50,
    onMintContainer = MintEmerald700,
    warning = AmberWarning500,
    warningContainer = AmberWarning50,
    onWarningContainer = AmberWarning800,
    danger = RoseAlert600,
    dangerContainer = RoseAlert50,
    onDangerContainer = RoseAlert600,
    heroStart = Slate900,
    heroMid = BrandIndigo950,
    heroEnd = Color(0xFF312E81),
    cardBorder = Slate200,
    upiBadgeBg = BrandIndigo50,
    upiBadgeText = BrandIndigo700
)

private val DarkSemanticColors = PocketMateSemanticColors(
    mint = MintEmerald400,
    onMint = Slate950,
    mintContainer = MintEmerald950,
    onMintContainer = MintEmerald300,
    warning = AmberWarning400,
    warningContainer = AmberWarning950,
    onWarningContainer = AmberWarning400,
    danger = RoseAlert400,
    dangerContainer = RoseAlert950,
    onDangerContainer = RoseAlert300,
    heroStart = BrandIndigo600,
    heroMid = BrandIndigo700,
    heroEnd = Color(0xFF6D28D9),
    cardBorder = Slate700,
    upiBadgeBg = BrandIndigo950,
    upiBadgeText = BrandIndigo200
)

private val PocketMateShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PocketMateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalPocketMateColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PocketMateTypography,
            shapes = PocketMateShapes,
            content = content
        )
    }
}

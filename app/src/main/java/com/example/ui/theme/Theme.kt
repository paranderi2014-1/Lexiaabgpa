package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class LexiaExtendedColors(
    val isDark: Boolean,
    val bg: Color,
    val card: Color,
    val topbar: Color,
    val ink: Color,
    val heading: Color,
    val muted: Color,
    val line: Color,
    val inputBorder: Color,
    val hoverBorder: Color,
    val gold: Color,
    val eyebrowGold: Color,
    val primaryBtnBg: Color,
    val primaryBtnText: Color,
    val silverGradStart: Color,
    val silverGradEnd: Color,
    val silverBtnText: Color,
    val softSurface: Color,
    val softBtnInk: Color,
    val metricIconBg: Color,
    val metricIconInk: Color,
    val tabActiveBg: Color,
    val tabActiveInk: Color,
    val tabInactiveInk: Color,
    val avatarBg: Color,
    val avatarInk: Color,
    val inputBg: Color,
    val fieldLabel: Color,
    val chatboxBg: Color,
    val aiBubbleBg: Color,
    val userBubbleBg: Color,
    val userBubbleInk: Color,
    val calloutBg: Color,
    val calloutInk: Color,
    val tagNeutralBg: Color,
    val tagNeutralInk: Color,
    val tagGreenBg: Color,
    val tagGreenInk: Color,
    val tagRedBg: Color,
    val tagRedInk: Color,
    val tagGoldBg: Color,
    val tagGoldInk: Color,
    val visualScrimStart: Color,
    val visualScrimMid: Color,
    val visualScrimEnd: Color,
    val visualEyebrow: Color,
    val featureScrimBottom: Color,
    val featureScrimTop: Color
)

private val LightLexiaColors = LexiaExtendedColors(
    isDark = false,
    bg = LightBg,
    card = LightCard,
    topbar = LightTopbar,
    ink = LightInk,
    heading = LightInk,
    muted = LightMuted,
    line = LightLine,
    inputBorder = LightLine,
    hoverBorder = LightHoverBorder,
    gold = LightGold,
    eyebrowGold = LightEyebrowGold,
    primaryBtnBg = LightPrimaryBtn,
    primaryBtnText = LightPrimaryBtnText,
    silverGradStart = LightSilverGradStart,
    silverGradEnd = LightSilverGradEnd,
    silverBtnText = LightPrimaryBtn,
    softSurface = LightSoftSurface,
    softBtnInk = LightSoftBtnInk,
    metricIconBg = LightMetricIconBg,
    metricIconInk = LightMetricIconInk,
    tabActiveBg = LightTabActive,
    tabActiveInk = PureWhite,
    tabInactiveInk = LightMuted,
    avatarBg = LightAvatarBg,
    avatarInk = LightAvatarInk,
    inputBg = LightInputBg,
    fieldLabel = LightFieldLabel,
    chatboxBg = LightChatboxBg,
    aiBubbleBg = LightAiBubbleBg,
    userBubbleBg = LightUserBubbleBg,
    userBubbleInk = PureWhite,
    calloutBg = LightCalloutBg,
    calloutInk = LightCalloutInk,
    tagNeutralBg = LightTagNeutralBg,
    tagNeutralInk = LightTagNeutralInk,
    tagGreenBg = LightTagGreenBg,
    tagGreenInk = LightTagGreenInk,
    tagRedBg = LightTagRedBg,
    tagRedInk = LightTagRedInk,
    tagGoldBg = LightTagGoldBg,
    tagGoldInk = LightTagGoldInk,
    visualScrimStart = LightVisualScrimStart,
    visualScrimMid = LightVisualScrimMid,
    visualScrimEnd = LightVisualScrimEnd,
    visualEyebrow = LightVisualEyebrow,
    featureScrimBottom = LightFeatureScrimBottom,
    featureScrimTop = LightFeatureScrimTop
)

private val DarkLexiaColors = LexiaExtendedColors(
    isDark = true,
    bg = DarkBg,
    card = DarkCard,
    topbar = DarkTopbar,
    ink = DarkInk,
    heading = DarkHeading,
    muted = DarkMuted,
    line = DarkLine,
    inputBorder = DarkInputBorder,
    hoverBorder = DarkGold,
    gold = DarkGold,
    eyebrowGold = DarkEyebrowGold,
    primaryBtnBg = DarkSilverGradStart,
    primaryBtnText = DarkPrimaryBtnText,
    silverGradStart = DarkSilverGradStart,
    silverGradEnd = DarkSilverGradEnd,
    silverBtnText = DarkPrimaryBtnText,
    softSurface = DarkSoftSurface,
    softBtnInk = DarkInk,
    metricIconBg = DarkSoftSurface,
    metricIconInk = DarkMetricIconInk,
    tabActiveBg = DarkTabActiveBg,
    tabActiveInk = DarkTabActiveInk,
    tabInactiveInk = DarkTabInactiveInk,
    avatarBg = DarkAvatarBg,
    avatarInk = DarkAvatarInk,
    inputBg = DarkInputBg,
    fieldLabel = DarkMuted,
    chatboxBg = DarkChatboxBg,
    aiBubbleBg = DarkAiBubbleBg,
    userBubbleBg = DarkUserBubbleBg,
    userBubbleInk = PureWhite,
    calloutBg = DarkCalloutBg,
    calloutInk = DarkCalloutInk,
    tagNeutralBg = DarkTagNeutralBg,
    tagNeutralInk = DarkTagNeutralInk,
    tagGreenBg = DarkTagGreenBg,
    tagGreenInk = DarkTagGreenInk,
    tagRedBg = DarkTagRedBg,
    tagRedInk = DarkTagRedInk,
    tagGoldBg = DarkTagGoldBg,
    tagGoldInk = DarkTagGoldInk,
    visualScrimStart = DarkVisualScrimStart,
    visualScrimMid = DarkVisualScrimMid,
    visualScrimEnd = DarkVisualScrimEnd,
    visualEyebrow = DarkVisualEyebrow,
    featureScrimBottom = DarkFeatureScrimBottom,
    featureScrimTop = DarkFeatureScrimTop
)

val LocalLexiaColors = staticCompositionLocalOf { LightLexiaColors }

object LexiaTheme {
    val colors: LexiaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalLexiaColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryBtn,
    onPrimary = LightPrimaryBtnText,
    primaryContainer = LightSoftSurface,
    onPrimaryContainer = LightInk,
    secondary = LightGold,
    onSecondary = PureWhite,
    secondaryContainer = LightCalloutBg,
    onSecondaryContainer = LightCalloutInk,
    tertiary = LightEyebrowGold,
    onTertiary = PureWhite,
    background = LightBg,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightSoftSurface,
    onSurfaceVariant = LightMuted,
    surfaceContainer = LightCard,
    surfaceContainerLow = LightBg,
    surfaceContainerHigh = LightCard,
    surfaceContainerHighest = LightSoftSurface,
    outline = LightLine,
    outlineVariant = LightLine,
    error = LightTagRedInk,
    onError = PureWhite,
    errorContainer = LightTagRedBg,
    onErrorContainer = LightTagRedInk
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTabActiveBg,
    onPrimary = DarkPrimaryBtnText,
    primaryContainer = DarkSoftSurface,
    onPrimaryContainer = DarkInk,
    secondary = DarkGold,
    onSecondary = DarkGoldBtnText,
    secondaryContainer = DarkCalloutBg,
    onSecondaryContainer = DarkCalloutInk,
    tertiary = DarkEyebrowGold,
    onTertiary = DarkGoldBtnText,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkSoftSurface,
    onSurfaceVariant = DarkMuted,
    surfaceContainer = DarkCard,
    surfaceContainerLow = DarkBg,
    surfaceContainerHigh = DarkCard,
    surfaceContainerHighest = DarkSoftSurface,
    outline = DarkLine,
    outlineVariant = DarkInputBorder,
    error = DarkTagRedInk,
    onError = Color(0xFF3E161D),
    errorContainer = DarkTagRedBg,
    onErrorContainer = DarkTagRedInk
)

private val LexiaPyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun LexIAParaguayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkLexiaColors else LightLexiaColors

    val view = LocalView.current
    val isInspection = LocalInspectionMode.current
    if (!view.isInEditMode && !isInspection) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalLexiaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LexIATypography,
            shapes = LexiaPyShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// LexIAParaguay — Sistema Visual Dual (Modo Claro Pergamino & Modo Oscuro Navy)
// Referencia exacta: LexIAParaguay_web_modo_claro_oscuro-1.html
// ============================================================================

// --- Modo Claro (Pergamino cálido, marfil, expreso y oro champagne) ---
val LightBg = Color(0xFFF2EDE3)
val LightCard = Color(0xFFFBF8F2)
val LightTopbar = Color(0xF0FBF8F2)
val LightInk = Color(0xFF24221E)
val LightMuted = Color(0xFF6B6358)
val LightLine = Color(0xFFD9CFBC)
val LightHoverBorder = Color(0xFFB99B6B)
val LightGold = Color(0xFFA9854F)
val LightEyebrowGold = Color(0xFF9A7541)

val LightPrimaryBtn = Color(0xFF292722)
val LightPrimaryBtnText = Color(0xFFF7F1E7)
val LightTabActive = Color(0xFF302C26)
val LightSilverGradStart = Color(0xFFF8F4EC)
val LightSilverGradEnd = Color(0xFFD9CFBC)
val LightSoftSurface = Color(0xFFEEE7DC)
val LightSoftBtnInk = Color(0xFF383229)
val LightMetricIconBg = Color(0xFFEEE5D7)
val LightMetricIconInk = Color(0xFF55452E)
val LightAvatarBg = Color(0xFFE6DCCB)
val LightAvatarInk = Color(0xFF3A3022)

val LightInputBg = Color(0xFFFFFDF9)
val LightFieldLabel = Color(0xFF554C40)
val LightChatboxBg = Color(0xFFF7F2E9)
val LightAiBubbleBg = Color(0xFFFFFDF9)
val LightUserBubbleBg = Color(0xFF302C26)
val LightCalloutBg = Color(0xFFF3EAD8)
val LightCalloutInk = Color(0xFF6F5935)

val LightTagNeutralBg = Color(0xFFEEE7DC)
val LightTagNeutralInk = Color(0xFF5D5140)
val LightTagGreenBg = Color(0xFFE7F5EF)
val LightTagGreenInk = Color(0xFF177457)
val LightTagRedBg = Color(0xFFFFF0EF)
val LightTagRedInk = Color(0xFFB34C4C)
val LightTagGoldBg = Color(0xFFF4EAD5)
val LightTagGoldInk = Color(0xFF87672B)

val LightVisualScrimStart = Color(0xEB1C1B19)
val LightVisualScrimMid = Color(0xAD2D2821)
val LightVisualScrimEnd = Color(0x142D2821)
val LightVisualEyebrow = Color(0xFFE1C99D)
val LightFeatureScrimBottom = Color(0xEF1C1B19)
val LightFeatureScrimTop = Color(0x182D2821)

// --- Modo Oscuro (Azul marino corporativo, plata cromada y oro champagne) ---
val DarkBg = Color(0xFF071A33)
val DarkCard = Color(0xFF102C4E)
val DarkTopbar = Color(0xF0081A38)
val DarkInk = Color(0xFFE8EEF5)
val DarkHeading = Color(0xFFEDF3F9)
val DarkMuted = Color(0xFFA9BACD)
val DarkLine = Color(0xFF294766)
val DarkInputBorder = Color(0xFF35516E)
val DarkGold = Color(0xFFC6A664)
val DarkEyebrowGold = Color(0xFFD7C18E)

val DarkSilverGradStart = Color(0xFFE6EDF5)
val DarkSilverGradEnd = Color(0xFFB8C8D9)
val DarkPrimaryBtnText = Color(0xFF0B2350)
val DarkTabActiveBg = Color(0xFFD6E1EC)
val DarkTabActiveInk = Color(0xFF102C4E)
val DarkTabInactiveInk = Color(0xFFB6C9DD)
val DarkGoldBtnText = Color(0xFF10243B)
val DarkSoftSurface = Color(0xFF1B3E60)
val DarkMetricIconInk = Color(0xFFC5D7E9)
val DarkAvatarBg = Color(0xFFDBE4EE)
val DarkAvatarInk = Color(0xFF183452)

val DarkInputBg = Color(0xFF0B203A)
val DarkChatboxBg = Color(0xFF091E37)
val DarkAiBubbleBg = Color(0xFF102C4E)
val DarkUserBubbleBg = Color(0xFF1B4773)
val DarkCalloutBg = Color(0xFF302B20)
val DarkCalloutInk = Color(0xFFE1CC94)

val DarkTagNeutralBg = Color(0xFF1B3E60)
val DarkTagNeutralInk = Color(0xFFD3E0ED)
val DarkTagGreenBg = Color(0xFF153E39)
val DarkTagGreenInk = Color(0xFF9BE0C6)
val DarkTagRedBg = Color(0xFF512E35)
val DarkTagRedInk = Color(0xFFFFC0C0)
val DarkTagGoldBg = Color(0xFF4A402C)
val DarkTagGoldInk = Color(0xFFF0D69B)

val DarkVisualScrimStart = Color(0xF0041123)
val DarkVisualScrimMid = Color(0xB8071A33)
val DarkVisualScrimEnd = Color(0x1A071A33)
val DarkVisualEyebrow = Color(0xFFD6C18F)
val DarkFeatureScrimBottom = Color(0xEF06182F)
val DarkFeatureScrimTop = Color(0x1806182F)

// --- Acentos compartidos ---
val SilverLineStart = Color(0xFFD9E0E8)
val SilverLineEnd = Color(0xFF9BA9B9)

// --- Compatibilidad de nombres base y estados procesales ---
val NavyPrimary = DarkBg
val NavySecondary = DarkCard
val ChromeSilver = Color(0xFFB8C2CE)
val PureWhite = Color(0xFFFFFFFF)

val StatusPending = Color(0xFFD97706)   // Ámbar legible - En Trámite
val StatusJudgment = Color(0xFF3B82F6)  // Azul - Autos p/ Sentencia
val StatusAppeal = Color(0xFF8B5CF6)    // Púrpura - En Apelación
val StatusUrgent = Color(0xFFC65353)    // Rojo institucional HTML (--red)
val StatusResolved = Color(0xFF18866A)  // Verde institucional HTML (--green)

val AlertRedBg = LightTagRedBg
val AlertRedDeep = LightTagRedInk
val AlertRedMid = LightTagRedInk
val VaultGreenBg = LightTagGreenBg
val VaultGreenDeep = LightTagGreenInk
val VaultGreenMid = LightTagGreenInk

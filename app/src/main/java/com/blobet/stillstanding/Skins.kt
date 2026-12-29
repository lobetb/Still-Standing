package com.blobet.stillstanding

import androidx.annotation.StringRes
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class SkinId(val key: String, @param:StringRes val label: Int) {
    NORMAL("normal", R.string.skin_normal),
    SCIFI("scifi", R.string.skin_scifi),
    STEAMPUNK("steampunk", R.string.skin_steampunk),
    FUTURISTIC("futuristic", R.string.skin_futuristic),
    MEDIEVAL("medieval", R.string.skin_medieval);

    companion object {
        fun fromKey(key: String?) = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

/** Colours, type and shapes of a skin. Its drawings live in SkinDrawing.kt and HpDisplay.kt. */
class Skin(
    val id: SkinId,
    val dark: Boolean,
    val background: Color,
    val backgroundEdge: Color,
    val panel: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color,
    val heal: Color,
    val onHeal: Color,
    val damage: Color,
    val onDamage: Color,
    val skull: Color,
    val font: FontFamily,
    val numberFont: FontFamily = font,
    val numberWeight: FontWeight = FontWeight.Bold,
    val labelWeight: FontWeight = FontWeight.SemiBold,
    val buttonShape: Shape,
    val panelShape: Shape,
)

private val condensed = FontFamily(
    Font(DeviceFontFamilyName("sans-serif-condensed"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif-condensed"), FontWeight.Bold),
)
private val light = FontFamily(
    Font(DeviceFontFamilyName("sans-serif-light"), FontWeight.Light),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif-medium"), FontWeight.Medium),
)

private val normalLight = Skin(
    id = SkinId.NORMAL, dark = false,
    background = Color(0xFFF2F4F6), backgroundEdge = Color(0xFFF2F4F6), panel = Color(0xFFFFFFFF),
    ink = Color(0xFF18222C), muted = Color(0xFF56636F), line = Color(0xFFD3DAE0),
    accent = Color(0xFF22303C), onAccent = Color(0xFFFFFFFF),
    heal = Color(0xFF1A7F4E), onHeal = Color(0xFFFFFFFF),
    damage = Color(0xFFC4323A), onDamage = Color(0xFFFFFFFF),
    skull = Color(0xFFBCC6CF),
    font = FontFamily.SansSerif,
    buttonShape = RoundedCornerShape(18.dp), panelShape = RoundedCornerShape(20.dp),
)

private val normalDark = Skin(
    id = SkinId.NORMAL, dark = true,
    background = Color(0xFF12181E), backgroundEdge = Color(0xFF12181E), panel = Color(0xFF1D262E),
    ink = Color(0xFFEAF0F4), muted = Color(0xFF9DABB7), line = Color(0xFF35424E),
    accent = Color(0xFFDCE6EE), onAccent = Color(0xFF18222C),
    heal = Color(0xFF56C98D), onHeal = Color(0xFF06291A),
    damage = Color(0xFFF0787C), onDamage = Color(0xFF3B0A0D),
    skull = Color(0xFF4A5865),
    font = FontFamily.SansSerif,
    buttonShape = RoundedCornerShape(18.dp), panelShape = RoundedCornerShape(20.dp),
)

/** Old starship terminal: phosphor green on black. */
private val scifi = Skin(
    id = SkinId.SCIFI, dark = true,
    background = Color(0xFF07130E), backgroundEdge = Color(0xFF020504), panel = Color(0xFF0A1A13),
    ink = Color(0xFFA6F7C1), muted = Color(0xFF63B084), line = Color(0xFF1F5A3B),
    accent = Color(0xFF59F093), onAccent = Color(0xFF02140A),
    heal = Color(0xFF59F093), onHeal = Color(0xFF59F093),
    damage = Color(0xFFFF9A3D), onDamage = Color(0xFFFF9A3D),
    skull = Color(0xFF5C3212),
    font = FontFamily.Monospace,
    buttonShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
    panelShape = CutCornerShape(topStart = 18.dp, topEnd = 18.dp),
)

/** Walnut, brass and an enamel dial. */
private val steampunk = Skin(
    id = SkinId.STEAMPUNK, dark = true,
    background = Color(0xFF3A2417), backgroundEdge = Color(0xFF1A0F08), panel = Color(0xFF2E1C11),
    ink = Color(0xFFF3E2BE), muted = Color(0xFFC7A97A), line = Color(0xFF7D5C2E),
    accent = Color(0xFFD3A24A), onAccent = Color(0xFF2A1808),
    heal = Color(0xFF5E9C8A), onHeal = Color(0xFF0B211B),
    damage = Color(0xFFC96F45), onDamage = Color(0xFF2B0E04),
    skull = Color(0xFFBF9C63),
    font = condensed, numberFont = FontFamily.Serif, labelWeight = FontWeight.Bold,
    buttonShape = RoundedCornerShape(10.dp), panelShape = RoundedCornerShape(12.dp),
)

/** Bright, weightless glass. */
private val futuristic = Skin(
    id = SkinId.FUTURISTIC, dark = false,
    background = Color(0xFFF3F5FF), backgroundEdge = Color(0xFFD9E3FA), panel = Color(0xFFF7F9FF),
    ink = Color(0xFF1B1F4B), muted = Color(0xFF555C8C), line = Color(0xFFBFCBEE),
    accent = Color(0xFF4A3CF0), onAccent = Color(0xFFFFFFFF),
    heal = Color(0xFF00707F), onHeal = Color(0xFF00707F),
    damage = Color(0xFFC01F6E), onDamage = Color(0xFFC01F6E),
    skull = Color(0xFFC2B8F3),
    font = light, numberWeight = FontWeight.Light, labelWeight = FontWeight.Medium,
    buttonShape = RoundedCornerShape(percent = 50), panelShape = RoundedCornerShape(32.dp),
)

/** Parchment, crimson and gold leaf. */
private val medieval = Skin(
    id = SkinId.MEDIEVAL, dark = false,
    background = Color(0xFFEFDFB8), backgroundEdge = Color(0xFFCDB07A), panel = Color(0xFFF3E6C6),
    ink = Color(0xFF38200F), muted = Color(0xFF6A4A2A), line = Color(0xFFA9853F),
    accent = Color(0xFF5A3518), onAccent = Color(0xFFF8EBCB),
    heal = Color(0xFF3F5F2C), onHeal = Color(0xFFF8EBCB),
    damage = Color(0xFF8C1C1C), onDamage = Color(0xFFF8EBCB),
    skull = Color(0xFF87684A),
    font = FontFamily.Serif,
    buttonShape = CutCornerShape(10.dp), panelShape = CutCornerShape(14.dp),
)

fun skinOf(id: SkinId, systemDark: Boolean): Skin = when (id) {
    SkinId.NORMAL -> if (systemDark) normalDark else normalLight
    SkinId.SCIFI -> scifi
    SkinId.STEAMPUNK -> steampunk
    SkinId.FUTURISTIC -> futuristic
    SkinId.MEDIEVAL -> medieval
}

val LocalSkin = staticCompositionLocalOf { normalLight }

private fun Skin.colorScheme(): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = onAccent,
        secondary = accent, onSecondary = onAccent,
        background = background, onBackground = ink,
        surface = panel, onSurface = ink,
        surfaceVariant = panel, onSurfaceVariant = muted,
        surfaceContainerLowest = panel, surfaceContainerLow = panel, surfaceContainer = panel,
        surfaceContainerHigh = panel, surfaceContainerHighest = panel,
        outline = muted, outlineVariant = line,
        error = damage,
    )
}

private fun Typography.with(font: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = font)
    return Typography(
        displayLarge.f(), displayMedium.f(), displaySmall.f(),
        headlineLarge.f(), headlineMedium.f(), headlineSmall.f(),
        titleLarge.f(), titleMedium.f(), titleSmall.f(),
        bodyLarge.f(), bodyMedium.f(), bodySmall.f(),
        labelLarge.f(), labelMedium.f(), labelSmall.f(),
    )
}

@Composable
fun SkinTheme(skin: Skin, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkin provides skin) {
        MaterialTheme(
            colorScheme = skin.colorScheme(),
            typography = Typography().with(skin.font),
            shapes = Shapes(),
            content = content,
        )
    }
}

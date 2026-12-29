package com.blobet.stillstanding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Full-screen backdrop; the content stays clear of the system bars and the keyboard. */
@Composable
fun SkinBackground(content: @Composable BoxScope.() -> Unit) {
    val skin = LocalSkin.current
    Box(Modifier.fillMaxSize().drawBehind { drawBackdrop(skin) }) {
        CompositionLocalProvider(LocalContentColor provides skin.ink) {
            Box(Modifier.fillMaxSize().safeDrawingPadding(), content = content)
        }
    }
}

fun DrawScope.drawBackdrop(skin: Skin) {
    val radius = size.maxDimension * 0.75f
    when (skin.id) {
        SkinId.NORMAL -> drawRect(skin.background)

        SkinId.SCIFI -> {
            drawRect(Brush.radialGradient(listOf(skin.background, skin.backgroundEdge), center, radius))
            val step = 4.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawLine(skin.accent.copy(alpha = 0.045f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                y += step
            }
        }

        SkinId.STEAMPUNK -> {
            drawRect(Brush.radialGradient(listOf(skin.background, skin.backgroundEdge), center, radius))
            val r = size.minDimension * 0.36f
            val brass = skin.accent.copy(alpha = 0.13f)
            drawGear(Offset(size.width * 0.04f, size.height * 0.10f), r, 16, brass, 0f)
            drawGear(Offset(size.width * 0.98f, size.height * 0.52f), r * 0.8f, 13, brass, 8f)
            drawGear(Offset(size.width * 0.10f, size.height * 0.97f), r * 0.65f, 11, brass, 4f)
        }

        SkinId.FUTURISTIC -> {
            drawRect(Brush.verticalGradient(listOf(skin.background, skin.backgroundEdge)))
            glow(Color(0xFFB9A8FF), Offset(size.width * 0.1f, size.height * 0.12f), size.minDimension * 0.8f)
            glow(Color(0xFF8FE6F2), Offset(size.width * 0.95f, size.height * 0.62f), size.minDimension * 0.8f)
        }

        SkinId.MEDIEVAL ->
            drawRect(Brush.radialGradient(listOf(skin.background, skin.background, skin.backgroundEdge), center, radius))
    }
}

private fun DrawScope.glow(color: Color, at: Offset, radius: Float) = drawCircle(
    Brush.radialGradient(listOf(color.copy(alpha = 0.45f), color.copy(alpha = 0f)), at, radius), radius, at,
)

private fun DrawScope.drawGear(at: Offset, radius: Float, teeth: Int, color: Color, angle: Float) {
    val path = Path().apply {
        fillType = PathFillType.EvenOdd
        val step = 2 * PI / teeth
        fun point(r: Float, a: Double) = Offset(at.x + r * cos(a).toFloat(), at.y + r * sin(a).toFloat())
        for (i in 0 until teeth) {
            val a = i * step
            val corners = listOf(
                point(radius * 0.84f, a), point(radius, a + step * 0.12),
                point(radius, a + step * 0.42), point(radius * 0.84f, a + step * 0.54),
            )
            corners.forEachIndexed { n, p -> if (i == 0 && n == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        close()
        addOval(androidx.compose.ui.geometry.Rect(at, radius * 0.62f))
    }
    rotate(angle, at) {
        drawPath(path, color)
        for (i in 0 until 5) rotate(i * 72f, at) {
            val w = radius * 0.13f
            drawRect(color, Offset(at.x - w / 2, at.y - radius * 0.64f), Size(w, radius * 0.46f))
        }
        drawCircle(color, radius * 0.18f, at)
    }
}

enum class ButtonKind { DAMAGE, HEAL, PRIMARY, QUIET }

private class ButtonLook(val fill: Brush, val content: Color, val border: BorderStroke?)

private fun metal(color: Color) = Brush.verticalGradient(
    listOf(lerp(color, Color.White, 0.30f), color, lerp(color, Color.Black, 0.22f)),
)

private fun Skin.look(kind: ButtonKind): ButtonLook {
    val (color, onColor) = when (kind) {
        ButtonKind.DAMAGE -> damage to onDamage
        ButtonKind.HEAL -> heal to onHeal
        ButtonKind.PRIMARY -> accent to onAccent
        ButtonKind.QUIET -> return when (id) {
            SkinId.STEAMPUNK, SkinId.SCIFI -> ButtonLook(SolidColor(panel), ink, BorderStroke(1.dp, line))
            SkinId.FUTURISTIC -> ButtonLook(SolidColor(Color.White.copy(alpha = 0.55f)), ink, BorderStroke(1.dp, line))
            else -> ButtonLook(SolidColor(panel), ink, BorderStroke(1.dp, line))
        }
    }
    return when (id) {
        SkinId.NORMAL -> ButtonLook(SolidColor(color), onColor, null)
        SkinId.SCIFI ->
            if (kind == ButtonKind.PRIMARY) ButtonLook(SolidColor(color), onColor, null)
            else ButtonLook(SolidColor(color.copy(alpha = 0.12f)), onColor, BorderStroke(1.5.dp, color))
        SkinId.STEAMPUNK -> ButtonLook(metal(color), onColor, BorderStroke(1.5.dp, lerp(color, Color.Black, 0.55f)))
        SkinId.FUTURISTIC ->
            if (kind == ButtonKind.PRIMARY) ButtonLook(SolidColor(color), onColor, null)
            else ButtonLook(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.55f))),
                onColor, BorderStroke(1.dp, color.copy(alpha = 0.35f)),
            )
        SkinId.MEDIEVAL -> ButtonLook(SolidColor(color), onColor, BorderStroke(2.dp, line))
    }
}

/** The one button of the app, dressed by the current skin. */
@Composable
fun SkinButton(
    kind: ButtonKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val skin = LocalSkin.current
    val look = skin.look(if (selected) ButtonKind.PRIMARY else kind)
    val rivets = skin.id == SkinId.STEAMPUNK && (kind == ButtonKind.DAMAGE || kind == ButtonKind.HEAL)
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(skin.buttonShape)
            .background(look.fill)
            .then(if (look.border != null) Modifier.border(look.border, skin.buttonShape) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .drawBehind { if (rivets) drawRivets(look.content) }
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides look.content,
            LocalTextStyle provides MaterialTheme.typography.titleMedium.copy(fontWeight = skin.labelWeight),
        ) { content() }
    }
}

private fun DrawScope.drawRivets(color: Color) {
    val inset = 10.dp.toPx()
    for (x in listOf(inset, size.width - inset)) for (y in listOf(inset, size.height - inset)) {
        drawCircle(color.copy(alpha = 0.65f), 3.dp.toPx(), Offset(x, y))
        drawCircle(Color.White.copy(alpha = 0.45f), 1.dp.toPx(), Offset(x - 1.dp.toPx(), y - 1.dp.toPx()))
    }
}

/** Double gold rule used to frame the medieval screen. */
fun Modifier.skinFrame(skin: Skin): Modifier =
    if (skin.id != SkinId.MEDIEVAL) this else drawBehind {
        for ((inset, width) in listOf(6.dp to 2.dp, 11.dp to 1.dp)) {
            val i = inset.toPx()
            drawRect(skin.line, Offset(i, i), Size(size.width - 2 * i, size.height - 2 * i), style = Stroke(width.toPx()))
        }
        val i = 8.5.dp.toPx()
        val d = 9.dp.toPx()
        for (x in listOf(i, size.width - i)) for (y in listOf(i, size.height - i)) {
            rotate(45f, Offset(x, y)) {
                drawRect(skin.damage, Offset(x - d / 2, y - d / 2), Size(d, d))
                drawRect(skin.line, Offset(x - d / 2, y - d / 2), Size(d, d), style = Stroke(1.5.dp.toPx()))
            }
        }
    }

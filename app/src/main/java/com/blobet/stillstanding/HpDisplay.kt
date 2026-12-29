package com.blobet.stillstanding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlin.math.cos
import kotlin.math.sin

private const val SKULL_BEHIND = 0.55f

/** How visible the skull is: fully at 0 HP, then dimmer in the background below 0. */
@Composable
private fun skullStrength(hp: Int, options: SkullOptions): Float {
    val target = when {
        !options.shown || hp > 0 -> 0f
        hp == 0 -> 1f
        else -> SKULL_BEHIND
    }
    val spec = when {
        !options.shown || !options.animated -> snap<Float>()
        target == 0f -> tween(300)
        else -> tween(1600)
    }
    return animateFloatAsState(target, spec, label = "skull").value
}

/**
 * Current HP, drawn as whatever object the skin calls for.
 * [name] is read out before the HP when there are several players.
 */
@Composable
fun HpDisplay(player: Player, skull: SkullOptions, modifier: Modifier = Modifier, name: String? = null) {
    val skin = LocalSkin.current
    val fraction by animateFloatAsState(
        (player.hp.toFloat() / player.baseHp).coerceIn(0f, 1f), tween(350), label = "hp",
    )
    val skullStrength = skullStrength(player.hp, skull)
    val hpStatus = stringResource(R.string.hp_status, player.hp, player.baseHp)
    val status = if (name == null) hpStatus else stringResource(R.string.player_action, name, hpStatus)
    val caption =
        if (player.hp <= 0) stringResource(R.string.fallen) else stringResource(R.string.hp_of, player.baseHp)

    BoxWithConstraints(
        modifier.clearAndSetSemantics {
            contentDescription = status
            liveRegion = LiveRegionMode.Polite
        },
        contentAlignment = Alignment.Center,
    ) {
        val side = min(min(maxWidth, maxHeight), 400.dp)
        // The skull says "fallen" by itself; a blank line keeps the number in place.
        val skullUp = skull.shown && player.hp <= 0
        val shownCaption = (if (skullUp) "" else caption).takeIf { side >= 170.dp }
        if (skin.id == SkinId.SCIFI) {
            SegmentReadout(skin, player.hp, fraction, shownCaption, side, skullStrength)
        } else {
            Box(Modifier.size(side), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    when (skin.id) {
                        SkinId.STEAMPUNK -> drawGauge(skin, fraction)
                        SkinId.FUTURISTIC -> drawLightArc(skin, fraction)
                        SkinId.MEDIEVAL -> drawShield(skin, fraction)
                        else -> drawRing(skin, fraction)
                    }
                    drawSkull(skin.skull, skullStrength, 0.66f)
                }
                val onDial = skin.id == SkinId.STEAMPUNK
                val onShield = skin.id == SkinId.MEDIEVAL
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HpNumber(
                        skin, player.hp, side * (if (onDial) 0.74f else 0.9f),
                        when {
                            onDial -> skin.onAccent
                            onShield -> skin.onDamage
                            else -> skin.ink
                        },
                    )
                    if (shownCaption != null) {
                        Caption(
                            shownCaption, side,
                            when {
                                onDial -> Color(0xFF5E4122)
                                onShield -> skin.onDamage
                                else -> skin.muted
                            },
                        )
                    }
                    if (onShield) Spacer(Modifier.height(side * 0.10f))
                }
            }
        }
    }
}

private fun hpText(hp: Int) = hp.toString().replace('-', '−')

/** Sized from the space available rather than the system font size, so it always fits. */
@Composable
private fun HpNumber(skin: Skin, hp: Int, space: Dp, color: Color) {
    val text = hpText(hp)
    val height = space * minOf(0.40f, 1.05f / text.length)
    val fontSize = with(LocalDensity.current) { height.toSp() }
    Text(
        text,
        color = color, maxLines = 1, softWrap = false,
        style = TextStyle(
            fontFamily = skin.numberFont, fontWeight = skin.numberWeight,
            fontSize = fontSize, lineHeight = fontSize, fontFeatureSettings = "lnum, tnum",
        ),
    )
}

@Composable
private fun Caption(text: String, side: Dp, color: Color, width: Dp = side * 0.56f) {
    val fontSize = with(LocalDensity.current) { (side * 0.058f).coerceAtLeast(13.dp).toSp() }
    Text(
        text, Modifier.width(width),
        color = color, textAlign = TextAlign.Center,
        style = TextStyle(fontFamily = LocalSkin.current.font, fontSize = fontSize, lineHeight = fontSize * 1.2f),
    )
}

private fun DrawScope.arc(brush: Brush, start: Float, sweep: Float, inset: Float, width: Float, cap: StrokeCap) = drawArc(
    brush, start, sweep, false,
    Offset(center.x - size.minDimension / 2 + inset, center.y - size.minDimension / 2 + inset),
    Size(size.minDimension - 2 * inset, size.minDimension - 2 * inset),
    style = Stroke(width, cap = cap),
)

private fun solid(color: Color) = Brush.linearGradient(listOf(color, color))

private fun DrawScope.drawRing(skin: Skin, fraction: Float) {
    val width = size.minDimension * 0.06f
    arc(solid(skin.line), 0f, 360f, width, width, StrokeCap.Butt)
    val color = lerp(skin.damage, skin.heal, ((fraction - 0.2f) / 0.4f).coerceIn(0f, 1f))
    if (fraction > 0f) arc(solid(color), -90f, 360f * fraction, width, width, StrokeCap.Round)
}

private const val GAUGE_START = 135f
private const val GAUGE_SWEEP = 270f

private fun DrawScope.onCircle(radius: Float, degrees: Float): Offset {
    val a = Math.toRadians(degrees.toDouble())
    return Offset(center.x + radius * cos(a).toFloat(), center.y + radius * sin(a).toFloat())
}

/** Pressure gauge: the needle runs round the rim so it never hides the number. */
private fun DrawScope.drawGauge(skin: Skin, fraction: Float) {
    val r = size.minDimension / 2
    val brass = skin.accent
    val shine = Brush.linearGradient(
        listOf(lerp(brass, Color.White, 0.5f), brass, lerp(brass, Color.Black, 0.55f)),
        Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r),
    )
    drawCircle(shine, r)
    drawCircle(lerp(brass, Color.Black, 0.6f), r * 0.90f)
    for (i in 0 until 8) {
        val p = onCircle(r * 0.95f, i * 45f + 22.5f)
        drawCircle(lerp(brass, Color.Black, 0.6f), r * 0.024f, p)
        drawCircle(lerp(brass, Color.White, 0.5f), r * 0.012f, p - Offset(r * 0.005f, r * 0.005f))
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF8EED4), Color(0xFFE3CFA0)), center, r * 0.88f), r * 0.88f)

    // Red danger zone over the first quarter.
    arc(solid(skin.damage.copy(alpha = 0.75f)), GAUGE_START, GAUGE_SWEEP / 4, r * 0.19f, r * 0.05f, StrokeCap.Butt)
    for (i in 0..40) {
        val angle = GAUGE_START + GAUGE_SWEEP * i / 40
        val major = i % 10 == 0
        drawLine(
            skin.onAccent, onCircle(r * 0.84f, angle), onCircle(r * (if (major) 0.72f else 0.79f), angle),
            r * (if (major) 0.02f else 0.009f),
        )
    }
    rotate(GAUGE_START + GAUGE_SWEEP * fraction, center) {
        val needle = Path().apply {
            moveTo(center.x + r * 0.83f, center.y)
            lineTo(center.x + r * 0.58f, center.y - r * 0.045f)
            lineTo(center.x + r * 0.58f, center.y + r * 0.045f)
            close()
        }
        drawPath(needle, Color(0xFF8E2A12))
    }
}

private fun DrawScope.drawLightArc(skin: Skin, fraction: Float) {
    val r = size.minDimension / 2
    drawCircle(Color.White.copy(alpha = 0.45f), r * 0.80f)
    drawCircle(Color.White, r * 0.80f, style = Stroke(1.dp.toPx()))
    val inset = r * 0.08f
    val width = r * 0.035f
    arc(solid(skin.line), GAUGE_START, GAUGE_SWEEP, inset, width, StrokeCap.Round)
    if (fraction <= 0f) return
    val colors = Brush.linearGradient(
        listOf(skin.accent, Color(0xFF00B4C8)),
        Offset(center.x - r, center.y), Offset(center.x + r, center.y),
    )
    arc(colors, GAUGE_START, GAUGE_SWEEP * fraction, inset, width, StrokeCap.Round)
    val tip = onCircle(r - inset, GAUGE_START + GAUGE_SWEEP * fraction)
    drawCircle(skin.accent.copy(alpha = 0.22f), r * 0.075f, tip)
    drawCircle(Color.White, r * 0.040f, tip)
    drawCircle(skin.accent, r * 0.040f, tip, style = Stroke(r * 0.014f))
}

/** Heater shield that drains from the top as HP are lost. */
private fun DrawScope.drawShield(skin: Skin, fraction: Float) {
    val s = size.minDimension
    val x0 = center.x - s / 2
    val y0 = center.y - s / 2
    fun x(v: Float) = x0 + v * s
    fun y(v: Float) = y0 + v * s
    val shield = Path().apply {
        moveTo(x(0.50f), y(0.04f))
        cubicTo(x(0.62f), y(0.11f), x(0.78f), y(0.13f), x(0.92f), y(0.11f))
        cubicTo(x(0.95f), y(0.55f), x(0.82f), y(0.83f), x(0.50f), y(0.97f))
        cubicTo(x(0.18f), y(0.83f), x(0.05f), y(0.55f), x(0.08f), y(0.11f))
        cubicTo(x(0.22f), y(0.13f), x(0.38f), y(0.11f), x(0.50f), y(0.04f))
        close()
    }
    drawPath(shield, Color(0xFF4A3422))
    clipPath(shield) {
        val top = y(0.97f - 0.93f * fraction)
        drawRect(
            Brush.horizontalGradient(
                listOf(lerp(skin.damage, Color.Black, 0.15f), lerp(skin.damage, Color.White, 0.08f), lerp(skin.damage, Color.Black, 0.25f)),
                x(0.05f), x(0.95f),
            ),
            Offset(x0, top), Size(s, y0 + s - top),
        )
        if (fraction in 0.01f..0.99f) drawRect(Color(0xFFD9A441), Offset(x0, top), Size(s, s * 0.008f))
    }
    drawPath(shield, lerp(skin.line, Color.Black, 0.35f), style = Stroke(s * 0.045f, join = StrokeJoin.Round))
    drawPath(shield, Color(0xFFD9A441), style = Stroke(s * 0.024f, join = StrokeJoin.Round))
}

/** Skull centred in the display, grown a little as it fades in. [part] is its share of the space. */
private fun DrawScope.drawSkull(color: Color, strength: Float, part: Float) {
    if (strength <= 0f) return
    val s = size.minDimension * part
    fun x(v: Float) = center.x + (v - 0.5f) * s
    fun y(v: Float) = center.y + (v - 0.5f) * s
    val path = Path().apply {
        fillType = PathFillType.EvenOdd
        fun curve(a: Float, b: Float, c: Float, d: Float, e: Float, f: Float) = cubicTo(x(a), y(b), x(c), y(d), x(e), y(f))
        moveTo(x(0.5f), y(0.03f))
        curve(0.78f, 0.03f, 0.95f, 0.21f, 0.95f, 0.45f)
        curve(0.95f, 0.58f, 0.90f, 0.65f, 0.82f, 0.68f)
        curve(0.77f, 0.70f, 0.76f, 0.73f, 0.75f, 0.78f)
        lineTo(x(0.73f), y(0.91f))
        curve(0.72f, 0.95f, 0.69f, 0.97f, 0.65f, 0.97f)
        lineTo(x(0.35f), y(0.97f))
        curve(0.31f, 0.97f, 0.28f, 0.95f, 0.27f, 0.91f)
        lineTo(x(0.25f), y(0.78f))
        curve(0.24f, 0.73f, 0.23f, 0.70f, 0.18f, 0.68f)
        curve(0.10f, 0.65f, 0.05f, 0.58f, 0.05f, 0.45f)
        curve(0.05f, 0.21f, 0.22f, 0.03f, 0.5f, 0.03f)
        close()
        // Eye sockets, mirrored.
        for (m in listOf(1f, -1f)) {
            fun mx(v: Float) = 0.5f + (v - 0.5f) * m
            moveTo(x(mx(0.16f)), y(0.47f))
            curve(mx(0.19f), 0.40f, mx(0.36f), 0.43f, mx(0.42f), 0.51f)
            curve(mx(0.44f), 0.59f, mx(0.37f), 0.65f, mx(0.28f), 0.64f)
            curve(mx(0.18f), 0.63f, mx(0.14f), 0.56f, mx(0.16f), 0.47f)
            close()
        }
        // Nose.
        moveTo(x(0.5f), y(0.60f))
        curve(0.53f, 0.63f, 0.58f, 0.70f, 0.56f, 0.73f)
        curve(0.54f, 0.75f, 0.52f, 0.73f, 0.5f, 0.71f)
        curve(0.48f, 0.73f, 0.46f, 0.75f, 0.44f, 0.73f)
        curve(0.42f, 0.70f, 0.47f, 0.63f, 0.5f, 0.60f)
        close()
        // Gaps between the teeth.
        for (gap in listOf(0.38f, 0.46f, 0.54f, 0.62f)) {
            addRect(Rect(x(gap - 0.011f), y(0.82f), x(gap + 0.011f), y(0.94f)))
        }
    }
    val grown = 0.85f + 0.15f * (strength / SKULL_BEHIND).coerceAtMost(1f)
    scale(grown, center) { drawPath(path, color, alpha = strength) }
}

@Composable
private fun SegmentReadout(skin: Skin, hp: Int, fraction: Float, caption: String?, side: Dp, skullStrength: Float) {
    Column(
        Modifier.width(side).drawBehind { drawSkull(skin.skull, skullStrength, 1f) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(side * 0.05f),
    ) {
        val digits = hpText(hp).padStart(3, ' ')
        val color = if (fraction <= 0.25f) skin.damage else skin.accent
        Canvas(Modifier.size(side * 0.88f, side * 0.46f)) { drawSegments(digits, color) }
        Canvas(Modifier.size(side * 0.88f, side * 0.09f)) {
            val cells = 24
            val gap = size.width * 0.01f
            val w = (size.width - gap * (cells - 1)) / cells
            for (i in 0 until cells) {
                // Any HP left keeps at least one cell lit.
                val lit = fraction > 0f && (i == 0 || (i + 0.5f) / cells <= fraction)
                drawRect(color.copy(alpha = if (lit) 1f else 0.13f), Offset(i * (w + gap), 0f), Size(w, size.height))
            }
        }
        if (caption != null) Caption(caption, side, skin.muted, width = side)
    }
}

// Segments a..g (top, top-right, bottom-right, bottom, bottom-left, top-left, middle) as bits 0..6.
private val SEGMENTS = intArrayOf(0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F)
private const val MINUS = 0x40

private fun DrawScope.drawSegments(text: String, color: Color) {
    val cell = minOf(size.width / text.length, size.height * 0.68f)
    val h = minOf(size.height, cell * 1.75f)
    val w = cell * 0.78f
    val t = w * 0.17f
    val left = (size.width - cell * text.length) / 2 + (cell - w) / 2
    val top = (size.height - h) / 2
    text.forEachIndexed { index, char ->
        val mask = if (char == '−') MINUS else char.digitToIntOrNull()?.let { SEGMENTS[it] } ?: 0
        val x = left + index * cell
        val half = h / 2
        fun segment(bit: Int, ax: Float, ay: Float, bx: Float, by: Float) {
            val on = mask and (1 shl bit) != 0
            val horizontal = ay == by
            val g = t * 0.12f
            val path = Path().apply {
                if (horizontal) {
                    moveTo(ax + g, ay); lineTo(ax + g + t / 2, ay - t / 2); lineTo(bx - g - t / 2, ay - t / 2)
                    lineTo(bx - g, ay); lineTo(bx - g - t / 2, ay + t / 2); lineTo(ax + g + t / 2, ay + t / 2)
                } else {
                    moveTo(ax, ay + g); lineTo(ax + t / 2, ay + g + t / 2); lineTo(ax + t / 2, by - g - t / 2)
                    lineTo(ax, by - g); lineTo(ax - t / 2, by - g - t / 2); lineTo(ax - t / 2, ay + g + t / 2)
                }
                close()
            }
            if (on) drawPath(path, color.copy(alpha = 0.18f), style = Stroke(t * 0.7f, join = StrokeJoin.Round))
            drawPath(path, color.copy(alpha = if (on) 1f else 0.08f))
        }
        val l = x + t / 2
        val r = x + w - t / 2
        val y0 = top + t / 2
        val y1 = top + half
        val y2 = top + h - t / 2
        segment(0, l, y0, r, y0)
        segment(1, r, y0, r, y1)
        segment(2, r, y1, r, y2)
        segment(3, l, y2, r, y2)
        segment(4, l, y1, l, y2)
        segment(5, l, y0, l, y1)
        segment(6, l, y1, r, y1)
    }
}

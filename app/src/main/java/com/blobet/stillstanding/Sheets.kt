package com.blobet.stillstanding

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = LocalSkin.current.panelShape,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

// ---- Dice ----

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiceSheet(onDismiss: () -> Unit) {
    var count by rememberSaveable { mutableIntStateOf(1) }
    var sides by rememberSaveable { mutableIntStateOf(0) }
    var customText by rememberSaveable { mutableStateOf("") }
    var roll by remember { mutableStateOf<DiceRoll?>(null) }
    var rollNumber by remember { mutableIntStateOf(0) }

    Sheet(onDismiss) {
        // Read inside the sheet: it is a window of its own.
        val focus = LocalFocusManager.current
        fun rollDie(newSides: Int) {
            sides = newSides
            roll = Dice.roll(newSides, count)
            rollNumber++
            focus.clearFocus() // also closes the keyboard
        }

        DiceResult(roll, rollNumber)

        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Dice.COMMON_SIDES.forEach { die ->
                SkinButton(ButtonKind.QUIET, { rollDie(die) }, Modifier.widthIn(min = 72.dp), selected = sides == die) {
                    Text("d$die", maxLines = 1, softWrap = false)
                }
            }
        }

        val custom = Dice.parseSides(customText)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customText,
                onValueChange = { new -> customText = new.filter { it in '0'..'9' }.take(4) },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.custom_sides)) },
                prefix = { Text("d") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { custom?.let(::rollDie) }),
            )
            SkinButton(ButtonKind.QUIET, { custom?.let(::rollDie) }, enabled = custom != null) {
                Text(stringResource(R.string.roll))
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.number_of_dice), Modifier.weight(1f))
            val fewer = stringResource(R.string.fewer_dice)
            val more = stringResource(R.string.more_dice)
            SkinButton(
                ButtonKind.QUIET, { count-- }, Modifier.semantics { contentDescription = fewer }, enabled = count > 1,
            ) { Text("−", Modifier.clearAndSetSemantics {}) }
            Text(
                count.toString(), Modifier.widthIn(min = 36.dp),
                style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
            )
            SkinButton(
                ButtonKind.QUIET, { count++ }, Modifier.semantics { contentDescription = more },
                enabled = count < Dice.MAX_COUNT,
            ) { Text("+", Modifier.clearAndSetSemantics {}) }
        }

        SkinButton(
            ButtonKind.PRIMARY, { rollDie(sides) }, Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = sides > 0,
        ) { Text(stringResource(R.string.roll_again)) }
    }
}

/** The die tumbles through random faces, then settles on the result that was already drawn. */
@Composable
private fun DiceResult(roll: DiceRoll?, rollNumber: Int) {
    val skin = LocalSkin.current
    val progress = remember { Animatable(1f) }
    LaunchedEffect(rollNumber) {
        if (rollNumber > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
    }
    val rolling = progress.isRunning
    val frame = (progress.value * 14).toInt()
    val shown = remember(rollNumber, frame, rolling) {
        when {
            roll == null -> null
            rolling -> Random.nextInt(roll.values.size, roll.values.size * roll.sides + 1)
            else -> roll.total
        }
    }
    val detail = when {
        roll == null -> stringResource(R.string.dice_hint)
        roll.values.size == 1 || rolling -> roll.label
        else -> "${roll.label}  =  ${roll.values.joinToString(" + ")}"
    }
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = if (roll == null || rolling) detail else "${roll.label}: ${roll.total}"
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().rotate((1f - progress.value) * -300f)) {
                drawDie(roll?.sides ?: 20, skin)
            }
            val text = shown?.toString() ?: "?"
            // A triangle is narrow, so its number is smaller and sits lower.
            val room = if (roll?.sides == 4) 0.75f else 1f
            val fontSize = with(LocalDensity.current) { (minOf(64f, 150f / text.length) * room).dp.toSp() }
            Text(
                text, Modifier.padding(top = if (roll?.sides == 4) 20.dp else 0.dp),
                color = skin.onAccent, maxLines = 1, softWrap = false,
                style = TextStyle(
                    fontFamily = skin.numberFont, fontWeight = skin.numberWeight,
                    fontSize = fontSize, lineHeight = fontSize, fontFeatureSettings = "lnum",
                ),
            )
        }
        Text(detail, color = skin.muted, textAlign = TextAlign.Center)
    }
}

private fun DrawScope.drawDie(sides: Int, skin: Skin) {
    val r = size.minDimension / 2 * 0.94f
    val edge = lerp(skin.accent, skin.onAccent, 0.35f)
    val stroke = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round)
    if (sides == 6) {
        val side = r * 1.6f
        val at = Offset(center.x - side / 2, center.y - side / 2)
        val corner = CornerRadius(side * 0.16f)
        drawRoundRect(skin.accent, at, Size(side, side), corner)
        drawRoundRect(edge, at, Size(side, side), corner, style = stroke)
        return
    }
    val corners = when (sides) {
        4 -> 3
        8, 10 -> 4
        12 -> 5
        20 -> 6
        else -> 0
    }
    if (corners == 0) {
        drawCircle(skin.accent, r)
        drawCircle(edge, r * 0.97f, style = stroke)
        return
    }
    val path = Path().apply {
        for (i in 0 until corners) {
            val a = -PI / 2 + 2 * PI * i / corners
            val p = Offset(center.x + r * cos(a).toFloat(), center.y + r * sin(a).toFloat())
            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
        close()
    }
    drawPath(path, skin.accent)
    drawPath(path, edge, style = stroke)
}

// ---- Settings ----

@Composable
fun SettingsSheet(
    current: SkinId,
    skull: SkullOptions,
    onSkin: (SkinId) -> Unit,
    onSkull: (SkullOptions) -> Unit,
    onDismiss: () -> Unit,
) {
    Sheet(onDismiss) {
        SectionTitle(stringResource(R.string.language))
        val french = LocalConfiguration.current.locales[0].language == "fr"
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for ((tag, name) in listOf("en" to "English", "fr" to "Français")) {
                val selected = french == (tag == "fr")
                SkinButton(
                    ButtonKind.QUIET,
                    { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
                    Modifier.weight(1f).semantics { this.selected = selected },
                    selected = selected,
                ) { Text(name) }
            }
        }

        SectionTitle(stringResource(R.string.skin))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SkinId.entries.forEach { id -> SkinRow(id, id == current) { onSkin(id) } }
        }

        SectionTitle(stringResource(R.string.at_zero_hp))
        Column {
            SwitchRow(stringResource(R.string.show_skull), skull.shown) { onSkull(skull.copy(shown = it)) }
            SwitchRow(stringResource(R.string.animate_skull), skull.animated, enabled = skull.shown) {
                onSkull(skull.copy(animated = it))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) =
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)

@Composable
private fun SwitchRow(text: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .alpha(if (enabled) 1f else 0.4f)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun SkinRow(id: SkinId, selected: Boolean, onClick: () -> Unit) {
    val preview = skinOf(id, isSystemInDarkTheme())
    Row(
        Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = onClick).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = RoundedCornerShape(8.dp)
        Canvas(Modifier.size(84.dp, 48.dp).clip(shape).border(1.dp, LocalSkin.current.line, shape)) {
            drawBackdrop(preview)
            listOf(preview.heal, preview.accent, preview.damage).forEachIndexed { i, color: Color ->
                drawCircle(color, 7.dp.toPx(), Offset(size.width * (i + 1) / 4, center.y))
            }
        }
        Text(
            stringResource(id.label), Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = preview.font),
        )
        RadioButton(selected, onClick = null)
    }
}

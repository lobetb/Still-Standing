package com.blobet.stillstanding

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val STEPS = listOf(1, 5, 10)
private val COMMON_BASE_HP = listOf(10, 20, 40, 100)

private fun signed(amount: Int) = if (amount < 0) "−${-amount}" else "+$amount"

/** One line of text that shrinks when there is no room for its normal size. */
@Composable
private fun FitText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    BasicText(
        text, modifier,
        // The style's fixed line height would push shrunken text off centre.
        style = style.copy(color = LocalContentColor.current, lineHeight = TextUnit.Unspecified),
        maxLines = 1, softWrap = false,
        autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = style.fontSize),
    )
}

@Composable
private fun IconLabel(icon: Int, text: String) {
    Icon(painterResource(icon), null)
    Text(text, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

/** A light bulb, lit while the screen is kept on. The message explains the icon the first times. */
@Composable
fun KeepScreenOnButton(on: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val stays = stringResource(R.string.screen_stays_on)
    val canTurnOff = stringResource(R.string.screen_can_turn_off)
    IconToggleButton(on, { checked ->
        onChange(checked)
        Toast.makeText(context, if (checked) stays else canTurnOff, Toast.LENGTH_SHORT).show()
    }) {
        Icon(
            painterResource(if (on) R.drawable.ic_screen_on else R.drawable.ic_screen_auto),
            stringResource(R.string.keep_screen_on),
        )
    }
}

@Composable
fun SettingsButton(onClick: () -> Unit) {
    IconButton(onClick) { Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings)) }
}

@Composable
fun SetupScreen(
    lastBaseHp: Int?,
    lastPlayerCount: Int,
    onStart: (Int, Int) -> Unit,
    onDice: () -> Unit,
    topActions: @Composable () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(lastBaseHp?.toString().orEmpty()) }
    var playerCount by rememberSaveable { mutableIntStateOf(lastPlayerCount) }
    val baseHp = Player.parseBaseHp(text)
    val start = { if (baseHp != null) onStart(baseHp, playerCount) }

    Box(Modifier.fillMaxSize().skinFrame(LocalSkin.current).padding(16.dp)) {
        Column(
            Modifier.align(Alignment.Center).widthIn(max = 420.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall, fontWeight = LocalSkin.current.numberWeight,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.setup_question),
                style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            )
            OutlinedTextField(
                value = text,
                onValueChange = { new -> text = new.filter { it in '0'..'9' }.take(5) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.base_hp)) },
                textStyle = LocalTextStyle.current.merge(MaterialTheme.typography.headlineMedium)
                    .copy(textAlign = TextAlign.Center, color = LocalContentColor.current),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { start() }),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                COMMON_BASE_HP.forEach { value ->
                    SkinButton(
                        ButtonKind.QUIET, { text = value.toString() }, Modifier.weight(1f), selected = baseHp == value,
                    ) { Text(value.toString(), maxLines = 1, softWrap = false) }
                }
            }
            Text(stringResource(R.string.number_of_players), style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (count in 1..Game.MAX_PLAYERS) {
                    SkinButton(
                        ButtonKind.QUIET, { playerCount = count },
                        Modifier.weight(1f).semantics { selected = playerCount == count }, selected = playerCount == count,
                    ) { Text(count.toString()) }
                }
            }
            SkinButton(ButtonKind.PRIMARY, start, Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = baseHp != null) {
                Text(stringResource(R.string.start_game), textAlign = TextAlign.Center)
            }
            SkinButton(ButtonKind.QUIET, onDice, Modifier.fillMaxWidth()) {
                IconLabel(R.drawable.ic_dice, stringResource(R.string.roll_dice))
            }
        }
        Row(Modifier.align(Alignment.TopEnd)) { topActions() }
    }
}

@Composable
fun GameScreen(
    game: Game,
    skull: SkullOptions,
    panelTurns: List<Int>,
    onAdjust: (Int, Int) -> Unit,
    onUndo: (Int) -> Unit,
    onRotate: (Int) -> Unit,
    onNewGame: () -> Unit,
    onDice: () -> Unit,
    topActions: @Composable () -> Unit,
) {
    var confirmNewGame by rememberSaveable { mutableStateOf(false) }
    val alone = game.players.size == 1
    var rotating by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = rotating) { rotating = false }

    Column(Modifier.fillMaxSize().skinFrame(LocalSkin.current).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                TextButton({ confirmNewGame = true }) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(R.drawable.ic_new_game), null)
                        FitText(stringResource(R.string.new_game), LocalTextStyle.current)
                    }
                }
            }
            if (!alone) {
                IconButton(onDice) { Icon(painterResource(R.drawable.ic_dice), stringResource(R.string.roll_dice)) }
                IconButton({ rotating = !rotating }) {
                    if (rotating) Icon(painterResource(R.drawable.ic_check), stringResource(R.string.rotate_done))
                    else Icon(painterResource(R.drawable.ic_rotate), stringResource(R.string.rotate_panels))
                }
            }
            topActions()
        }
        if (alone) {
            SoloGame(game.players[0], skull, { onAdjust(0, it) }, { onUndo(0) }, onDice, Modifier.weight(1f))
        } else {
            GroupGame(game.players, skull, panelTurns, rotating, onAdjust, onUndo, onRotate, Modifier.weight(1f))
        }
    }

    if (confirmNewGame) {
        AlertDialog(
            onDismissRequest = { confirmNewGame = false },
            title = { Text(stringResource(R.string.new_game_title)) },
            text = { Text(stringResource(R.string.new_game_message)) },
            confirmButton = { TextButton(onNewGame) { Text(stringResource(R.string.new_game)) } },
            dismissButton = { TextButton({ confirmNewGame = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun SoloGame(
    player: Player,
    skull: SkullOptions,
    onAdjust: (Int) -> Unit,
    onUndo: () -> Unit,
    onDice: () -> Unit,
    modifier: Modifier,
) {
    val gap = Arrangement.spacedBy(12.dp)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val actions = @Composable {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = gap) {
                val last = player.history.lastOrNull()
                SkinButton(ButtonKind.QUIET, onUndo, Modifier.weight(1f).heightIn(min = 56.dp), enabled = last != null) {
                    IconLabel(R.drawable.ic_undo, undoLabel(last))
                }
                SkinButton(ButtonKind.QUIET, onDice, Modifier.weight(1f).heightIn(min = 56.dp)) {
                    IconLabel(R.drawable.ic_dice, stringResource(R.string.dice))
                }
            }
        }
        if (maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                HpDisplay(player, skull, Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = gap) {
                    StepButtons(onAdjust, Modifier.weight(1f), 12.dp)
                    actions()
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                HpDisplay(player, skull, Modifier.weight(1f).fillMaxWidth().padding(16.dp))
                Column(Modifier.widthIn(max = 560.dp), verticalArrangement = gap) {
                    StepButtons(onAdjust, Modifier.height(172.dp), 12.dp)
                    actions()
                }
            }
        }
    }
}

/** One panel per player: stacked in portrait, side by side (or 2 by 2) in landscape. */
@Composable
private fun GroupGame(
    players: List<Player>,
    skull: SkullOptions,
    panelTurns: List<Int>,
    rotating: Boolean,
    onAdjust: (Int, Int) -> Unit,
    onUndo: (Int) -> Unit,
    onRotate: (Int) -> Unit,
    modifier: Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth <= maxHeight -> 1
            players.size == 4 -> 2
            else -> players.size
        }
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            players.indices.chunked(columns).forEach { row ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val name = stringResource(R.string.player, i + 1)
                        Box(Modifier.weight(1f).fillMaxHeight().quarterTurns(panelTurns[i])) {
                            PlayerPanel(
                                name, players[i], skull, { onAdjust(i, it) }, { onUndo(i) },
                                if (rotating) Modifier.fillMaxSize().clearAndSetSemantics {} else Modifier.fillMaxSize(),
                            )
                            if (rotating) RotateCover(name, { onRotate(i) }, Modifier.matchParentSize())
                        }
                    }
                }
            }
        }
    }
}

/** Turns the content clockwise, laying it out again for its new width and height. */
private fun Modifier.quarterTurns(turns: Int) = layout { measurable, constraints ->
    val sideways = turns % 2 == 1
    val placeable = measurable.measure(
        if (!sideways) constraints
        else Constraints(constraints.minHeight, constraints.maxHeight, constraints.minWidth, constraints.maxWidth),
    )
    val width = if (sideways) placeable.height else placeable.width
    val height = if (sideways) placeable.width else placeable.height
    layout(width, height) {
        placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
            rotationZ = 90f * turns
        }
    }
}

/**
 * Covers a panel while its direction is being chosen. A small button on the panel would move away
 * as the panel turns, and the next tap would land on an HP button.
 */
@Composable
private fun RotateCover(name: String, onRotate: () -> Unit, modifier: Modifier) {
    val skin = LocalSkin.current
    val action = stringResource(R.string.player_action, name, stringResource(R.string.rotate_panel))
    Column(
        modifier.clip(skin.panelShape).background(skin.panel.copy(alpha = 0.88f))
            .clickable(role = Role.Button, onClick = onRotate)
            .semantics { contentDescription = action },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Icon(painterResource(R.drawable.ic_rotate), null, Modifier.size(48.dp))
        Text(name, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun PlayerPanel(
    name: String,
    player: Player,
    skull: SkullOptions,
    onAdjust: (Int) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier,
) {
    val skin = LocalSkin.current
    BoxWithConstraints(
        modifier.background(skin.panel.copy(alpha = 0.5f), skin.panelShape)
            .border(1.dp, skin.line, skin.panelShape).padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        val status = @Composable { statusModifier: Modifier ->
            Column(statusModifier) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FitText(name, MaterialTheme.typography.titleSmall, Modifier.weight(1f).padding(start = 4.dp))
                    val last = player.history.lastOrNull()
                    val undo = stringResource(R.string.player_action, name, undoLabel(last))
                    IconButton(onUndo, Modifier.size(40.dp), enabled = last != null) {
                        Icon(painterResource(R.drawable.ic_undo), undo)
                    }
                }
                HpDisplay(player, skull, Modifier.weight(1f).fillMaxWidth(), name)
            }
        }
        if (maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                status(Modifier.weight(2f).fillMaxHeight())
                StepButtons(onAdjust, Modifier.weight(3f).fillMaxHeight(), 8.dp, name)
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                status(Modifier.weight(1f).fillMaxWidth())
                StepButtons(onAdjust, Modifier.height(112.dp), 8.dp, name)
            }
        }
    }
}

@Composable
private fun undoLabel(last: Int?) =
    if (last == null) stringResource(R.string.undo) else stringResource(R.string.undo_change, signed(last))

/** The +1 +5 +10 row above the −1 −5 −10 row. */
@Composable
private fun StepButtons(onAdjust: (Int) -> Unit, modifier: Modifier, gap: Dp, name: String? = null) {
    val spacing = Arrangement.spacedBy(gap)
    Column(modifier, verticalArrangement = spacing) {
        for (kind in listOf(ButtonKind.HEAL, ButtonKind.DAMAGE)) {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = spacing) {
                STEPS.forEach { step ->
                    val heal = kind == ButtonKind.HEAL
                    val action = stringResource(if (heal) R.string.add_hp else R.string.remove_hp, step)
                    StepButton(
                        kind, if (heal) step else -step,
                        if (name == null) action else stringResource(R.string.player_action, name, action),
                        Modifier.weight(1f), onAdjust,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepButton(
    kind: ButtonKind, amount: Int, description: String, modifier: Modifier, onAdjust: (Int) -> Unit,
) {
    SkinButton(
        kind, { onAdjust(amount) },
        modifier.fillMaxHeight().semantics { contentDescription = description },
        contentPadding = PaddingValues(3.dp),
    ) {
        FitText(
            signed(amount), MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            Modifier.clearAndSetSemantics {},
        )
    }
}

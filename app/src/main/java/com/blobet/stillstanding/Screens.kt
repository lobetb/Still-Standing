package com.blobet.stillstanding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val STEPS = listOf(1, 5, 10)
private val COMMON_BASE_HP = listOf(10, 20, 40, 100)

private fun signed(amount: Int) = if (amount < 0) "−${-amount}" else "+$amount"

@Composable
private fun IconLabel(icon: Int, text: String) {
    Icon(painterResource(icon), null)
    Text(text, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    IconButton(onClick) { Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings)) }
}

@Composable
fun SetupScreen(lastBaseHp: Int?, onStart: (Int) -> Unit, onDice: () -> Unit, onSettings: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(lastBaseHp?.toString().orEmpty()) }
    val baseHp = GameState.parseBaseHp(text)
    val start = { baseHp?.let(onStart) ?: Unit }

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
            SkinButton(ButtonKind.PRIMARY, start, Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = baseHp != null) {
                Text(stringResource(R.string.start_game), textAlign = TextAlign.Center)
            }
            SkinButton(ButtonKind.QUIET, onDice, Modifier.fillMaxWidth()) {
                IconLabel(R.drawable.ic_dice, stringResource(R.string.roll_dice))
            }
        }
        Box(Modifier.align(Alignment.TopEnd)) { SettingsButton(onSettings) }
    }
}

@Composable
fun GameScreen(
    game: GameState,
    onAdjust: (Int) -> Unit,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
    onDice: () -> Unit,
    onSettings: () -> Unit,
) {
    var confirmNewGame by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().skinFrame(LocalSkin.current).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton({ confirmNewGame = true }) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) { IconLabel(R.drawable.ic_new_game, stringResource(R.string.new_game)) }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { SettingsButton(onSettings) }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            if (maxWidth > maxHeight) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    HpDisplay(game, Modifier.weight(1f).fillMaxHeight())
                    Controls(
                        game, onAdjust, onUndo, onDice,
                        Modifier.weight(1f).fillMaxHeight(), Modifier.weight(1f),
                    )
                }
            } else {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    HpDisplay(game, Modifier.weight(1f).fillMaxWidth().padding(16.dp))
                    Controls(
                        game, onAdjust, onUndo, onDice,
                        Modifier.widthIn(max = 560.dp).fillMaxWidth(), Modifier.height(80.dp),
                    )
                }
            }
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
private fun Controls(
    game: GameState,
    onAdjust: (Int) -> Unit,
    onUndo: () -> Unit,
    onDice: () -> Unit,
    modifier: Modifier,
    rowModifier: Modifier,
) {
    val gap = Arrangement.spacedBy(12.dp)
    Column(modifier, verticalArrangement = gap) {
        Row(rowModifier.fillMaxWidth(), horizontalArrangement = gap) {
            STEPS.forEach { step ->
                StepButton(ButtonKind.HEAL, step, stringResource(R.string.add_hp, step), true, Modifier.weight(1f), onAdjust)
            }
        }
        Row(rowModifier.fillMaxWidth(), horizontalArrangement = gap) {
            STEPS.forEach { step ->
                StepButton(
                    ButtonKind.DAMAGE, -step, stringResource(R.string.remove_hp, step), game.hp > 0,
                    Modifier.weight(1f), onAdjust,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = gap) {
            val last = game.history.lastOrNull()
            SkinButton(ButtonKind.QUIET, onUndo, Modifier.weight(1f).heightIn(min = 56.dp), enabled = last != null) {
                IconLabel(
                    R.drawable.ic_undo,
                    if (last == null) stringResource(R.string.undo) else stringResource(R.string.undo_change, signed(last)),
                )
            }
            SkinButton(ButtonKind.QUIET, onDice, Modifier.weight(1f).heightIn(min = 56.dp)) {
                IconLabel(R.drawable.ic_dice, stringResource(R.string.dice))
            }
        }
    }
}

@Composable
private fun StepButton(
    kind: ButtonKind, amount: Int, description: String, enabled: Boolean, modifier: Modifier, onAdjust: (Int) -> Unit,
) {
    SkinButton(
        kind, { onAdjust(amount) },
        modifier.fillMaxHeight().semantics { contentDescription = description }, enabled = enabled,
    ) {
        Text(
            signed(amount), Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false,
        )
    }
}

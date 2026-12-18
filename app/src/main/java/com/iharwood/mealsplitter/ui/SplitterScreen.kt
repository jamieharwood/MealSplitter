package com.iharwood.mealsplitter.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import android.content.Intent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.iharwood.mealsplitter.ResourceShareStrings
import com.iharwood.mealsplitter.ShareMessage
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.ui.semantics.selected
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iharwood.mealsplitter.InputField
import com.iharwood.mealsplitter.R
import com.iharwood.mealsplitter.SplitProblem
import com.iharwood.mealsplitter.SplitterViewModel
import java.math.BigDecimal

private val Selected = Color(0xFFFF8C00)
private val Calculated = Color(0xFFBDBDBD)
private val ResultBlue = Color(0xFF1A2FD0)

private sealed interface TableRow {
    @get:StringRes val label: Int

    data class Input(override val label: Int, val field: InputField) : TableRow
    data class Calc(override val label: Int, val value: (com.iharwood.mealsplitter.SplitResult) -> BigDecimal?) : TableRow
    data class Result(override val label: Int, val value: (com.iharwood.mealsplitter.SplitResult) -> BigDecimal?) : TableRow
}

private val ROWS = listOf(
    TableRow.Input(R.string.row_food, InputField.FOOD),
    TableRow.Input(R.string.row_people_eating, InputField.PEOPLE_EATING),
    TableRow.Calc(R.string.row_food_split) { it.foodSplit },
    TableRow.Input(R.string.row_drink, InputField.DRINK),
    TableRow.Input(R.string.row_people_drinking, InputField.PEOPLE_DRINKING),
    TableRow.Calc(R.string.row_drink_split) { it.drinkSplit },
    TableRow.Calc(R.string.row_food_drink_total) { it.foodAndDrinkTotal },
    TableRow.Input(R.string.row_tax, InputField.TAX),
    TableRow.Input(R.string.row_tip, InputField.TIP),
    TableRow.Calc(R.string.row_total_bill) { it.totalBill },
    TableRow.Result(R.string.row_drinkers_pay) { it.drinkersEachPay },
    TableRow.Result(R.string.row_non_drinkers_pay) { it.nonDrinkersEachPay },
)

@Composable
fun SplitterScreen(onAbout: () -> Unit, vm: SplitterViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val result = state.result

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
            .padding(4.dp)
    ) {
        Column(Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
            ROWS.forEach { row ->
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    val isResult = row is TableRow.Result
                    val calcAlign = if (row is TableRow.Calc) TextAlign.End else TextAlign.Start
                    Cell(Modifier.weight(1.3f)) {
                        Text(
                            stringResource(row.label),
                            Modifier.fillMaxWidth(),
                            textAlign = calcAlign,
                            fontSize = 15.sp,
                            color = Color.Black,
                        )
                    }
                    when (row) {
                        is TableRow.Input -> {
                            val selected = state.selected == row.field
                            Cell(
                                Modifier.weight(1f)
                                    .background(if (selected) Selected else Color.White)
                                    .clickable { vm.select(row.field) }
                            ) { Value(state.text[row.field].orEmpty(), Color.Black, bold = false) }
                        }
                        is TableRow.Calc -> Cell(Modifier.weight(1f).background(Calculated)) {
                            Value(row.value(result)?.toPlainString().orEmpty(), Color.Black, bold = false)
                        }
                        is TableRow.Result -> Cell(Modifier.weight(1f).background(Calculated)) {
                            Value(row.value(result)?.toPlainString() ?: "–", ResultBlue, bold = isResult)
                        }
                    }
                }
            }
        }
        StatusLine(result.problem, result.roundingDifference)
        TipPresets(state.text[InputField.TIP].orEmpty(), vm::setTip)
        Spacer(Modifier.height(6.dp))
        val context = LocalContext.current
        val shareText = remember(state) {
            ShareMessage.build(state.toInput(), result, ResourceShareStrings(context.resources))
        }
        val chooserTitle = stringResource(R.string.share_chooser_title)
        Keypad(vm, onAbout, shareText) { text ->
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, chooserTitle))
        }
    }
}

@Composable
private fun Cell(modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.fillMaxHeight().border(0.5.dp, Color.Black).padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) { content() }
}

@Composable
private fun Value(text: String, color: Color, bold: Boolean) {
    Text(
        text,
        Modifier.fillMaxWidth(),
        textAlign = TextAlign.End,
        color = color,
        fontSize = if (bold) 20.sp else 16.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
}

@Composable
private fun StatusLine(problem: SplitProblem?, rounding: BigDecimal) {
    val message = when {
        problem == SplitProblem.NO_EATERS -> stringResource(R.string.problem_no_eaters)
        problem == SplitProblem.NO_DRINKERS -> stringResource(R.string.problem_no_drinkers)
        problem == SplitProblem.MORE_DRINKERS_THAN_EATERS -> stringResource(R.string.problem_more_drinkers)
        rounding.signum() > 0 -> stringResource(R.string.rounding_over, rounding.toPlainString())
        rounding.signum() < 0 -> stringResource(R.string.rounding_under, rounding.negate().toPlainString())
        else -> ""
    }
    Text(
        message,
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = if (problem != null) Selected else Color.LightGray,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun TipPresets(currentTip: String, onPick: (String) -> Unit) {
    val current = currentTip.trimEnd('.').toBigDecimalOrNull()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SplitterViewModel.TIP_PRESETS.forEach { preset ->
            val chosen = current != null && current.compareTo(BigDecimal(preset)) == 0
            val description = stringResource(R.string.tip_preset_description, preset)
            OutlinedButton(
                onClick = { onPick(preset) },
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = description
                    selected = chosen
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, Selected),
                contentPadding = PaddingValues(vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (chosen) Selected else Color.Transparent,
                    contentColor = if (chosen) Color.Black else Selected,
                ),
            ) { Text(stringResource(R.string.tip_preset, preset), fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Keypad(vm: SplitterViewModel, onAbout: () -> Unit, shareText: String?, onShare: (String) -> Unit) {
    val rows: List<List<Pair<String, () -> Unit>>> = listOf(
        listOf("1" to { vm.key('1') }, "2" to { vm.key('2') }, "3" to { vm.key('3') }, "<-" to vm::backspace),
        listOf("4" to { vm.key('4') }, "5" to { vm.key('5') }, "6" to { vm.key('6') }, stringResource(R.string.key_prev) to vm::prev),
        listOf("7" to { vm.key('7') }, "8" to { vm.key('8') }, "9" to { vm.key('9') }, stringResource(R.string.key_next) to vm::next),
        listOf("." to { vm.key('.') }, "0" to { vm.key('0') }),
    )
    val backspaceLabel = stringResource(R.string.key_backspace)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { keys ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                keys.forEach { (label, onClick) ->
                    Button(
                        onClick = onClick,
                        modifier = Modifier.weight(1f).semantics {
                            if (label == "<-") contentDescription = backspaceLabel
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    ) { Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                }
                if (keys.size == 2) {
                    // Share sits in the keypad's empty slot; it is enabled once there is an answer.
                    Button(
                        onClick = { shareText?.let(onShare) },
                        enabled = shareText != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResultBlue,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF333333),
                            disabledContentColor = Color(0xFF777777),
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) {
                        Text(
                            stringResource(R.string.key_share),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    // The original's ⓘ sat here, in the keypad's empty corner.
                    val aboutLabel = stringResource(R.string.key_about)
                    TextButton(
                        onClick = onAbout,
                        modifier = Modifier.weight(1f).semantics { contentDescription = aboutLabel },
                    ) { Text("ⓘ", color = Color.White, fontSize = 30.sp) }
                }
            }
        }
    }
}

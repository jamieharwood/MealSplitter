package com.iharwood.mealsplitter

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal

/** The fields the reader types into, in Prev/Next order. */
enum class InputField(val decimals: Int) {
    FOOD(2), PEOPLE_EATING(0), DRINK(2), PEOPLE_DRINKING(0), TAX(3), TIP(3);
}

data class SplitterState(
    val text: Map<InputField, String> = InputField.entries.associateWith { "" },
    val selected: InputField = InputField.FOOD,
) {
    val result: SplitResult get() = SplitCalculator.calculate(toInput())

    fun toInput() = SplitInput(
        food = decimal(InputField.FOOD),
        peopleEating = text[InputField.PEOPLE_EATING]?.toIntOrNull(),
        drink = decimal(InputField.DRINK),
        peopleDrinking = text[InputField.PEOPLE_DRINKING]?.toIntOrNull(),
        taxPercent = decimal(InputField.TAX),
        tipPercent = decimal(InputField.TIP),
    )

    private fun decimal(field: InputField): BigDecimal? =
        text[field]?.trimEnd('.')?.takeIf { it.isNotEmpty() }?.toBigDecimalOrNull()
}

class SplitterViewModel : ViewModel() {

    private val _state = MutableStateFlow(SplitterState())
    val state: StateFlow<SplitterState> = _state.asStateFlow()

    fun select(field: InputField) = _state.update { it.copy(selected = field) }

    fun next() = _state.update {
        it.copy(selected = InputField.entries[(it.selected.ordinal + 1) % InputField.entries.size])
    }

    fun prev() = _state.update {
        val n = InputField.entries.size
        it.copy(selected = InputField.entries[(it.selected.ordinal - 1 + n) % n])
    }

    fun key(c: Char) = edit { current, field -> appendKey(current, c, field.decimals) }

    fun backspace() = edit { current, _ -> current.dropLast(1) }

    private fun edit(change: (String, InputField) -> String) = _state.update {
        val field = it.selected
        it.copy(text = it.text + (field to change(it.text[field].orEmpty(), field)))
    }

    companion object {
        private const val MAX_WHOLE_DIGITS = 6

        /** Applies one keypad press, refusing anything that would not be a valid entry. */
        fun appendKey(current: String, c: Char, decimals: Int): String {
            val dot = current.indexOf('.')
            return when {
                c == '.' -> when {
                    decimals == 0 || dot >= 0 -> current
                    current.isEmpty() -> "0."
                    else -> "$current."
                }
                !c.isDigit() -> current
                dot >= 0 && current.length - dot - 1 >= decimals -> current
                dot < 0 && current.length >= MAX_WHOLE_DIGITS -> current
                current == "0" -> c.toString()
                else -> current + c
            }
        }
    }
}

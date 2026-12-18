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

class SplitterViewModel(private val tipStore: TipStore = InMemoryTipStore()) : ViewModel() {

    private val _state = MutableStateFlow(
        SplitterState().let { initial ->
            val saved = tipStore.load()?.takeIf { isValidEntry(it, InputField.TIP.decimals) }
            if (saved != null) initial.copy(text = initial.text + (InputField.TIP to saved)) else initial
        }
    )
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

    /** A tip preset button: fills in the tip without moving the selection. */
    fun setTip(percent: String) = setText(InputField.TIP, percent)

    private fun edit(change: (String, InputField) -> String) {
        val field = _state.value.selected
        setText(field, change(_state.value.text[field].orEmpty(), field))
    }

    private fun setText(field: InputField, value: String) {
        _state.update { it.copy(text = it.text + (field to value)) }
        if (field == InputField.TIP) tipStore.save(value.trimEnd('.'))
    }

    companion object {
        private const val MAX_WHOLE_DIGITS = 6

        /** Tip preset buttons, in percent. 12.5 is the usual UK service charge. */
        val TIP_PRESETS = listOf("10", "12.5", "15", "20")

        /** True for "", "15", "12.5": what the keypad itself could have typed. */
        fun isValidEntry(text: String, decimals: Int): Boolean {
            val pattern = if (decimals == 0) Regex("\\d{0,$MAX_WHOLE_DIGITS}")
            else Regex("\\d{0,$MAX_WHOLE_DIGITS}(\\.\\d{0,$decimals})?")
            return pattern.matches(text)
        }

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

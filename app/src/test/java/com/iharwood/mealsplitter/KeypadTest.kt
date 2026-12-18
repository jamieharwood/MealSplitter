package com.iharwood.mealsplitter

import com.iharwood.mealsplitter.SplitterViewModel.Companion.appendKey
import org.junit.Assert.assertEquals
import org.junit.Test

class KeypadTest {

    @Test
    fun moneyStopsAtTwoDecimals() = assertEquals("155.95", appendKey("155.95", '1', 2))

    @Test
    fun peopleCountsHaveNoDecimalPoint() = assertEquals("4", appendKey("4", '.', 0))

    @Test
    fun onlyOneDecimalPoint() = assertEquals("1.5", appendKey("1.5", '.', 2))

    @Test
    fun leadingDotBecomesZeroDot() = assertEquals("0.", appendKey("", '.', 3))

    @Test
    fun leadingZeroIsReplaced() = assertEquals("7", appendKey("0", '7', 0))

    @Test
    fun fullFlowMatchesScreenshot() {
        val vm = SplitterViewModel()
        "155.95".forEach(vm::key); vm.next()
        "4".forEach(vm::key); vm.next()
        "25".forEach(vm::key); vm.next()
        "3".forEach(vm::key); vm.next(); vm.next()
        "15".forEach(vm::key)
        val r = vm.state.value.result
        assertEquals("54.11", r.drinkersEachPay?.toPlainString())
        assertEquals("45.77", r.nonDrinkersEachPay?.toPlainString())
    }
}

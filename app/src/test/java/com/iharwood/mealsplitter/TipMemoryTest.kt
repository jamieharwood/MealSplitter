package com.iharwood.mealsplitter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TipMemoryTest {

    private fun SplitterViewModel.tip() = state.value.text[InputField.TIP]

    @Test
    fun firstRunStartsWithEmptyTip() {
        assertEquals("", SplitterViewModel(InMemoryTipStore()).tip())
    }

    @Test
    fun savedTipIsFilledInNextTime() {
        val store = InMemoryTipStore()
        SplitterViewModel(store).apply {
            select(InputField.TIP)
            "18".forEach(::key)
        }
        assertEquals("18", SplitterViewModel(store).tip())
    }

    @Test
    fun presetSetsTipKeepsSelectionAndIsSaved() {
        val store = InMemoryTipStore()
        val vm = SplitterViewModel(store)
        vm.setTip("12.5")
        assertEquals("12.5", vm.tip())
        assertEquals(InputField.FOOD, vm.state.value.selected)
        assertEquals("12.5", store.load())
    }

    @Test
    fun presetReplacesWhatWasTyped() {
        val vm = SplitterViewModel(InMemoryTipStore("7"))
        vm.setTip("15")
        assertEquals("15", vm.tip())
    }

    @Test
    fun trailingDotIsNotSaved() {
        val store = InMemoryTipStore()
        SplitterViewModel(store).apply {
            select(InputField.TIP)
            "12.".forEach(::key)
        }
        assertEquals("12", store.load())
    }

    @Test
    fun clearingTheTipIsRemembered() {
        val store = InMemoryTipStore("15")
        SplitterViewModel(store).apply {
            select(InputField.TIP)
            backspace(); backspace()
        }
        assertEquals("", SplitterViewModel(store).tip())
    }

    @Test
    fun otherFieldsAreNotSaved() {
        val store = InMemoryTipStore("15")
        SplitterViewModel(store).apply { "99".forEach(::key) } // Food is selected
        assertEquals("15", store.load())
    }

    @Test
    fun corruptSavedTipIsIgnored() {
        assertEquals("", SplitterViewModel(InMemoryTipStore("abc")).tip())
        assertEquals("", SplitterViewModel(InMemoryTipStore("1.23456")).tip())
    }

    @Test
    fun presetsAreValidTipEntries() {
        SplitterViewModel.TIP_PRESETS.forEach {
            assertTrue(it, SplitterViewModel.isValidEntry(it, InputField.TIP.decimals))
        }
        assertFalse(SplitterViewModel.isValidEntry("1.5", InputField.PEOPLE_EATING.decimals))
    }
}

package com.iharwood.mealsplitter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class ShareMessageTest {

    /** The English wording from strings.xml, so the test doesn't need Android resources. */
    private val english = object : ShareStrings {
        private val strings = mapOf(
            R.string.app_name to "Meal Splitter",
            R.string.share_total to "Total bill: %1\$s",
            R.string.share_total_with_tip to "Total bill: %1\$s (with a %2\$s%% tip)",
            R.string.rounding_over to "Rounded shares come to %1\$s more than the bill.",
            R.string.rounding_under to "Rounded shares come to %1\$s less than the bill.",
        )
        private val plurals = mapOf(
            R.plurals.share_drinkers to ("%1\$d drinker pays %2\$s" to "%1\$d drinkers pay %2\$s each"),
            R.plurals.share_non_drinkers to ("%1\$d non-drinker pays %2\$s" to "%1\$d non-drinkers pay %2\$s each"),
        )

        override fun get(id: Int, vararg args: Any) = strings.getValue(id).format(*args)
        override fun plural(id: Int, count: Int, vararg args: Any): String {
            val (one, other) = plurals.getValue(id)
            return (if (count == 1) one else other).format(*args)
        }
    }

    private fun share(input: SplitInput) = ShareMessage.build(input, SplitCalculator.calculate(input), english)

    private fun bd(s: String) = BigDecimal(s)

    @Test
    fun screenshotBill() {
        val text = share(SplitInput(bd("155.95"), 4, bd("25"), 3, tipPercent = bd("15")))
        assertEquals(
            """
            Meal Splitter
            Total bill: 208.09 (with a 15% tip)
            3 drinkers pay 54.11 each
            1 non-drinker pays 45.77
            Rounded shares come to 0.01 more than the bill.
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun noTipNoDrinkers() {
        val text = share(SplitInput(food = bd("90"), peopleEating = 3))
        assertEquals(
            """
            Meal Splitter
            Total bill: 90.00
            3 non-drinkers pay 30.00 each
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun fractionalTipKeepsItsDecimalsOnly() {
        val text = share(SplitInput(food = bd("100"), peopleEating = 2, tipPercent = bd("12.500")))
        assertEquals("Total bill: 112.50 (with a 12.5% tip)", text!!.lines()[1])
    }

    @Test
    fun oneDrinkerIsSingular() {
        val text = share(SplitInput(food = bd("20"), peopleEating = 2, drink = bd("5"), peopleDrinking = 1))
        assertEquals("1 drinker pays 15.00", text!!.lines()[2])
    }

    @Test
    fun nothingToShareYet() {
        assertNull(share(SplitInput()))
        assertNull(share(SplitInput(food = bd("10"))))
        assertNull(share(SplitInput(food = bd("10"), peopleEating = 1, peopleDrinking = 2)))
    }
}

package com.iharwood.mealsplitter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class SplitCalculatorTest {

    private fun bd(s: String) = BigDecimal(s)

    /** Right-hand screenshot of the 2008 app: 15% tip, no tax row. */
    @Test
    fun matchesOriginalScreenshot_15PercentTip() {
        val r = SplitCalculator.calculate(
            SplitInput(food = bd("155.95"), peopleEating = 4, drink = bd("25"), peopleDrinking = 3, tipPercent = bd("15"))
        )
        assertEquals(bd("38.99"), r.foodSplit)
        assertEquals(bd("8.33"), r.drinkSplit)
        assertEquals(bd("180.95"), r.foodAndDrinkTotal)
        assertEquals(bd("208.09"), r.totalBill)
        assertEquals(bd("54.11"), r.drinkersEachPay)
        assertEquals(bd("45.77"), r.nonDrinkersEachPay)
        // 3 × 54.11 + 45.77 = 208.10: a penny over the bill.
        assertEquals(bd("0.01"), r.roundingDifference)
        assertNull(r.problem)
    }

    /** v2 screenshot: separate tax row at 0%, 12% tip. */
    @Test
    fun matchesOriginalScreenshot_12PercentTipZeroTax() {
        val r = SplitCalculator.calculate(
            SplitInput(
                food = bd("155.95"), peopleEating = 4, drink = bd("25.00"), peopleDrinking = 3,
                taxPercent = bd("0.000"), tipPercent = bd("12"),
            )
        )
        assertEquals(bd("38.99"), r.foodSplit)
        assertEquals(bd("8.33"), r.drinkSplit)
        assertEquals(bd("180.95"), r.foodAndDrinkTotal)
        assertEquals(bd("202.66"), r.totalBill)
        assertEquals(bd("52.75"), r.drinkersEachPay)
        assertEquals(bd("44.42"), r.nonDrinkersEachPay)
    }

    /** Left-hand screenshot: nothing entered yet, every row shows 0.00. */
    @Test
    fun emptyInputShowsZeros() {
        val r = SplitCalculator.calculate(SplitInput())
        assertEquals(bd("0.00"), r.foodSplit)
        assertEquals(bd("0.00"), r.drinkSplit)
        assertEquals(bd("0.00"), r.totalBill)
        assertNull(r.drinkersEachPay)
        assertNull(r.nonDrinkersEachPay)
        assertNull(r.problem)
    }

    @Test
    fun noDrinkersMeansOnlyNonDrinkerShare() {
        val r = SplitCalculator.calculate(SplitInput(food = bd("100"), peopleEating = 4, tipPercent = bd("10")))
        assertEquals(bd("27.50"), r.nonDrinkersEachPay)
        assertNull(r.drinkersEachPay)
        assertEquals(bd("0.00"), r.roundingDifference)
    }

    @Test
    fun everyoneDrinkingMeansOnlyDrinkerShare() {
        val r = SplitCalculator.calculate(
            SplitInput(food = bd("60"), peopleEating = 3, drink = bd("30"), peopleDrinking = 3)
        )
        assertEquals(bd("30.00"), r.drinkersEachPay)
        assertNull(r.nonDrinkersEachPay)
    }

    @Test
    fun taxIsChargedOnWhatEachPersonHad() {
        // 2 eaters, 1 drinker: food 50 each, drink 20, 10% tax, no tip.
        val r = SplitCalculator.calculate(
            SplitInput(food = bd("100"), peopleEating = 2, drink = bd("20"), peopleDrinking = 1, taxPercent = bd("10"))
        )
        assertEquals(bd("132.00"), r.totalBill)
        assertEquals(bd("77.00"), r.drinkersEachPay)
        assertEquals(bd("55.00"), r.nonDrinkersEachPay)
        assertEquals(bd("0.00"), r.roundingDifference)
    }

    @Test
    fun moreDrinkersThanEatersIsAProblem() {
        val r = SplitCalculator.calculate(
            SplitInput(food = bd("100"), peopleEating = 2, drink = bd("20"), peopleDrinking = 3)
        )
        assertEquals(SplitProblem.MORE_DRINKERS_THAN_EATERS, r.problem)
        assertNull(r.drinkersEachPay)
        assertNull(r.nonDrinkersEachPay)
    }

    @Test
    fun foodWithNobodyEatingIsAProblem() {
        assertEquals(SplitProblem.NO_EATERS, SplitCalculator.calculate(SplitInput(food = bd("10"))).problem)
    }

    @Test
    fun drinkWithNobodyDrinkingIsAProblem() {
        val r = SplitCalculator.calculate(SplitInput(food = bd("10"), peopleEating = 2, drink = bd("5")))
        assertEquals(SplitProblem.NO_DRINKERS, r.problem)
    }
}

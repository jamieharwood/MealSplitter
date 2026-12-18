package com.iharwood.mealsplitter

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * What the reader has typed. Blank fields are null and count as zero.
 *
 * Drinkers are a subset of the people eating: everyone eats, some also drink.
 */
data class SplitInput(
    val food: BigDecimal? = null,
    val peopleEating: Int? = null,
    val drink: BigDecimal? = null,
    val peopleDrinking: Int? = null,
    val taxPercent: BigDecimal? = null,
    val tipPercent: BigDecimal? = null,
)

enum class SplitProblem {
    /** Food has been entered but nobody is eating. */
    NO_EATERS,
    /** Drinks have been entered but nobody is drinking. */
    NO_DRINKERS,
    /** More people drinking than eating: drinkers must be among the people eating. */
    MORE_DRINKERS_THAN_EATERS,
}

/** Every calculated row of the screen. Money values are rounded to pennies for display. */
data class SplitResult(
    val foodSplit: BigDecimal,
    val drinkSplit: BigDecimal,
    val foodAndDrinkTotal: BigDecimal,
    val totalBill: BigDecimal,
    /** Null when nobody is drinking. */
    val drinkersEachPay: BigDecimal?,
    /** Null when everybody is drinking. */
    val nonDrinkersEachPay: BigDecimal?,
    /**
     * What everyone's rounded shares add up to, minus the total bill: usually 0.00,
     * sometimes a penny or two either way.
     */
    val roundingDifference: BigDecimal,
    val problem: SplitProblem?,
)

/**
 * The Meal Splitter sums, matching the 2008 iPhone app:
 *
 * - Food is split between everyone eating; drinks between the people drinking.
 * - The tip is a percentage of food + drink and is shared **equally among everyone eating**,
 *   drinkers or not (the original app's behaviour; see the screenshot tests).
 * - Tax, when it is shown separately on the bill, is charged on what each person had.
 *
 * Intermediate values are kept unrounded; only what is shown is rounded to pennies.
 */
object SplitCalculator {

    private val MC = MathContext.DECIMAL64
    private val HUNDRED = BigDecimal(100)

    fun calculate(input: SplitInput): SplitResult {
        val food = input.food ?: BigDecimal.ZERO
        val drink = input.drink ?: BigDecimal.ZERO
        val eaters = input.peopleEating ?: 0
        val drinkers = input.peopleDrinking ?: 0
        val taxRate = (input.taxPercent ?: BigDecimal.ZERO).divide(HUNDRED, MC)
        val tipRate = (input.tipPercent ?: BigDecimal.ZERO).divide(HUNDRED, MC)

        val problem = when {
            drinkers > eaters && eaters > 0 -> SplitProblem.MORE_DRINKERS_THAN_EATERS
            food.signum() > 0 && eaters <= 0 -> SplitProblem.NO_EATERS
            drink.signum() > 0 && drinkers <= 0 -> SplitProblem.NO_DRINKERS
            else -> null
        }

        val subtotal = food + drink
        val tax = subtotal.multiply(taxRate, MC)
        val tip = subtotal.multiply(tipRate, MC)
        val totalBill = subtotal + tax + tip

        val foodSplit = share(food, eaters)
        val drinkSplit = share(drink, drinkers)
        val tipSplit = share(tip, eaters)
        val taxFactor = BigDecimal.ONE + taxRate

        val nonDrinker = foodSplit.multiply(taxFactor, MC) + tipSplit
        val drinker = (foodSplit + drinkSplit).multiply(taxFactor, MC) + tipSplit

        val drinkersEachPay = if (drinkers > 0 && problem == null) money(drinker) else null
        val nonDrinkersEachPay = if (eaters - drinkers > 0 && problem == null) money(nonDrinker) else null

        val collected = (drinkersEachPay ?: BigDecimal.ZERO).multiply(BigDecimal(drinkers)) +
            (nonDrinkersEachPay ?: BigDecimal.ZERO).multiply(BigDecimal((eaters - drinkers).coerceAtLeast(0)))
        val roundingDifference = if (problem == null && eaters > 0) {
            money(collected - money(totalBill))
        } else {
            money(BigDecimal.ZERO)
        }

        return SplitResult(
            foodSplit = money(foodSplit),
            drinkSplit = money(drinkSplit),
            foodAndDrinkTotal = money(subtotal),
            totalBill = money(totalBill),
            drinkersEachPay = drinkersEachPay,
            nonDrinkersEachPay = nonDrinkersEachPay,
            roundingDifference = roundingDifference,
            problem = problem,
        )
    }

    private fun share(amount: BigDecimal, people: Int): BigDecimal =
        if (people > 0) amount.divide(BigDecimal(people), MC) else BigDecimal.ZERO

    private fun money(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_UP)
}

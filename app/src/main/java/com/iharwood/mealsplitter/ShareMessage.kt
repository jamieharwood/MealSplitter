package com.iharwood.mealsplitter

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/** Looks up the share text's wording; the app uses its resources, tests use plain templates. */
interface ShareStrings {
    fun get(@StringRes id: Int, vararg args: Any): String
    fun plural(@PluralsRes id: Int, count: Int, vararg args: Any): String
}

class ResourceShareStrings(private val res: Resources) : ShareStrings {
    override fun get(id: Int, vararg args: Any): String = res.getString(id, *args)
    override fun plural(id: Int, count: Int, vararg args: Any): String = res.getQuantityString(id, count, *args)
}

/**
 * The summary sent by the Share button, for example:
 *
 * ```
 * Meal Splitter
 * Total bill: 208.09 (with a 15% tip)
 * 3 drinkers pay 54.11 each
 * 1 non-drinker pays 45.77
 * ```
 */
object ShareMessage {

    /** Null when there is nothing worth sharing yet: no result, or a problem to fix first. */
    fun build(input: SplitInput, result: SplitResult, strings: ShareStrings): String? {
        if (result.problem != null) return null
        if (result.drinkersEachPay == null && result.nonDrinkersEachPay == null) return null

        val eaters = input.peopleEating ?: 0
        val drinkers = input.peopleDrinking ?: 0
        val tip = input.tipPercent?.takeIf { it.signum() > 0 }

        val lines = mutableListOf(strings.get(R.string.app_name))
        lines += if (tip != null) {
            strings.get(R.string.share_total_with_tip, result.totalBill.toPlainString(), tip.stripTrailingZeros().toPlainString())
        } else {
            strings.get(R.string.share_total, result.totalBill.toPlainString())
        }
        result.drinkersEachPay?.let {
            lines += strings.plural(R.plurals.share_drinkers, drinkers, drinkers, it.toPlainString())
        }
        result.nonDrinkersEachPay?.let {
            val nonDrinkers = eaters - drinkers
            lines += strings.plural(R.plurals.share_non_drinkers, nonDrinkers, nonDrinkers, it.toPlainString())
        }
        when (result.roundingDifference.signum()) {
            1 -> lines += strings.get(R.string.rounding_over, result.roundingDifference.toPlainString())
            -1 -> lines += strings.get(R.string.rounding_under, result.roundingDifference.negate().toPlainString())
        }
        return lines.joinToString("\n")
    }
}

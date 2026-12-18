package com.iharwood.mealsplitter

import android.content.Context

/** Remembers the last tip % so it is already filled in next time. */
interface TipStore {
    fun load(): String?
    fun save(tip: String)
}

/** Kept only while the app is running; used by tests and previews. */
class InMemoryTipStore(private var tip: String? = null) : TipStore {
    override fun load() = tip
    override fun save(tip: String) {
        this.tip = tip
    }
}

/** Kept in the app's own preferences on the phone. Nothing leaves the device. */
class SharedPrefsTipStore(context: Context) : TipStore {
    private val prefs = context.applicationContext.getSharedPreferences("meal_splitter", Context.MODE_PRIVATE)

    override fun load(): String? = prefs.getString(KEY, null)

    override fun save(tip: String) {
        prefs.edit().putString(KEY, tip).apply()
    }

    private companion object {
        const val KEY = "last_tip_percent"
    }
}

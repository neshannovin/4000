package com.alisohrabi.essential4000.data

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("essential4000_settings", Context.MODE_PRIVATE)

    var speechRate: Float
        get() = sp.getFloat(KEY_RATE, 0.9f)
        set(value) {
            sp.edit().putFloat(KEY_RATE, value).apply()
        }

    var accentUk: Boolean
        get() = sp.getBoolean(KEY_UK, false)
        set(value) {
            sp.edit().putBoolean(KEY_UK, value).apply()
        }

    var autoPlay: Boolean
        get() = sp.getBoolean(KEY_AUTO, true)
        set(value) {
            sp.edit().putBoolean(KEY_AUTO, value).apply()
        }

    fun favorites(): Set<Int> =
        (sp.getStringSet(KEY_FAV, emptySet()) ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    fun saveFavorites(ids: Set<Int>) {
        sp.edit().putStringSet(KEY_FAV, ids.map { it.toString() }.toSet()).apply()
    }

    private companion object {
        const val KEY_RATE = "speech_rate"
        const val KEY_UK = "accent_uk"
        const val KEY_AUTO = "auto_play"
        const val KEY_FAV = "favorites"
    }
}

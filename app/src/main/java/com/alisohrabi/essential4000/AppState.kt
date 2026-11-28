package com.alisohrabi.essential4000

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alisohrabi.essential4000.data.Prefs
import com.alisohrabi.essential4000.data.Word
import com.alisohrabi.essential4000.tts.Speaker

class AppState(
    val words: List<Word>,
    private val prefs: Prefs,
    val speaker: Speaker
) {
    val units: Map<Int, List<Word>> = words.groupBy { it.unit }
    val unitNumbers: List<Int> = units.keys.sorted()
    val wordById: Map<Int, Word> = words.associateBy { it.id }

    var favorites by mutableStateOf(prefs.favorites())
        private set
    var speechRate by mutableFloatStateOf(prefs.speechRate)
        private set
    var accentUk by mutableStateOf(prefs.accentUk)
        private set
    var autoPlay by mutableStateOf(prefs.autoPlay)
        private set

    fun isFavorite(id: Int): Boolean = id in favorites

    fun toggleFavorite(id: Int) {
        favorites = if (id in favorites) favorites - id else favorites + id
        prefs.saveFavorites(favorites)
    }

    fun updateRate(value: Float) {
        speechRate = value
        prefs.speechRate = value
        speaker.rate = value
    }

    fun updateAccent(uk: Boolean) {
        accentUk = uk
        prefs.accentUk = uk
        speaker.accentUk = uk
    }

    fun updateAutoPlay(enabled: Boolean) {
        autoPlay = enabled
        prefs.autoPlay = enabled
    }

    fun search(query: String): List<Word> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return words
            .filter { it.word.contains(q, ignoreCase = true) || it.fa.contains(q) }
            .sortedBy { if (it.word.startsWith(q, ignoreCase = true)) 0 else 1 }
            .take(100)
    }
}

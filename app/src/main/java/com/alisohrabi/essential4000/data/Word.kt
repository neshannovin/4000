package com.alisohrabi.essential4000.data

import android.content.Context
import org.json.JSONArray

data class Word(
    val id: Int,
    val unit: Int,
    val word: String,
    val ipa: String,
    val fa: String,
    val definition: String,
    val example: String
)

object WordRepository {
    @Volatile
    private var cache: List<Word>? = null

    fun load(context: Context): List<Word> {
        cache?.let { return it }
        val json = context.assets.open("words.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val array = JSONArray(json)
        val list = ArrayList<Word>(array.length())
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            list.add(
                Word(
                    id = o.getInt("id"),
                    unit = o.getInt("unit"),
                    word = o.getString("word"),
                    ipa = o.getString("ipa"),
                    fa = o.getString("fa"),
                    definition = o.getString("definition"),
                    example = o.getString("example")
                )
            )
        }
        cache = list
        return list
    }
}

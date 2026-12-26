package com.yingnayulv.arcgisreview.data.assets

import android.content.Context
import com.yingnayulv.arcgisreview.model.Question
import kotlinx.serialization.json.Json

class QuestionRepository(context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val allQuestions: List<Question> by lazy {
        val raw = context.assets.open("questions.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        json.decodeFromString<List<Question>>(raw).sortedBy { it.id }
    }

    private val byIdMap: Map<Int, Question> by lazy {
        allQuestions.associateBy { it.id }
    }

    fun getById(id: Int): Question? = byIdMap[id]

    fun getByIds(ids: List<Int>): List<Question> = ids.mapNotNull { byIdMap[it] }

    fun getChapters(): List<Pair<Int, String>> =
        allQuestions
            .groupBy { it.chapterId }
            .entries
            .sortedBy { it.key }
            .map { (id, list) -> id to list.first().chapterTitle }
}

package com.yingnayulv.arcgisreview

import com.yingnayulv.arcgisreview.model.Question
import com.yingnayulv.arcgisreview.model.QuestionType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuestionBankIntegrityTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun loadQuestions(): List<Question> {
        val candidates = listOf(
            File("src/main/assets/questions.json"),
            File("app/src/main/assets/questions.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("questions.json not found from cwd=${File(".").absolutePath}")
        return json.decodeFromString<List<Question>>(file.readText(Charsets.UTF_8))
    }

    private fun imagesDir(): File {
        val candidates = listOf(
            File("src/main/assets/images"),
            File("app/src/main/assets/images")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("images dir not found")
    }

    @Test
    fun verifyComplete59QuestionsStructure() {
        val list = loadQuestions()
        assertEquals(59, list.size)
        assertEquals((1..59).toList(), list.map { it.id })

        assertEquals(39, list.count { it.type == QuestionType.SINGLE_CHOICE })
        assertEquals(listOf(13, 21, 29, 40), list.filter { it.type == QuestionType.MULTI_CHOICE }.map { it.id })
        assertEquals(listOf(30, 31, 32, 47, 48, 49), list.filter { it.type == QuestionType.TRUE_FALSE }.map { it.id })
        assertEquals((50..59).toList(), list.filter { it.type == QuestionType.SHORT_ANSWER }.map { it.id })

        val chapterCounts = (1..8).map { ch -> list.count { it.chapterId == ch } }
        assertEquals(listOf(13, 8, 11, 8, 9, 5, 3, 2), chapterCounts)
    }

    @Test
    fun verifyImagesAndCodeQuestions() {
        val list = loadQuestions()
        val imgDir = imagesDir()
        val imgQuestions = list.filter { it.imageAsset != null }
        assertEquals(listOf(5, 6, 8, 9, 14), imgQuestions.map { it.id })
        for (q in imgQuestions) {
            val file = File(imgDir, q.imageAsset!!.substringAfterLast('/'))
            assertTrue("Missing image file: ${file.path}", file.exists() && file.length() > 500)
        }

        assertEquals(
            listOf(13, 22, 26, 39, 54, 58, 59),
            list.filter { it.isCodeQuestion }.map { it.id }
        )
    }

    @Test
    fun verifyAnswersAndMergedExplanations() {
        val list = loadQuestions()
        val byId = list.associateBy { it.id }

        for (q in list) {
            if (q.isObjective) {
                val keys = q.options.map { it.key }.toSet()
                assertTrue("Q${q.id} answer empty", q.answer.isNotEmpty())
                assertTrue("Q${q.id} invalid answer key", q.answer.all { it in keys })
                assertNull(q.referenceAnswer)
            } else {
                assertTrue("Q${q.id} referenceAnswer empty", !q.referenceAnswer.isNullOrBlank())
            }
        }

        // Exact merged explanations preserved across all bound questions
        assertNotNull(byId[6]?.explanation)
        assertEquals(byId[6]?.explanation, byId[7]?.explanation)
        assertEquals(byId[6]?.explanation, byId[13]?.explanation)

        assertNotNull(byId[8]?.explanation)
        assertEquals(byId[8]?.explanation, byId[9]?.explanation)

        assertNotNull(byId[25]?.explanation)
        assertEquals(byId[25]?.explanation, byId[30]?.explanation)
        assertEquals(byId[25]?.explanation, byId[31]?.explanation)

        assertNotNull(byId[42]?.explanation)
        assertEquals(byId[42]?.explanation, byId[43]?.explanation)

        // Spot check key answers
        assertEquals(listOf("C"), byId[5]?.answer)
        assertEquals(listOf("C", "D"), byId[13]?.answer)
        assertEquals(listOf("D"), byId[14]?.answer)
        assertEquals(listOf("C"), byId[26]?.answer)
        assertEquals(listOf("错误"), byId[48]?.answer)
    }
}

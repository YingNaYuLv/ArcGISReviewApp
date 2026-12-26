package com.yingnayulv.arcgisreview

import com.yingnayulv.arcgisreview.domain.srs.SprintSrsEngine
import com.yingnayulv.arcgisreview.model.MasteryStatus
import com.yingnayulv.arcgisreview.model.SelfRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

class SprintSrsEngineTest {

    private val capMillis = LocalDateTime.of(LocalDate.of(2027, 1, 3), LocalTime.of(20, 0))
        .toInstant(ZoneOffset.UTC)
        .toEpochMilli()

    private val dec26Millis = LocalDateTime.of(LocalDate.of(2026, 12, 26), LocalTime.of(10, 0))
        .toInstant(ZoneOffset.UTC)
        .toEpochMilli()

    @Test
    fun recommendedQuotaForDec26Is15() {
        val today = LocalDate.of(2026, 12, 26)
        assertEquals(9L, SprintSrsEngine.daysUntilExam(today))
        assertEquals(15, SprintSrsEngine.recommendedDailyNewQuota(59, today))
    }

    @Test
    fun wrongAnswerAddsToWrongBookAndResetsStage() {
        val p1 = SprintSrsEngine.applyReview(
            questionId = 1,
            current = null,
            rating = SelfRating.REMEMBERED,
            nowMillis = dec26Millis,
            capMillis = capMillis
        )
        assertEquals(1, p1.stage)
        assertFalse(p1.inWrongBook)

        val p2 = SprintSrsEngine.applyReview(
            questionId = 1,
            current = p1,
            rating = SelfRating.FORGOT,
            nowMillis = dec26Millis + 6 * 3_600_000L,
            capMillis = capMillis
        )
        assertEquals(0, p2.stage)
        assertTrue(p2.inWrongBook)
        assertEquals(1, p2.wrongCount)
        assertEquals(0, p2.consecutiveCorrect)
    }

    @Test
    fun twoConsecutiveCorrectAutoRemovesFromWrongBook() {
        val wrong = SprintSrsEngine.applyReview(
            questionId = 13,
            current = null,
            rating = SelfRating.FORGOT,
            nowMillis = dec26Millis,
            autoRemoveWrongThreshold = 2,
            capMillis = capMillis
        )
        assertTrue(wrong.inWrongBook)

        val c1 = SprintSrsEngine.applyReview(
            questionId = 13,
            current = wrong,
            rating = SelfRating.REMEMBERED,
            nowMillis = dec26Millis + 2 * 3_600_000L,
            autoRemoveWrongThreshold = 2,
            capMillis = capMillis
        )
        assertTrue(c1.inWrongBook)
        assertEquals(1, c1.consecutiveCorrect)

        val c2 = SprintSrsEngine.applyReview(
            questionId = 13,
            current = c1,
            rating = SelfRating.REMEMBERED,
            nowMillis = dec26Millis + 10 * 3_600_000L,
            autoRemoveWrongThreshold = 2,
            capMillis = capMillis
        )
        assertFalse(c2.inWrongBook)
        assertEquals(2, c2.consecutiveCorrect)
    }

    @Test
    fun nextReviewNeverExceedsExamCap() {
        val jan2 = LocalDateTime.of(LocalDate.of(2027, 1, 2), LocalTime.of(12, 0))
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()

        val capped = SprintSrsEngine.applyExamCap(
            nowMillis = jan2,
            rawIntervalHours = 96,
            capMillis = capMillis
        )
        assertTrue("Expected capped=$capped <= cap=$capMillis", capped <= capMillis)
    }

    @Test
    fun masteryStatusTransitionsCorrectly() {
        assertEquals(MasteryStatus.UNSEEN, SprintSrsEngine.masteryStatus(null))
        var p = SprintSrsEngine.applyReview(1, null, SelfRating.REMEMBERED, dec26Millis, capMillis = capMillis)
        assertEquals(MasteryStatus.LEARNING, SprintSrsEngine.masteryStatus(p))
        repeat(3) { idx ->
            p = SprintSrsEngine.applyReview(1, p, SelfRating.REMEMBERED, dec26Millis + (idx + 1) * 3_600_000L, capMillis = capMillis)
        }
        assertEquals(MasteryStatus.MASTERED, SprintSrsEngine.masteryStatus(p))
    }
}

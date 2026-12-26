package com.yingnayulv.arcgisreview.domain.srs

import com.yingnayulv.arcgisreview.data.local.QuestionProgressEntity
import com.yingnayulv.arcgisreview.model.MasteryStatus
import com.yingnayulv.arcgisreview.model.SelfRating
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Exam-compressed spaced repetition engine tuned for the ArcGIS Engine sprint
 * leading up to 2027-01-04 (cap at 2027-01-03 20:00 local time).
 */
object SprintSrsEngine {

    val EXAM_DATE: LocalDate = LocalDate.of(2027, 1, 4)
    val FINAL_REVIEW_CAP: LocalDateTime = LocalDateTime.of(LocalDate.of(2027, 1, 3), LocalTime.of(20, 0))

    // Compressed sprint ladder (in hours) for stages 0..5
    private const val HOUR_MS = 3_600_000L
    private val STAGE_INTERVAL_HOURS = intArrayOf(
        2,   // Stage 0: after wrong/forgot passes retry -> recheck in 2h
        6,   // Stage 1: first pass / fuzzy -> 6h
        24,  // Stage 2: 1 day
        48,  // Stage 3: 2 days
        96,  // Stage 4: 4 days
        120  // Stage 5: mastered -> pinned at final review cap
    )

    fun examCapMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long =
        FINAL_REVIEW_CAP.atZone(zoneId).toInstant().toEpochMilli()

    fun daysUntilExam(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, EXAM_DATE).coerceAtLeast(0)

    fun todayKey(today: LocalDate = LocalDate.now()): String = today.toString()

    /**
     * Suggests a daily new-question quota so that the first full pass completes
     * while leaving ~5 days before the exam for multi-round review.
     */
    fun recommendedDailyNewQuota(
        unseenCount: Int,
        today: LocalDate = LocalDate.now()
    ): Int {
        if (unseenCount <= 0) return 15
        val daysLeft = daysUntilExam(today)
        val targetFinishDays = when {
            daysLeft >= 8 -> min(4L, daysLeft - 4L)
            daysLeft >= 5 -> daysLeft - 2L
            daysLeft >= 2 -> daysLeft - 1L
            else -> 1L
        }.coerceAtLeast(1L)
        return ceil(unseenCount.toDouble() / targetFinishDays.toDouble()).toInt().coerceIn(5, 59)
    }

    fun applyExamCap(
        nowMillis: Long,
        rawIntervalHours: Int,
        capMillis: Long = examCapMillis()
    ): Long {
        val candidate = nowMillis + rawIntervalHours * HOUR_MS
        if (nowMillis >= capMillis) {
            return candidate
        }
        if (candidate <= capMillis) {
            return candidate
        }
        val remaining = capMillis - nowMillis
        return if (remaining > 12L * HOUR_MS) {
            min(capMillis, nowMillis + max(2L * HOUR_MS, remaining / 2L))
        } else {
            capMillis
        }
    }

    fun intervalHoursForStage(stage: Int): Int =
        STAGE_INTERVAL_HOURS[stage.coerceIn(0, STAGE_INTERVAL_HOURS.lastIndex)]

    fun masteryStatus(progress: QuestionProgressEntity?): MasteryStatus {
        if (progress == null || progress.reviewCount == 0) return MasteryStatus.UNSEEN
        if (progress.stage >= 4 && !progress.inWrongBook) return MasteryStatus.MASTERED
        return MasteryStatus.LEARNING
    }

    fun isDueForReview(progress: QuestionProgressEntity?, nowMillis: Long): Boolean {
        if (progress == null || progress.reviewCount == 0) return false
        return progress.nextReviewAt <= nowMillis
    }

    fun applyReview(
        questionId: Int,
        current: QuestionProgressEntity?,
        rating: SelfRating,
        nowMillis: Long,
        autoRemoveWrongThreshold: Int = 2,
        isInSessionRetry: Boolean = false,
        capMillis: Long = examCapMillis()
    ): QuestionProgressEntity {
        val base = current ?: QuestionProgressEntity(questionId = questionId)
        val threshold = autoRemoveWrongThreshold.coerceIn(1, 3)

        return when (rating) {
            SelfRating.FORGOT -> {
                val nextAt = applyExamCap(nowMillis, intervalHoursForStage(0), capMillis)
                base.copy(
                    stage = 0,
                    intervalHours = ((nextAt - nowMillis) / HOUR_MS).toInt().coerceAtLeast(1),
                    nextReviewAt = nextAt,
                    lastReviewedAt = nowMillis,
                    reviewCount = base.reviewCount + 1,
                    wrongCount = base.wrongCount + 1,
                    consecutiveCorrect = 0,
                    inWrongBook = true,
                    lastWrongAt = nowMillis
                )
            }

            SelfRating.FUZZY -> {
                val nextStage = max(1, base.stage - 1)
                val rawHours = intervalHoursForStage(1) // 6h short interval
                val nextAt = applyExamCap(nowMillis, rawHours, capMillis)
                base.copy(
                    stage = nextStage,
                    intervalHours = ((nextAt - nowMillis) / HOUR_MS).toInt().coerceAtLeast(1),
                    nextReviewAt = nextAt,
                    lastReviewedAt = nowMillis,
                    reviewCount = base.reviewCount + 1,
                    wrongCount = base.wrongCount + 1,
                    consecutiveCorrect = 0,
                    inWrongBook = true,
                    lastWrongAt = nowMillis
                )
            }

            SelfRating.REMEMBERED -> {
                val nextStage = if (isInSessionRetry) {
                    max(0, base.stage)
                } else {
                    min(5, if (base.reviewCount == 0) 1 else base.stage + 1)
                }
                val newConsecutive = base.consecutiveCorrect + 1
                val stillWrong = if (base.inWrongBook) {
                    newConsecutive < threshold
                } else {
                    false
                }
                val nextAt = if (nextStage >= 5 && nowMillis < capMillis) {
                    capMillis
                } else {
                    applyExamCap(nowMillis, intervalHoursForStage(nextStage), capMillis)
                }
                base.copy(
                    stage = nextStage,
                    intervalHours = ((nextAt - nowMillis) / HOUR_MS).toInt().coerceAtLeast(1),
                    nextReviewAt = nextAt,
                    lastReviewedAt = nowMillis,
                    reviewCount = base.reviewCount + 1,
                    correctCount = base.correctCount + 1,
                    consecutiveCorrect = newConsecutive,
                    inWrongBook = stillWrong
                )
            }
        }
    }

    /**
     * Preview human-readable next interval for UI rating buttons.
     */
    fun previewIntervalLabel(
        current: QuestionProgressEntity?,
        rating: SelfRating,
        nowMillis: Long,
        isInSessionRetry: Boolean = false,
        capMillis: Long = examCapMillis()
    ): String {
        if (rating == SelfRating.FORGOT) return "本轮重刷"
        val updated = applyReview(
            questionId = current?.questionId ?: 0,
            current = current,
            rating = rating,
            nowMillis = nowMillis,
            isInSessionRetry = isInSessionRetry,
            capMillis = capMillis
        )
        return formatDurationFromNow(updated.nextReviewAt - nowMillis, updated.stage >= 5)
    }

    fun formatDurationFromNow(diffMillis: Long, isMastered: Boolean = false): String {
        if (diffMillis <= 0L) return "立即复习"
        val hours = (diffMillis + HOUR_MS / 2) / HOUR_MS
        return when {
            isMastered -> "终极复盘"
            hours < 1L -> "1小时内"
            hours < 24L -> "${hours}小时后"
            else -> {
                val days = hours / 24.0
                if (days % 1.0 == 0.0 || days >= 1.9) {
                    "${Math.round(days)}天后"
                } else {
                    "${String.format("%.1f", days)}天后"
                }
            }
        }
    }

    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return "从未"
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1 -> "刚刚"
            minutes < 60 -> "${minutes}分钟前"
            hours < 24 -> "${hours}小时前"
            days == 1L -> "昨天"
            days < 7 -> "${days}天前"
            else -> {
                val d = Instant.ofEpochMilli(timestampMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                "${d.monthValue}月${d.dayOfMonth}日"
            }
        }
    }
}

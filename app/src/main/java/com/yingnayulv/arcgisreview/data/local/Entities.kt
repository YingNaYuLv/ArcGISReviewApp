package com.yingnayulv.arcgisreview.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "question_progress")
data class QuestionProgressEntity(
    @PrimaryKey val questionId: Int,
    val stage: Int = 0,
    val intervalHours: Int = 0,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val reviewCount: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val consecutiveCorrect: Int = 0,
    val inWrongBook: Boolean = false,
    val lastWrongAt: Long = 0L,
    val userDraftNote: String = ""
)

@Entity(tableName = "daily_log")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String,
    val newLearnedCount: Int = 0,
    val reviewedCount: Int = 0,
    val studySeconds: Int = 0
)

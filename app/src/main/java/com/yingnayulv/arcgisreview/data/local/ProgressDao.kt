package com.yingnayulv.arcgisreview.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM question_progress")
    fun observeAllProgress(): Flow<List<QuestionProgressEntity>>

    @Query("SELECT * FROM question_progress WHERE questionId = :questionId LIMIT 1")
    suspend fun getProgress(questionId: Int): QuestionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: QuestionProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgressList(entities: List<QuestionProgressEntity>)

    @Query("SELECT * FROM daily_log WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyLog(dateKey: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_log WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyLogEntity?

    @Query("SELECT * FROM daily_log ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentDailyLogs(): Flow<List<DailyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(entity: DailyLogEntity)

    @Query("DELETE FROM question_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM daily_log")
    suspend fun clearAllDailyLogs()
}

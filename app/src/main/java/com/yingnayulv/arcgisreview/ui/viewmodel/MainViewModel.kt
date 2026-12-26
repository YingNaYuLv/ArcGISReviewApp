package com.yingnayulv.arcgisreview.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yingnayulv.arcgisreview.ArcGISReviewApplication
import com.yingnayulv.arcgisreview.data.local.DailyLogEntity
import com.yingnayulv.arcgisreview.data.local.QuestionProgressEntity
import com.yingnayulv.arcgisreview.domain.srs.SprintSrsEngine
import com.yingnayulv.arcgisreview.model.AppSettings
import com.yingnayulv.arcgisreview.model.ChapterSummary
import com.yingnayulv.arcgisreview.model.MasteryStatus
import com.yingnayulv.arcgisreview.model.Question
import com.yingnayulv.arcgisreview.model.QuestionType
import com.yingnayulv.arcgisreview.model.SelfRating
import com.yingnayulv.arcgisreview.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val allQuestions: List<Question> = emptyList(),
    val progressMap: Map<Int, QuestionProgressEntity> = emptyMap(),
    val settings: AppSettings = AppSettings(),
    val daysLeft: Long = 0L,
    val totalCount: Int = 59,
    val unseenCount: Int = 59,
    val learningCount: Int = 0,
    val masteredCount: Int = 0,
    val dueReviewCount: Int = 0,
    val todayNewCount: Int = 0,
    val todayReviewCount: Int = 0,
    val remainingNewQuota: Int = 15,
    val recommendedQuota: Int = 15,
    val wrongCount: Int = 0,
    val codeQuestionCount: Int = 7,
    val recentLogs: List<DailyLogEntity> = emptyList(),
    val chapterSummaries: List<ChapterSummary> = emptyList(),
    val nowMillis: Long = System.currentTimeMillis()
)

data class ActiveSessionRequest(
    val title: String,
    val subtitle: String,
    val questionIds: List<Int>,
    val sessionKey: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ArcGISReviewApplication
    private val repo = app.questionRepository
    private val dao = app.database.progressDao()
    private val settingsStore = app.settingsStore

    val allQuestions: List<Question> = repo.allQuestions

    private val nowTicker = MutableStateFlow(System.currentTimeMillis())

    val activeSessionRequest = MutableStateFlow<ActiveSessionRequest?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        dao.observeAllProgress(),
        dao.observeRecentDailyLogs(),
        settingsStore.settingsFlow,
        nowTicker
    ) { progressList, recentLogs, settings, now ->
        val progressMap = progressList.associateBy { it.questionId }
        val todayKey = SprintSrsEngine.todayKey()
        val todayLog = recentLogs.firstOrNull { it.dateKey == todayKey }
        val daysLeft = SprintSrsEngine.daysUntilExam()

        var unseen = 0
        var learning = 0
        var mastered = 0
        var due = 0
        var wrong = 0

        for (q in allQuestions) {
            val p = progressMap[q.id]
            when (SprintSrsEngine.masteryStatus(p)) {
                MasteryStatus.UNSEEN -> unseen++
                MasteryStatus.LEARNING -> learning++
                MasteryStatus.MASTERED -> mastered++
            }
            if (SprintSrsEngine.isDueForReview(p, now)) due++
            if (p?.inWrongBook == true) wrong++
        }

        val todayNew = todayLog?.newLearnedCount ?: 0
        val todayReview = todayLog?.reviewedCount ?: 0
        val remainingQuota = (settings.dailyNewQuota - todayNew).coerceAtLeast(0).coerceAtMost(unseen)
        val recommended = SprintSrsEngine.recommendedDailyNewQuota(unseen)

        val chapterSummaries = allQuestions
            .groupBy { it.chapterId }
            .entries
            .sortedBy { it.key }
            .map { (chapterId, qList) ->
                var chUnseen = 0
                var chLearning = 0
                var chMastered = 0
                var chWrong = 0
                for (q in qList) {
                    val p = progressMap[q.id]
                    when (SprintSrsEngine.masteryStatus(p)) {
                        MasteryStatus.UNSEEN -> chUnseen++
                        MasteryStatus.LEARNING -> chLearning++
                        MasteryStatus.MASTERED -> chMastered++
                    }
                    if (p?.inWrongBook == true) chWrong++
                }
                ChapterSummary(
                    chapterId = chapterId,
                    chapterTitle = qList.first().chapterTitle,
                    totalCount = qList.size,
                    unseenCount = chUnseen,
                    learningCount = chLearning,
                    masteredCount = chMastered,
                    wrongCount = chWrong
                )
            }

        DashboardUiState(
            allQuestions = allQuestions,
            progressMap = progressMap,
            settings = settings,
            daysLeft = daysLeft,
            totalCount = allQuestions.size,
            unseenCount = unseen,
            learningCount = learning,
            masteredCount = mastered,
            dueReviewCount = due,
            todayNewCount = todayNew,
            todayReviewCount = todayReview,
            remainingNewQuota = remainingQuota,
            recommendedQuota = recommended,
            wrongCount = wrong,
            codeQuestionCount = allQuestions.count { it.isCodeQuestion },
            recentLogs = recentLogs,
            chapterSummaries = chapterSummaries,
            nowMillis = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            allQuestions = allQuestions,
            daysLeft = SprintSrsEngine.daysUntilExam(),
            totalCount = allQuestions.size,
            unseenCount = allQuestions.size,
            recommendedQuota = SprintSrsEngine.recommendedDailyNewQuota(allQuestions.size),
            codeQuestionCount = allQuestions.count { it.isCodeQuestion }
        )
    )

    fun refreshTime() {
        nowTicker.value = System.currentTimeMillis()
    }

    fun getTodayNewIds(): List<Int> {
        val state = uiState.value
        val count = state.remainingNewQuota.takeIf { it > 0 }
            ?: state.unseenCount.coerceAtMost(state.settings.dailyNewQuota)
        return allQuestions
            .filter { SprintSrsEngine.masteryStatus(state.progressMap[it.id]) == MasteryStatus.UNSEEN }
            .take(count)
            .map { it.id }
    }

    fun getDueReviewIds(): List<Int> {
        val now = System.currentTimeMillis()
        val state = uiState.value
        return allQuestions
            .filter { SprintSrsEngine.isDueForReview(state.progressMap[it.id], now) }
            .sortedBy { state.progressMap[it.id]?.nextReviewAt ?: 0L }
            .map { it.id }
    }

    fun getWrongBookIds(chapterFilter: Int? = null, typeFilter: QuestionType? = null): List<Int> {
        val state = uiState.value
        return allQuestions
            .filter { q ->
                state.progressMap[q.id]?.inWrongBook == true &&
                    (chapterFilter == null || q.chapterId == chapterFilter) &&
                    (typeFilter == null || q.type == typeFilter)
            }
            .sortedByDescending { state.progressMap[it.id]?.lastWrongAt ?: 0L }
            .map { it.id }
    }

    fun getFinalReviewIds(): List<Int> {
        val state = uiState.value
        return allQuestions
            .sortedWith(
                compareByDescending<Question> { state.progressMap[it.id]?.inWrongBook == true }
                    .thenByDescending { state.progressMap[it.id]?.wrongCount ?: 0 }
                    .thenBy { state.progressMap[it.id]?.stage ?: 0 }
                    .thenBy { it.id }
            )
            .map { it.id }
    }

    fun prepareSession(title: String, subtitle: String, questionIds: List<Int>) {
        if (questionIds.isEmpty()) return
        activeSessionRequest.value = ActiveSessionRequest(
            title = title,
            subtitle = subtitle,
            questionIds = questionIds,
            sessionKey = System.currentTimeMillis()
        )
    }

    fun clearSessionRequest() {
        activeSessionRequest.value = null
    }

    fun recordReview(
        questionId: Int,
        rating: SelfRating,
        isInSessionRetry: Boolean
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val current = dao.getProgress(questionId)
            val wasUnseen = current == null || current.reviewCount == 0
            val settings = uiState.value.settings

            val updated = SprintSrsEngine.applyReview(
                questionId = questionId,
                current = current,
                rating = rating,
                nowMillis = now,
                autoRemoveWrongThreshold = settings.autoRemoveWrongThreshold,
                isInSessionRetry = isInSessionRetry
            )
            dao.upsertProgress(updated)

            if (!isInSessionRetry) {
                val key = SprintSrsEngine.todayKey()
                val log = dao.getDailyLog(key) ?: DailyLogEntity(dateKey = key)
                dao.upsertDailyLog(
                    if (wasUnseen) {
                        log.copy(newLearnedCount = log.newLearnedCount + 1)
                    } else {
                        log.copy(reviewedCount = log.reviewedCount + 1)
                    }
                )
            }
            nowTicker.value = now
        }
    }

    fun markQuestionAsFuzzy(questionId: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val current = dao.getProgress(questionId)
            val updated = SprintSrsEngine.applyReview(
                questionId = questionId,
                current = current,
                rating = SelfRating.FUZZY,
                nowMillis = now,
                autoRemoveWrongThreshold = uiState.value.settings.autoRemoveWrongThreshold,
                isInSessionRetry = false
            )
            // Keep correct count intact if it had just been answered correctly; ensure it enters wrong book with short interval
            dao.upsertProgress(updated.copy(
                correctCount = current?.correctCount ?: 0,
                inWrongBook = true
            ))
            nowTicker.value = now
        }
    }

    fun saveDraftNote(questionId: Int, note: String) {
        viewModelScope.launch {
            val current = dao.getProgress(questionId) ?: QuestionProgressEntity(questionId = questionId)
            dao.upsertProgress(current.copy(userDraftNote = note))
        }
    }

    fun setInWrongBook(questionId: Int, inWrongBook: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val current = dao.getProgress(questionId) ?: QuestionProgressEntity(questionId = questionId)
            dao.upsertProgress(
                current.copy(
                    inWrongBook = inWrongBook,
                    lastWrongAt = if (inWrongBook) now else current.lastWrongAt,
                    consecutiveCorrect = if (inWrongBook) 0 else current.consecutiveCorrect
                )
            )
            nowTicker.value = now
        }
    }

    fun batchAddWrongQuestions(questionIds: Collection<Int>) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val entities = questionIds.map { qid ->
                val cur = dao.getProgress(qid) ?: QuestionProgressEntity(questionId = qid)
                cur.copy(
                    inWrongBook = true,
                    wrongCount = cur.wrongCount + 1,
                    consecutiveCorrect = 0,
                    lastWrongAt = now
                )
            }
            if (entities.isNotEmpty()) {
                dao.upsertProgressList(entities)
            }
            nowTicker.value = now
        }
    }

    fun setDailyNewQuota(quota: Int) {
        viewModelScope.launch { settingsStore.setDailyNewQuota(quota) }
    }

    fun setAutoRemoveWrongThreshold(threshold: Int) {
        viewModelScope.launch { settingsStore.setAutoRemoveWrongThreshold(threshold) }
    }

    fun setInstantJudgeSingle(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setInstantJudgeSingle(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun cycleThemeMode() {
        val next = when (uiState.value.settings.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            dao.clearAllProgress()
            dao.clearAllDailyLogs()
            nowTicker.value = System.currentTimeMillis()
        }
    }
}

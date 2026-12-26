package com.yingnayulv.arcgisreview.model

import kotlinx.serialization.Serializable

@Serializable
enum class QuestionType(val label: String) {
    SINGLE_CHOICE("单选题"),
    MULTI_CHOICE("多选题"),
    TRUE_FALSE("判断题"),
    SHORT_ANSWER("简答题")
}

@Serializable
data class OptionItem(
    val key: String,
    val text: String
)

@Serializable
data class Question(
    val id: Int,
    val chapterId: Int,
    val chapterTitle: String,
    val type: QuestionType,
    val isCodeQuestion: Boolean = false,
    val stem: String,
    val codeSnippet: String? = null,
    val subQuestions: List<String> = emptyList(),
    val imageAsset: String? = null,
    val options: List<OptionItem> = emptyList(),
    val answer: List<String> = emptyList(),
    val referenceAnswer: String? = null,
    val explanation: String? = null
) {
    val isObjective: Boolean
        get() = type != QuestionType.SHORT_ANSWER

    val shortTypeLabel: String
        get() = when {
            type == QuestionType.SHORT_ANSWER && isCodeQuestion -> "代码阅读"
            type == QuestionType.SHORT_ANSWER -> "简答"
            type == QuestionType.SINGLE_CHOICE -> "单选"
            type == QuestionType.MULTI_CHOICE -> "多选"
            else -> "判断"
        }

    val chapterShortLabel: String
        get() = "第${chapterId}章"
}

enum class MasteryStatus(val label: String) {
    UNSEEN("未学"),
    LEARNING("学习中"),
    MASTERED("已掌握")
}

enum class SelfRating {
    FORGOT,
    FUZZY,
    REMEMBERED
}

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色")
}

data class AppSettings(
    val dailyNewQuota: Int = 15,
    val autoRemoveWrongThreshold: Int = 2,
    val instantJudgeSingle: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

data class ChapterSummary(
    val chapterId: Int,
    val chapterTitle: String,
    val totalCount: Int,
    val unseenCount: Int,
    val learningCount: Int,
    val masteredCount: Int,
    val wrongCount: Int
) {
    val masteredRatio: Float
        get() = if (totalCount == 0) 0f else masteredCount.toFloat() / totalCount
    val touchedRatio: Float
        get() = if (totalCount == 0) 0f else (learningCount + masteredCount).toFloat() / totalCount
}

enum class MockExamMode(val title: String, val subtitle: String) {
    QUICK_20("20 题快速冲刺", "随机抽取客观题与简答混合自测"),
    OBJECTIVE_49("49 题客观题全测", "覆盖全部单选、多选、判断题"),
    FULL_59("59 题全真模拟", "全题库随机顺序，考前终极检验")
}

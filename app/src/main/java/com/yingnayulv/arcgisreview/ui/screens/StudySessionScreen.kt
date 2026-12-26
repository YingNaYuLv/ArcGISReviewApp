package com.yingnayulv.arcgisreview.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yingnayulv.arcgisreview.data.local.QuestionProgressEntity
import com.yingnayulv.arcgisreview.domain.srs.SprintSrsEngine
import com.yingnayulv.arcgisreview.model.Question
import com.yingnayulv.arcgisreview.model.QuestionType
import com.yingnayulv.arcgisreview.model.SelfRating
import com.yingnayulv.arcgisreview.ui.components.CSharpCodeBlock
import com.yingnayulv.arcgisreview.ui.components.QuestionImageCard
import com.yingnayulv.arcgisreview.ui.components.TagChip
import com.yingnayulv.arcgisreview.ui.theme.AmberAccent
import com.yingnayulv.arcgisreview.ui.theme.AmberContainer
import com.yingnayulv.arcgisreview.ui.theme.DangerRed
import com.yingnayulv.arcgisreview.ui.theme.DangerContainer
import com.yingnayulv.arcgisreview.ui.theme.InfoBlue
import com.yingnayulv.arcgisreview.ui.theme.InfoContainer
import com.yingnayulv.arcgisreview.ui.theme.SuccessContainer
import com.yingnayulv.arcgisreview.ui.theme.SuccessGreen

private data class QueueEntry(
    val question: Question,
    val isRetry: Boolean = false
)

@Composable
fun StudySessionScreen(
    title: String,
    initialQuestions: List<Question>,
    progressMap: Map<Int, QuestionProgressEntity>,
    instantJudgeSingle: Boolean,
    onRecordReview: (questionId: Int, rating: SelfRating, isInSessionRetry: Boolean) -> Unit,
    onMarkFuzzy: (questionId: Int) -> Unit,
    onSaveDraftNote: (questionId: Int, note: String) -> Unit,
    onClose: () -> Unit
) {
    val queue = remember(initialQuestions) {
        mutableStateListOf<QueueEntry>().apply {
            addAll(initialQuestions.map { QueueEntry(it, isRetry = false) })
        }
    }
    var currentIndex by remember(initialQuestions) { mutableIntStateOf(0) }
    var firstPassCorrect by remember(initialQuestions) { mutableIntStateOf(0) }
    var retryCount by remember(initialQuestions) { mutableIntStateOf(0) }
    var fuzzyMarkedCount by remember(initialQuestions) { mutableIntStateOf(0) }

    val totalUnique = initialQuestions.size
    val isFinished = currentIndex >= queue.size

    if (isFinished) {
        SessionCompletedView(
            title = title,
            totalUnique = totalUnique,
            firstPassCorrect = firstPassCorrect,
            retryCount = retryCount,
            fuzzyMarkedCount = fuzzyMarkedCount,
            onDone = onClose
        )
        return
    }

    val entry = queue[currentIndex]
    val question = entry.question
    val progress = progressMap[question.id]

    // Per-card state reset whenever index moves
    var selectedKeys by remember(currentIndex, question.id) { mutableStateOf(setOf<String>()) }
    var submitted by remember(currentIndex, question.id) { mutableStateOf(false) }
    var isAnswerCorrect by remember(currentIndex, question.id) { mutableStateOf(false) }
    var answerRevealed by remember(currentIndex, question.id) { mutableStateOf(false) }
    var showDraftBox by remember(currentIndex, question.id) { mutableStateOf(false) }
    var draftText by remember(currentIndex, question.id) { mutableStateOf(progress?.userDraftNote.orEmpty()) }
    var markedFuzzyThisCard by remember(currentIndex, question.id) { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    fun submitObjective() {
        if (submitted || selectedKeys.isEmpty()) return
        val correctSet = question.answer.toSet()
        val correct = selectedKeys == correctSet
        submitted = true
        isAnswerCorrect = correct
        if (correct) {
            if (!entry.isRetry) firstPassCorrect++
            onRecordReview(question.id, SelfRating.REMEMBERED, entry.isRetry)
        } else {
            retryCount++
            onRecordReview(question.id, SelfRating.FORGOT, entry.isRetry)
            // Schedule in-session re-queue (2 slots later or at the end)
            val insertPos = (currentIndex + 3).coerceAtMost(queue.size)
            queue.add(insertPos, QueueEntry(question, isRetry = true))
        }
    }

    fun rateShortAnswer(rating: SelfRating) {
        if (question.type == QuestionType.SHORT_ANSWER) {
            onSaveDraftNote(question.id, draftText)
        }
        when (rating) {
            SelfRating.FORGOT -> {
                retryCount++
                onRecordReview(question.id, SelfRating.FORGOT, entry.isRetry)
                val insertPos = (currentIndex + 3).coerceAtMost(queue.size)
                queue.add(insertPos, QueueEntry(question, isRetry = true))
            }
            SelfRating.FUZZY -> {
                fuzzyMarkedCount++
                onRecordReview(question.id, SelfRating.FUZZY, entry.isRetry)
            }
            SelfRating.REMEMBERED -> {
                if (!entry.isRetry) firstPassCorrect++
                onRecordReview(question.id, SelfRating.REMEMBERED, entry.isRetry)
            }
        }
        currentIndex++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top header bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "返回"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "第 ${currentIndex + 1} / ${queue.size} 题" +
                            if (queue.size > totalUnique) "（含回炉 ${queue.size - totalUnique}）" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (entry.isRetry) {
                    TagChip(
                        text = "回炉重刷",
                        containerColor = DangerContainer,
                        contentColor = DangerRed
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { ((currentIndex).toFloat() / queue.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }

        // Scrollable card body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Metadata badges
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagChip(
                            text = "第 ${question.id} 题",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        TagChip(text = question.shortTypeLabel)
                        TagChip(
                            text = question.chapterShortLabel,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (question.isCodeQuestion && question.type != QuestionType.SHORT_ANSWER) {
                            TagChip(
                                text = "C#",
                                containerColor = InfoContainer,
                                contentColor = InfoBlue
                            )
                        }
                    }

                    // Stem
                    Text(
                        text = question.stem,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Optional image (Q5, Q6, Q8, Q9, Q14)
                    question.imageAsset?.let { asset ->
                        QuestionImageCard(imageAsset = asset)
                    }

                    // Optional C# code block (Q22, Q26, Q39, Q54, Q58, Q59)
                    question.codeSnippet?.let { code ->
                        CSharpCodeBlock(code = code)
                    }

                    // Sub-questions for code reading items (54, 58, 59)
                    if (question.subQuestions.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "请回答：",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            question.subQuestions.forEach { sq ->
                                Text(
                                    text = sq,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Interactive answer area
            if (question.isObjective) {
                val isMulti = question.type == QuestionType.MULTI_CHOICE
                if (isMulti && !submitted) {
                    Text(
                        text = "多选题：请选择所有正确选项后点击「提交答案」",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEach { option ->
                        val isSelected = option.key in selectedKeys
                        val isCorrectKey = option.key in question.answer
                        val useMono = question.id == 13

                        ObjectiveOptionRow(
                            key = option.key,
                            text = option.text,
                            isSelected = isSelected,
                            submitted = submitted,
                            isCorrectKey = isCorrectKey,
                            useMonospace = useMono,
                            isTrueFalse = question.type == QuestionType.TRUE_FALSE,
                            onClick = {
                                if (submitted) return@ObjectiveOptionRow
                                if (isMulti) {
                                    selectedKeys = if (isSelected) {
                                        selectedKeys - option.key
                                    } else {
                                        selectedKeys + option.key
                                    }
                                } else {
                                    selectedKeys = setOf(option.key)
                                    if (instantJudgeSingle) {
                                        submitObjective()
                                    }
                                }
                            }
                        )
                    }
                }

                // Result + explanation after submit
                AnimatedVisibility(visible = submitted) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val bannerBg = if (isAnswerCorrect) SuccessContainer else DangerContainer
                        val bannerFg = if (isAnswerCorrect) SuccessGreen else DangerRed
                        val bannerText = if (isAnswerCorrect) {
                            if (markedFuzzyThisCard) "已标记模糊，缩短至 6 小时后复习并加入错题本"
                            else if (entry.isRetry) "回炉通过！将继续保持巩固节奏"
                            else "回答正确！已按压缩曲线推进下一轮复习"
                        } else {
                            "回答错误 · 正确答案：${question.answer.joinToString("")}（已加入本轮末尾回炉重刷）"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bannerBg)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isAnswerCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.Close,
                                contentDescription = null,
                                tint = bannerFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = bannerFg
                            )
                        }

                        if (!question.explanation.isNullOrBlank()) {
                            ExplanationCard(
                                title = "重点解析（原版）",
                                content = question.explanation
                            )
                        }
                    }
                }
            } else {
                // Short-answer / code reading: optional scratchpad + revealable reference answer
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDraftBox = !showDraftBox }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (draftText.isNotBlank()) "思考草稿（已保存）" else "展开思考草稿区（可选）",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Icon(
                                imageVector = if (showDraftBox) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = showDraftBox) {
                            OutlinedTextField(
                                value = draftText,
                                onValueChange = {
                                    draftText = it
                                    onSaveDraftNote(question.id, it)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                minLines = 3,
                                maxLines = 8,
                                placeholder = {
                                    Text("写下关键要点或接口名，主动回忆记忆更牢…")
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = answerRevealed) {
                    ExplanationCard(
                        title = "参考答案（原版）",
                        content = question.referenceAnswer.orEmpty()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        // Bottom action bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (question.isObjective) {
                    if (!submitted) {
                        Button(
                            onClick = { submitObjective() },
                            enabled = selectedKeys.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (question.type == QuestionType.MULTI_CHOICE) "提交答案" else "确认提交",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isAnswerCorrect && !markedFuzzyThisCard) {
                                OutlinedButton(
                                    onClick = {
                                        markedFuzzyThisCard = true
                                        fuzzyMarkedCount++
                                        onMarkFuzzy(question.id)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("有点模糊", color = AmberAccent, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Button(
                                onClick = { currentIndex++ },
                                modifier = Modifier
                                    .weight(if (isAnswerCorrect && !markedFuzzyThisCard) 1.3f else 1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (currentIndex + 1 >= queue.size) "完成本轮" else "下一题",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    if (!answerRevealed) {
                        Button(
                            onClick = { answerRevealed = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "查看参考答案",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        val now = System.currentTimeMillis()
                        val fuzzyLabel = SprintSrsEngine.previewIntervalLabel(
                            progress, SelfRating.FUZZY, now, entry.isRetry
                        )
                        val rememberLabel = SprintSrsEngine.previewIntervalLabel(
                            progress, SelfRating.REMEMBERED, now, entry.isRetry
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RatingButton(
                                modifier = Modifier.weight(1f),
                                label = "没记住",
                                subLabel = "本轮重刷",
                                containerColor = DangerContainer,
                                contentColor = DangerRed,
                                onClick = { rateShortAnswer(SelfRating.FORGOT) }
                            )
                            RatingButton(
                                modifier = Modifier.weight(1f),
                                label = "模糊",
                                subLabel = fuzzyLabel,
                                containerColor = AmberContainer,
                                contentColor = AmberAccent,
                                onClick = { rateShortAnswer(SelfRating.FUZZY) }
                            )
                            RatingButton(
                                modifier = Modifier.weight(1f),
                                label = "记住了",
                                subLabel = rememberLabel,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen,
                                onClick = { rateShortAnswer(SelfRating.REMEMBERED) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObjectiveOptionRow(
    key: String,
    text: String,
    isSelected: Boolean,
    submitted: Boolean,
    isCorrectKey: Boolean,
    useMonospace: Boolean,
    isTrueFalse: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        submitted && isCorrectKey -> SuccessContainer.copy(alpha = 0.85f)
        submitted && isSelected && !isCorrectKey -> DangerContainer.copy(alpha = 0.85f)
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = when {
        submitted && isCorrectKey -> SuccessGreen
        submitted && isSelected && !isCorrectKey -> DangerRed
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val badgeBg = when {
        submitted && isCorrectKey -> SuccessGreen
        submitted && isSelected && !isCorrectKey -> DangerRed
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when {
        submitted && (isCorrectKey || isSelected) -> Color.White
        isSelected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.4.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = !submitted, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isTrueFalse) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = key,
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeFg
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = if (useMonospace) FontFamily.Monospace else FontFamily.Default,
                fontWeight = if (isTrueFalse) FontWeight.Medium else FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (submitted && isCorrectKey) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "正确",
                tint = SuccessGreen,
                modifier = Modifier.size(20.dp)
            )
        } else if (submitted && isSelected && !isCorrectKey) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "错误",
                tint = DangerRed,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ExplanationCard(
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RatingButton(
    modifier: Modifier = Modifier,
    label: String,
    subLabel: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = containerColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun SessionCompletedView(
    title: String,
    totalUnique: Int,
    firstPassCorrect: Int,
    retryCount: Int,
    fuzzyMarkedCount: Int,
    onDone: () -> Unit
) {
    val accuracy = if (totalUnique == 0) 0 else (firstPassCorrect * 100 / totalUnique)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SuccessContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TaskAlt,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Text(
                    text = "本轮已完成！",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SummaryStat("题量", "$totalUnique")
                    SummaryStat("首轮正确", "$accuracy%")
                    SummaryStat("回炉次数", "$retryCount")
                    SummaryStat("标记模糊", "$fuzzyMarkedCount")
                }

                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("返回冲刺首页", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

package com.yingnayulv.arcgisreview.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yingnayulv.arcgisreview.model.MockExamMode
import com.yingnayulv.arcgisreview.model.Question
import com.yingnayulv.arcgisreview.model.QuestionType
import com.yingnayulv.arcgisreview.ui.components.CSharpCodeBlock
import com.yingnayulv.arcgisreview.ui.components.QuestionImageCard
import com.yingnayulv.arcgisreview.ui.components.TagChip
import com.yingnayulv.arcgisreview.ui.theme.DangerContainer
import com.yingnayulv.arcgisreview.ui.theme.DangerRed
import com.yingnayulv.arcgisreview.ui.theme.SuccessContainer
import com.yingnayulv.arcgisreview.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun MockExamScreen(
    allQuestions: List<Question>,
    onBatchAddWrong: (Collection<Int>) -> Unit,
    onClose: () -> Unit
) {
    var selectedMode by remember { mutableStateOf<MockExamMode?>(null) }
    var examQuestions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var submitted by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var wrongSynced by remember { mutableStateOf(false) }

    val objectiveAnswers = remember { mutableStateMapOf<Int, Set<String>>() }
    val shortSelfPass = remember { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(selectedMode, submitted) {
        if (selectedMode != null && !submitted) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    if (selectedMode == null) {
        // Setup screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                }
                Text("考前随机模拟测试", style = MaterialTheme.typography.headlineMedium)
            }

            Text(
                text = "模拟考随机抽题并计时，交卷后自动判分客观题、支持简答题核对自评，并可一键将错题同步至错题本。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MockExamMode.entries.forEach { mode ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            objectiveAnswers.clear()
                            shortSelfPass.clear()
                            elapsedSeconds = 0
                            currentIndex = 0
                            submitted = false
                            wrongSynced = false
                            examQuestions = when (mode) {
                                MockExamMode.QUICK_20 -> allQuestions.shuffled().take(20)
                                MockExamMode.OBJECTIVE_49 -> allQuestions.filter { it.isObjective }.shuffled()
                                MockExamMode.FULL_59 -> allQuestions.shuffled()
                            }
                            selectedMode = mode
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(mode.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)

    if (submitted) {
        val objectiveList = examQuestions.filter { it.isObjective }
        val shortList = examQuestions.filter { !it.isObjective }
        val correctObj = objectiveList.count { (objectiveAnswers[it.id] ?: emptySet()) == it.answer.toSet() }
        val passedShort = shortList.count { shortSelfPass[it.id] == true }
        val totalScore = correctObj + passedShort
        val totalCount = examQuestions.size
        val pct = if (totalCount == 0) 0 else totalScore * 100 / totalCount

        val wrongIds = buildList {
            objectiveList.forEach { q ->
                if ((objectiveAnswers[q.id] ?: emptySet()) != q.answer.toSet()) add(q.id)
            }
            shortList.forEach { q ->
                if (shortSelfPass[q.id] != true) add(q.id)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                }
                Text("模考成绩单", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TagChip(text = "用时 $timeText")
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$pct 分",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val shortPart = if (shortList.isNotEmpty()) " · 简答 $passedShort/${shortList.size}" else ""
                            Text(
                                text = "答对/自评通过 $totalScore / $totalCount 题（客观题 $correctObj/${objectiveList.size}$shortPart）",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (wrongIds.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        onBatchAddWrong(wrongIds)
                                        wrongSynced = true
                                    },
                                    enabled = !wrongSynced,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        if (wrongSynced) "已同步 ${wrongIds.size} 道错题到错题本"
                                        else "一键将 ${wrongIds.size} 道错题加入错题本"
                                    )
                                }
                            }
                        }
                    }
                }

                items(examQuestions, key = { it.id }) { q ->
                    val isRight = if (q.isObjective) {
                        (objectiveAnswers[q.id] ?: emptySet()) == q.answer.toSet()
                    } else {
                        shortSelfPass[q.id] == true
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRight) Icons.Outlined.CheckCircle else Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = if (isRight) SuccessGreen else DangerRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "第 ${q.id} 题 · ${q.shortTypeLabel}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Text(q.stem, style = MaterialTheme.typography.bodyMedium)
                            if (q.isObjective) {
                                val mine = objectiveAnswers[q.id]?.sorted()?.joinToString("") ?: "未作答"
                                Text(
                                    text = "你的选择：$mine · 正确答案：${q.answer.joinToString("")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isRight) SuccessGreen else DangerRed,
                                    fontWeight = FontWeight.Medium
                                )
                                if (!q.explanation.isNullOrBlank()) {
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Text(
                                    text = q.referenceAnswer.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = shortSelfPass[q.id] == true,
                                        onCheckedChange = { shortSelfPass[q.id] = it }
                                    )
                                    Text("核对原版答案后标记为「答对了」", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Active exam flow
    val q = examQuestions[currentIndex]
    val selected = objectiveAnswers[q.id] ?: emptySet()
    val answeredCount = examQuestions.count {
        if (it.isObjective) (objectiveAnswers[it.id]?.isNotEmpty() == true)
        else (shortSelfPass.containsKey(it.id))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "退出")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(selectedMode!!.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "已答 $answeredCount / ${examQuestions.size} · 当前第 ${currentIndex + 1} 题",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(timeText, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelLarge)
                }
            }
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / examQuestions.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagChip("第 ${q.id} 题", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        TagChip(q.shortTypeLabel)
                        TagChip(q.chapterShortLabel, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        q.stem,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 26.sp)
                    )
                    q.imageAsset?.let { QuestionImageCard(it) }
                    q.codeSnippet?.let { CSharpCodeBlock(it) }
                    q.subQuestions.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                }
            }

            if (q.isObjective) {
                val isMulti = q.type == QuestionType.MULTI_CHOICE
                q.options.forEach { opt ->
                    val isSel = opt.key in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                            .border(
                                1.4.dp,
                                if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                objectiveAnswers[q.id] = if (isMulti) {
                                    if (isSel) selected - opt.key else selected + opt.key
                                } else {
                                    setOf(opt.key)
                                }
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (q.type != QuestionType.TRUE_FALSE) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    opt.key,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        Text(
                            opt.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (q.id == 13) FontFamily.Monospace else FontFamily.Default
                            )
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Text(
                        "简答题请在心里或纸上作答，交卷后将在成绩单中展示原版参考答案供核对自评。",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { shortSelfPass[q.id] = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (shortSelfPass[q.id] == false) "已标：不确定" else "标为不确定",
                            color = if (shortSelfPass[q.id] == false) DangerRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedButton(
                        onClick = { shortSelfPass[q.id] = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (shortSelfPass[q.id] == true) "已标：会答" else "标为会答",
                            color = if (shortSelfPass[q.id] == true) SuccessGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("上一题")
                }
                if (currentIndex + 1 < examQuestions.size) {
                    Button(
                        onClick = { currentIndex++ },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("下一题")
                    }
                }
                Button(
                    onClick = { submitted = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("交卷")
                }
            }
        }
    }
}

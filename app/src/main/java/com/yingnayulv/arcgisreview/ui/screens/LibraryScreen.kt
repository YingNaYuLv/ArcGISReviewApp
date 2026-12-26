package com.yingnayulv.arcgisreview.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yingnayulv.arcgisreview.domain.srs.SprintSrsEngine
import com.yingnayulv.arcgisreview.model.MasteryStatus
import com.yingnayulv.arcgisreview.model.Question
import com.yingnayulv.arcgisreview.model.QuestionType
import com.yingnayulv.arcgisreview.ui.components.EmptyStateView
import com.yingnayulv.arcgisreview.ui.components.TagChip
import com.yingnayulv.arcgisreview.ui.theme.AmberAccent
import com.yingnayulv.arcgisreview.ui.theme.AmberContainer
import com.yingnayulv.arcgisreview.ui.theme.InfoBlue
import com.yingnayulv.arcgisreview.ui.theme.InfoContainer
import com.yingnayulv.arcgisreview.ui.theme.SuccessContainer
import com.yingnayulv.arcgisreview.ui.theme.SuccessGreen
import com.yingnayulv.arcgisreview.ui.viewmodel.DashboardUiState

@Composable
fun LibraryScreen(
    state: DashboardUiState,
    onStartStudy: (title: String, subtitle: String, questionIds: List<Int>) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 章节, 1 = 题型
    var searchQuery by remember { mutableStateOf("") }
    var expandedChapterId by remember { mutableStateOf<Int?>(null) }

    val filteredSearch = remember(searchQuery, state.allQuestions) {
        val kw = searchQuery.trim()
        if (kw.isEmpty()) emptyList()
        else state.allQuestions.filter { q ->
            q.id.toString() == kw ||
                q.stem.contains(kw, ignoreCase = true) ||
                q.chapterTitle.contains(kw, ignoreCase = true) ||
                q.codeSnippet.orEmpty().contains(kw, ignoreCase = true) ||
                q.options.any { it.text.contains(kw, ignoreCase = true) } ||
                q.explanation.orEmpty().contains(kw, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "题库浏览器",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索题号、关键词、接口名或 C# 代码…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "清除")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            if (searchQuery.isBlank()) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("按章节 (1~8)")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("按题型突击")
                    }
                }
            }
        }

        if (searchQuery.isNotBlank()) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredSearch.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.Search,
                            title = "没有找到匹配题目",
                            subtitle = "试试搜索 “OMD”、“IMapControl2”、“Visibility” 或题号 “54”"
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "找到 ${filteredSearch.size} 道题目",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredSearch, key = { it.id }) { q ->
                        QuestionListRow(
                            question = q,
                            status = SprintSrsEngine.masteryStatus(state.progressMap[q.id]),
                            onClick = {
                                onStartStudy("第 ${q.id} 题", q.chapterTitle, listOf(q.id))
                            }
                        )
                    }
                }
            }
        } else if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.chapterSummaries, key = { it.chapterId }) { ch ->
                    val chQuestions = state.allQuestions.filter { it.chapterId == ch.chapterId }
                    val isExpanded = expandedChapterId == ch.chapterId
                    val pct = if (ch.totalCount == 0) 0 else (ch.masteredCount * 100 / ch.totalCount)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable {
                                    expandedChapterId = if (isExpanded) null else ch.chapterId
                                }
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ch.chapterTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "共 ${ch.totalCount} 题 · 已掌握 ${ch.masteredCount} · 错题 ${ch.wrongCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { ch.masteredRatio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onStartStudy(
                                                "第${ch.chapterId}章练习",
                                                ch.chapterTitle,
                                                chQuestions.map { it.id }
                                            )
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Outlined.PlayArrow,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "刷全章 (${ch.totalCount})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                val pendingIds = chQuestions
                                    .filter { SprintSrsEngine.masteryStatus(state.progressMap[it.id]) != MasteryStatus.MASTERED }
                                    .map { it.id }
                                if (pendingIds.isNotEmpty() && pendingIds.size < ch.totalCount) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onStartStudy(
                                                    "第${ch.chapterId}章未掌握",
                                                    ch.chapterTitle,
                                                    pendingIds
                                                )
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "仅刷未掌握 (${pendingIds.size})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            if (isExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    chQuestions.forEach { q ->
                                        QuestionListRow(
                                            question = q,
                                            status = SprintSrsEngine.masteryStatus(state.progressMap[q.id]),
                                            onClick = {
                                                onStartStudy("第 ${q.id} 题", q.chapterTitle, listOf(q.id))
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val typeEntries = listOf(
                Triple("单选题", "基础概念与 OMD / 控件识别", state.allQuestions.filter { it.type == QuestionType.SINGLE_CHOICE }),
                Triple("多选题", "严格判分 · 全选对才算通过", state.allQuestions.filter { it.type == QuestionType.MULTI_CHOICE }),
                Triple("判断题", "高频易混知识点快速辨析", state.allQuestions.filter { it.type == QuestionType.TRUE_FALSE }),
                Triple("简答题", "主动回忆 · 第 50~59 题", state.allQuestions.filter { it.type == QuestionType.SHORT_ANSWER }),
                Triple("代码题专项", "含 C# 语法与代码阅读分析题", state.allQuestions.filter { it.isCodeQuestion }),
                Triple("配图题专项", "第 5/6/8/9/14 题原图识别", state.allQuestions.filter { it.imageAsset != null })
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(typeEntries) { (title, desc, list) ->
                    val mastered = list.count {
                        SprintSrsEngine.masteryStatus(state.progressMap[it.id]) == MasteryStatus.MASTERED
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onStartStudy(title, desc, list.map { it.id })
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val ic = when (title) {
                                        "代码题专项" -> Icons.Outlined.Code
                                        "配图题专项" -> Icons.Outlined.Image
                                        else -> Icons.Outlined.FormatListBulleted
                                    }
                                    Icon(ic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Column {
                                    Text(
                                        text = "$title · ${list.size} 题",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$desc（已掌握 $mastered）",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionListRow(
    question: Question,
    status: MasteryStatus,
    onClick: () -> Unit
) {
    val (statusBg, statusFg) = when (status) {
        MasteryStatus.MASTERED -> SuccessContainer to SuccessGreen
        MasteryStatus.LEARNING -> AmberContainer to AmberAccent
        MasteryStatus.UNSEEN -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${question.id}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(24.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = question.stem,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TagChip(text = question.shortTypeLabel)
                if (question.imageAsset != null) {
                    TagChip("配图", InfoContainer, InfoBlue)
                }
                if (question.isCodeQuestion && question.type != QuestionType.SHORT_ANSWER) {
                    TagChip("代码", InfoContainer, InfoBlue)
                }
                TagChip(status.label, statusBg, statusFg)
            }
        }
    }
}

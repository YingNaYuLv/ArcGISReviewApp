package com.yingnayulv.arcgisreview.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.yingnayulv.arcgisreview.model.QuestionType
import com.yingnayulv.arcgisreview.ui.components.EmptyStateView
import com.yingnayulv.arcgisreview.ui.components.TagChip
import com.yingnayulv.arcgisreview.ui.theme.AmberAccent
import com.yingnayulv.arcgisreview.ui.theme.AmberContainer
import com.yingnayulv.arcgisreview.ui.theme.DangerContainer
import com.yingnayulv.arcgisreview.ui.theme.DangerRed
import com.yingnayulv.arcgisreview.ui.viewmodel.DashboardUiState

@Composable
fun WrongBookScreen(
    state: DashboardUiState,
    onStartWrongStudy: (questionIds: List<Int>, label: String) -> Unit,
    onRemoveFromWrongBook: (questionId: Int) -> Unit
) {
    var selectedChapter by remember { mutableStateOf<Int?>(null) }
    var selectedType by remember { mutableStateOf<QuestionType?>(null) }

    val wrongList = remember(state.progressMap, state.allQuestions, selectedChapter, selectedType) {
        state.allQuestions
            .filter { q ->
                state.progressMap[q.id]?.inWrongBook == true &&
                    (selectedChapter == null || q.chapterId == selectedChapter) &&
                    (selectedType == null || q.type == selectedType)
            }
            .sortedByDescending { state.progressMap[it.id]?.lastWrongAt ?: 0L }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "错题本",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "连续答对/记住 ${state.settings.autoRemoveWrongThreshold} 次自动移出",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.wrongCount > 0) {
                    TagChip(
                        text = "共 ${state.wrongCount} 题",
                        containerColor = DangerContainer,
                        contentColor = DangerRed
                    )
                }
            }

            if (wrongList.isNotEmpty()) {
                Button(
                    onClick = {
                        onStartWrongStudy(wrongList.map { it.id }, "错题专项重刷 (${wrongList.size})")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("一键开启错题重刷（${wrongList.size} 题）")
                }
            }

            // Type filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("全部题型") }
                )
                QuestionType.entries.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = if (selectedType == t) null else t },
                        label = { Text(t.label) }
                    )
                }
            }

            // Chapter filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedChapter == null,
                    onClick = { selectedChapter = null },
                    label = { Text("全章节") }
                )
                (1..8).forEach { ch ->
                    FilterChip(
                        selected = selectedChapter == ch,
                        onClick = { selectedChapter = if (selectedChapter == ch) null else ch },
                        label = { Text("第${ch}章") }
                    )
                }
            }
        }

        if (wrongList.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.CheckCircle,
                title = if (state.wrongCount == 0) "错题本干干净净！" else "当前筛选下无错题",
                subtitle = if (state.wrongCount == 0) {
                    "做错的客观题或标记「没记住 / 模糊」的简答题会自动收录到这里"
                } else {
                    "切换上方筛选条件查看其他错题"
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(wrongList, key = { it.id }) { q ->
                    val p = state.progressMap[q.id]
                    val wrongTimes = p?.wrongCount ?: 1
                    val streak = p?.consecutiveCorrect ?: 0
                    val lastWrong = SprintSrsEngine.formatRelativeTime(p?.lastWrongAt ?: 0L, state.nowMillis)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onStartWrongStudy(listOf(q.id), "错题 · 第 ${q.id} 题")
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TagChip(
                                        text = "Q${q.id}",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    TagChip(text = q.shortTypeLabel)
                                    TagChip(
                                        text = "错 $wrongTimes 次",
                                        containerColor = DangerContainer,
                                        contentColor = DangerRed
                                    )
                                    TagChip(
                                        text = "连对 $streak/${state.settings.autoRemoveWrongThreshold}",
                                        containerColor = AmberContainer,
                                        contentColor = AmberAccent
                                    )
                                }
                                Text(
                                    text = q.stem,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${q.chapterShortLabel} · 最近出错 $lastWrong",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRemoveFromWrongBook(q.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "移出错题本",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

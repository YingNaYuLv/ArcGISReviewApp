package com.yingnayulv.arcgisreview.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yingnayulv.arcgisreview.model.ThemeMode
import com.yingnayulv.arcgisreview.ui.theme.DangerRed
import com.yingnayulv.arcgisreview.ui.viewmodel.DashboardUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: DashboardUiState,
    onQuotaChange: (Int) -> Unit,
    onWrongThresholdChange: (Int) -> Unit,
    onInstantJudgeChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onResetAll: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("冲刺设置", style = MaterialTheme.typography.headlineMedium)
        }

        // Quota card
        item {
            SettingsCard(title = "每日新学配额") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.settings.dailyNewQuota} 题 / 天",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onQuotaChange(state.recommendedQuota) }) {
                        Text("应用智能建议 (${state.recommendedQuota} 题)")
                    }
                }
                Slider(
                    value = state.settings.dailyNewQuota.toFloat(),
                    onValueChange = { onQuotaChange(it.roundToInt()) },
                    valueRange = 5f..59f,
                    steps = 53
                )
                Text(
                    text = "考前默认按 4 天完成 59 题首轮覆盖，预留充足天数做多轮压缩记忆曲线复习（最晚不超过 2027-01-03 20:00）。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Wrong book threshold
        item {
            SettingsCard(title = "错题自动移出阈值") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(1, 2, 3).forEachIndexed { idx, value ->
                        SegmentedButton(
                            selected = state.settings.autoRemoveWrongThreshold == value,
                            onClick = { onWrongThresholdChange(value) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                        ) {
                            Text("连对 $value 次")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "在错题本中连续答对或简答自评「记住了」达到该次数后自动移出。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Judge preference
        item {
            SettingsCard(title = "刷题交互") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("单选/判断题点击即判定", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "关闭后需额外点击「确认提交」按钮判分（多选题始终手动提交）。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.instantJudgeSingle,
                        onCheckedChange = onInstantJudgeChange
                    )
                }
            }
        }

        // Theme selector
        item {
            SettingsCard(title = "外观主题") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = state.settings.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                        ) {
                            Text(mode.label)
                        }
                    }
                }
            }
        }

        // SRS explanation card
        item {
            SettingsCard(title = "考前压缩记忆曲线说明") {
                Text(
                    text = "• 答错 / 没记住：强制加入本轮末尾回炉重刷，通过后 2 小时再次巩固\n" +
                        "• 首次答对 / 标记模糊：6 小时后复习\n" +
                        "• 进阶阶梯：6 小时 → 1 天 → 2 天 → 4 天 → 考前终极复盘\n" +
                        "• 动态时间墙：所有复习时间自动压缩至 2027-01-03 20:00 之前",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // About & reset
        item {
            SettingsCard(title = "数据与离线说明") {
                Text(
                    text = "本应用无联网权限（未申请 INTERNET），全部 59 道题、5 张高清原图、学习记录、错题本与草稿均仅存储在手机本地数据库中。\n目标考试日期：2027-01-04 · 版本 v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                ) {
                    Text("重置全部学习记录与错题本")
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("确认重置全部记录？") },
            text = { Text("这将清空所有学习进度、记忆曲线排期、错题本、每日打卡和简答题思考草稿，且无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAll()
                    }
                ) {
                    Text("确认重置", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

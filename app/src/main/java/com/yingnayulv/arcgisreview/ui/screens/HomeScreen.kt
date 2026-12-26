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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yingnayulv.arcgisreview.model.ThemeMode
import com.yingnayulv.arcgisreview.ui.components.MasteryDistributionBar
import com.yingnayulv.arcgisreview.ui.theme.AmberAccent
import com.yingnayulv.arcgisreview.ui.theme.DangerRed
import com.yingnayulv.arcgisreview.ui.theme.InfoBlue
import com.yingnayulv.arcgisreview.ui.viewmodel.DashboardUiState

@Composable
fun HomeScreen(
    state: DashboardUiState,
    onCycleTheme: () -> Unit,
    onStartTodayNew: () -> Unit,
    onStartTodayReview: () -> Unit,
    onStartWrongSprint: () -> Unit,
    onStartCodeSprint: () -> Unit,
    onOpenMockExam: () -> Unit,
    onStartFinalReview: () -> Unit
) {
    val themeIcon = when (state.settings.themeMode) {
        ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
        ThemeMode.LIGHT -> Icons.Outlined.LightMode
        ThemeMode.DARK -> Icons.Outlined.DarkMode
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "GIS 二次开发冲刺",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "ArcGIS Engine · 纯离线 59 题精编版",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 1.dp
                ) {
                    IconButton(onClick = onCycleTheme) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "切换主题",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Countdown banner
        item {
            CountdownBannerCard(
                daysLeft = state.daysLeft,
                masteredCount = state.masteredCount,
                totalCount = state.totalCount,
                todayDone = state.todayNewCount + state.todayReviewCount
            )
        }

        // Dual task hero cards (BuBeiDanCi style)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val newProgress = (state.todayNewCount.toFloat() / state.settings.dailyNewQuota.coerceAtLeast(1))
                    .coerceIn(0f, 1f)
                val newSubtitle = when {
                    state.unseenCount == 0 -> "首轮已全部学完"
                    state.remainingNewQuota == 0 -> "今日配额已完成"
                    else -> "待新学 ${state.remainingNewQuota} 题"
                }

                HeroTaskCard(
                    modifier = Modifier.weight(1f),
                    title = "今日新学",
                    value = "${state.todayNewCount}",
                    unit = "/ ${state.settings.dailyNewQuota}",
                    subtitle = newSubtitle,
                    progress = newProgress,
                    accentColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.Outlined.AutoAwesome,
                    enabled = state.unseenCount > 0,
                    actionLabel = if (state.unseenCount == 0) "已通关" else "开始新学",
                    onClick = onStartTodayNew
                )

                val reviewTotal = (state.todayReviewCount + state.dueReviewCount).coerceAtLeast(1)
                val reviewProgress = if (state.dueReviewCount == 0 && state.todayReviewCount == 0) {
                    0f
                } else {
                    (state.todayReviewCount.toFloat() / reviewTotal).coerceIn(0f, 1f)
                }
                val reviewSubtitle = when {
                    state.dueReviewCount > 0 -> "到期 ${state.dueReviewCount} 题待巩固"
                    state.learningCount > 0 -> "暂无到期，稍后再来"
                    else -> "完成新学后开启"
                }

                HeroTaskCard(
                    modifier = Modifier.weight(1f),
                    title = "今日复习",
                    value = "${state.dueReviewCount}",
                    unit = "到期",
                    subtitle = reviewSubtitle,
                    progress = reviewProgress,
                    accentColor = AmberAccent,
                    icon = Icons.Outlined.Refresh,
                    enabled = state.dueReviewCount > 0,
                    actionLabel = if (state.dueReviewCount > 0) "立即复习" else "已清空",
                    onClick = onStartTodayReview
                )
            }
        }

        // Mastery distribution card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "全题库掌握分布",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val pct = if (state.totalCount == 0) 0 else (state.masteredCount * 100 / state.totalCount)
                        Text(
                            text = "已掌握 $pct%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    MasteryDistributionBar(
                        mastered = state.masteredCount,
                        learning = state.learningCount,
                        unseen = state.unseenCount
                    )
                }
            }
        }

        // Quick sprint section title
        item {
            Text(
                text = "专项冲刺",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Quick sprint grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.ErrorOutline,
                        tint = DangerRed,
                        title = "错题重刷",
                        subtitle = if (state.wrongCount > 0) "待消灭 ${state.wrongCount} 题" else "目前 0 错题",
                        onClick = onStartWrongSprint
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Code,
                        tint = InfoBlue,
                        title = "代码题突击",
                        subtitle = "精选 ${state.codeQuestionCount} 道 C# 题",
                        onClick = onStartCodeSprint
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Quiz,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "随机模考",
                        subtitle = "20 / 49 / 59 题自测",
                        onClick = onOpenMockExam
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Verified,
                        tint = AmberAccent,
                        title = "终极复盘",
                        subtitle = "按薄弱度排全题库",
                        onClick = onStartFinalReview
                    )
                }
            }
        }

        // Sprint rhythm tip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    val tip = if (state.unseenCount > 0) {
                        "智能配额建议：每日新学 ${state.recommendedQuota} 题，确保考前留出充足时间进行多轮记忆曲线复习。"
                    } else {
                        "首轮 59 题已全部覆盖！接下来紧盯到期复习与错题本，重点攻克代码阅读题与 OMD 图。"
                    }
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownBannerCard(
    daysLeft: Long,
    masteredCount: Int,
    totalCount: Int,
    todayDone: Int
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0F6B5B), Color(0xFF148A76))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "距 2027-01-04 期末考试",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xCCFFFFFF)
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$daysLeft",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 46.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "天",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xE6FFFFFF),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = "今日已完成 $todayDone 题次 · 已掌握 $masteredCount / $totalCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xD9FFFFFF)
                )
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x28FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "01",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "月04日",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xE6FFFFFF)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTaskCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    progress: Float,
    accentColor: Color,
    icon: ImageVector,
    enabled: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 34.sp
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.16f)
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (enabled) accentColor else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (enabled) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

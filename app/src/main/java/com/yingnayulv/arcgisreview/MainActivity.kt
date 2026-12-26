package com.yingnayulv.arcgisreview

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yingnayulv.arcgisreview.ui.screens.HomeScreen
import com.yingnayulv.arcgisreview.ui.screens.LibraryScreen
import com.yingnayulv.arcgisreview.ui.screens.MockExamScreen
import com.yingnayulv.arcgisreview.ui.screens.SettingsScreen
import com.yingnayulv.arcgisreview.ui.screens.StudySessionScreen
import com.yingnayulv.arcgisreview.ui.screens.WrongBookScreen
import com.yingnayulv.arcgisreview.ui.theme.ArcGISReviewTheme
import com.yingnayulv.arcgisreview.ui.viewmodel.MainViewModel

private sealed class BottomDest(val route: String, val label: String, val icon: ImageVector) {
    data object Home : BottomDest("home", "冲刺", Icons.Outlined.Bolt)
    data object Library : BottomDest("library", "题库", Icons.Outlined.MenuBook)
    data object Wrong : BottomDest("wrong", "错题", Icons.Outlined.ErrorOutline)
    data object Settings : BottomDest("settings", "设置", Icons.Outlined.Settings)
}

private const val ROUTE_STUDY = "study"
private const val ROUTE_MOCK = "mock"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                vm.refreshTime()
            }

            ArcGISReviewTheme(themeMode = state.settings.themeMode) {
                AppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun AppRoot(vm: MainViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val sessionRequest by vm.activeSessionRequest.collectAsStateWithLifecycle()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val bottomItems = listOf(BottomDest.Home, BottomDest.Library, BottomDest.Wrong, BottomDest.Settings)
    val showBottomBar = currentRoute in bottomItems.map { it.route }

    fun launchStudy(title: String, subtitle: String, ids: List<Int>) {
        if (ids.isEmpty()) {
            Toast.makeText(context, "当前没有可刷的题目", Toast.LENGTH_SHORT).show()
            return
        }
        vm.prepareSession(title, subtitle, ids)
        navController.navigate(ROUTE_STUDY)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    bottomItems.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(dest.route) {
                                        popUpTo(BottomDest.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (dest == BottomDest.Wrong && state.wrongCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(state.wrongCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(dest.icon, contentDescription = dest.label)
                                    }
                                } else {
                                    Icon(dest.icon, contentDescription = dest.label)
                                }
                            },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (showBottomBar) innerPadding else androidx.compose.foundation.layout.PaddingValues())
        ) {
            NavHost(
                navController = navController,
                startDestination = BottomDest.Home.route
            ) {
                composable(BottomDest.Home.route) {
                    HomeScreen(
                        state = state,
                        onCycleTheme = vm::cycleThemeMode,
                        onStartTodayNew = {
                            val ids = vm.getTodayNewIds()
                            if (ids.isEmpty()) {
                                Toast.makeText(context, "59 题已全部首轮学完！", Toast.LENGTH_SHORT).show()
                            } else {
                                launchStudy("今日新学 (${ids.size} 题)", "按记忆曲线推进", ids)
                            }
                        },
                        onStartTodayReview = {
                            val ids = vm.getDueReviewIds()
                            if (ids.isEmpty()) {
                                Toast.makeText(context, "当前没有到期复习题", Toast.LENGTH_SHORT).show()
                            } else {
                                launchStudy("今日复习 (${ids.size} 题)", "考前压缩曲线巩固", ids)
                            }
                        },
                        onStartWrongSprint = {
                            val ids = vm.getWrongBookIds()
                            if (ids.isEmpty()) {
                                Toast.makeText(context, "错题本为空，太棒了！", Toast.LENGTH_SHORT).show()
                            } else {
                                launchStudy("错题专项重刷 (${ids.size} 题)", "消灭薄弱题", ids)
                            }
                        },
                        onStartCodeSprint = {
                            val ids = state.allQuestions.filter { it.isCodeQuestion }.map { it.id }
                            launchStudy("C# 代码题突击", "共 ${ids.size} 道代码题", ids)
                        },
                        onOpenMockExam = {
                            navController.navigate(ROUTE_MOCK)
                        },
                        onStartFinalReview = {
                            launchStudy("考前终极复盘", "按薄弱程度排序全部 59 题", vm.getFinalReviewIds())
                        }
                    )
                }

                composable(BottomDest.Library.route) {
                    LibraryScreen(
                        state = state,
                        onStartStudy = { title, subtitle, ids -> launchStudy(title, subtitle, ids) }
                    )
                }

                composable(BottomDest.Wrong.route) {
                    WrongBookScreen(
                        state = state,
                        onStartWrongStudy = { ids, label -> launchStudy(label, "错题本", ids) },
                        onRemoveFromWrongBook = { qid -> vm.setInWrongBook(qid, false) }
                    )
                }

                composable(BottomDest.Settings.route) {
                    SettingsScreen(
                        state = state,
                        onQuotaChange = vm::setDailyNewQuota,
                        onWrongThresholdChange = vm::setAutoRemoveWrongThreshold,
                        onInstantJudgeChange = vm::setInstantJudgeSingle,
                        onThemeModeChange = vm::setThemeMode,
                        onResetAll = {
                            vm.resetAllProgress()
                            Toast.makeText(context, "已清空全部学习记录", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                composable(ROUTE_STUDY) {
                    val req = sessionRequest
                    if (req == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val qs = req.questionIds.mapNotNull { id ->
                            state.allQuestions.firstOrNull { it.id == id }
                        }
                        StudySessionScreen(
                            title = req.title,
                            initialQuestions = qs,
                            progressMap = state.progressMap,
                            instantJudgeSingle = state.settings.instantJudgeSingle,
                            onRecordReview = vm::recordReview,
                            onMarkFuzzy = vm::markQuestionAsFuzzy,
                            onSaveDraftNote = vm::saveDraftNote,
                            onClose = {
                                vm.clearSessionRequest()
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable(ROUTE_MOCK) {
                    MockExamScreen(
                        allQuestions = state.allQuestions,
                        onBatchAddWrong = { ids ->
                            vm.batchAddWrongQuestions(ids)
                            Toast.makeText(context, "已将 ${ids.size} 道错题加入错题本", Toast.LENGTH_SHORT).show()
                        },
                        onClose = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

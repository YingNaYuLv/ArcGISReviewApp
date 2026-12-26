package com.yingnayulv.arcgisreview

import android.app.Application
import com.yingnayulv.arcgisreview.data.assets.QuestionRepository
import com.yingnayulv.arcgisreview.data.local.AppDatabase
import com.yingnayulv.arcgisreview.data.local.SettingsStore

class ArcGISReviewApplication : Application() {
    val questionRepository: QuestionRepository by lazy { QuestionRepository(this) }
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val settingsStore: SettingsStore by lazy { SettingsStore(this) }
}

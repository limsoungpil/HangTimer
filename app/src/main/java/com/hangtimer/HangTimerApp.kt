package com.hangtimer

import android.app.Application
import com.hangtimer.data.db.AppDatabase
import com.hangtimer.data.repository.WorkoutRepository

class HangTimerApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { WorkoutRepository(database.presetDao(), database.historyDao()) }
}

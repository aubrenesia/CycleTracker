package com.codepath.cycletracker

import android.app.Application

class CycleApplication : Application() {
    val db: AppDatabase by lazy { AppDatabase.getInstance(this) }
}

package com.financecompanion

import android.app.Application
import com.financecompanion.utils.ThemePreferenceManager

class FinanceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePreferenceManager.applyStoredTheme(this)
    }
}
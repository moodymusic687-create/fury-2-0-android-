package com.fury.assistant

import android.app.Application
import com.fury.assistant.data.local.FuryDatabase
import com.fury.assistant.data.local.PreferencesManager

class FuryApplication : Application() {
    val database by lazy { FuryDatabase.getInstance(this) }
    val preferences by lazy { PreferencesManager(this) }
}

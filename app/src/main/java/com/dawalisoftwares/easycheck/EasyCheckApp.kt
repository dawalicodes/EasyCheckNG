package com.dawalisoftwares.easycheck

import android.app.Application

class EasyCheckApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeManager.initTheme(this)
    }
}

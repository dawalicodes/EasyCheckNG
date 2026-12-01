package com.dawalisoftwares.easycheck

import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.dawalisoftwares.easycheck.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var isInitialSetup = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        setupThemeOptions()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        delegate.applyDayNight()
    }

    private fun setupThemeOptions() {
        isInitialSetup = true
        when (ThemeManager.getSavedThemeMode(this)) {
            ThemeManager.MODE_LIGHT -> binding.radioLight.isChecked = true
            ThemeManager.MODE_DARK -> binding.radioDark.isChecked = true
            else -> binding.radioSystem.isChecked = true
        }
        isInitialSetup = false

        binding.themeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (isInitialSetup) return@setOnCheckedChangeListener

            val mode = when (checkedId) {
                R.id.radio_light -> ThemeManager.MODE_LIGHT
                R.id.radio_dark -> ThemeManager.MODE_DARK
                else -> ThemeManager.MODE_SYSTEM
            }

            ThemeManager.applyTheme(this, mode)
        }
    }
}

package com.example.calendar
// Этап 6. Разработан экран настроек приложения.

import android.os.Bundle
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        SystemBarsHelper.apply(this, findViewById(R.id.rootSettings))

        val radioGroup = findViewById<RadioGroup>(R.id.radioTheme)
        when (ThemePreferences.getTheme(this)) {
            ThemePreferences.LIGHT -> radioGroup.check(R.id.radioLight)
            ThemePreferences.DARK -> radioGroup.check(R.id.radioDark)
            else -> radioGroup.check(R.id.radioSystem)
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val selected = when (checkedId) {
                R.id.radioLight -> ThemePreferences.LIGHT
                R.id.radioDark -> ThemePreferences.DARK
                else -> ThemePreferences.SYSTEM
            }
            ThemePreferences.setTheme(this, selected)
        }
    }
}

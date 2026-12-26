package com.rsps1008.wirelessdebugging

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.settings_page)) { view, insets ->
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safeInsets.left, safeInsets.top, safeInsets.right, safeInsets.bottom)
            insets
        }

        val preferences = getSharedPreferences(WirelessDebuggingPreferences.NAME, MODE_PRIVATE)
        findViewById<SwitchMaterial>(R.id.return_to_developer_options).apply {
            isEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN
            isChecked = preferences.getBoolean(WirelessDebuggingPreferences.RETURN_TO_DEVELOPER_OPTIONS, false)
            setOnCheckedChangeListener { _, checked ->
                preferences.edit()
                    .putBoolean(WirelessDebuggingPreferences.RETURN_TO_DEVELOPER_OPTIONS, checked)
                    .apply()
            }
        }
    }
}

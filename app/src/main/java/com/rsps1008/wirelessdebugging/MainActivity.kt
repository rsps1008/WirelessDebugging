package com.rsps1008.wirelessdebugging

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.service.quicksettings.TileService
import android.widget.Toast
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var openWirelessDebuggingAfterNoticeDismiss = false

    private companion object {
        const val PREFERENCES_NAME = "wireless_debugging_preferences"
        const val FIRST_LAUNCH_NOTICE_SHOWN = "first_launch_notice_shown"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                .getBoolean(FIRST_LAUNCH_NOTICE_SHOWN, false)) {
            showFirstLaunchNotice()
        } else if (savedInstanceState == null) {
            openWirelessDebuggingPage()
        }
    }

    private fun showFirstLaunchNotice() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.first_launch_notice_title)
            .setMessage(R.string.first_launch_notice_message)
            .setPositiveButton(R.string.first_launch_notice_acknowledge) { _, _ ->
                getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                    .edit()
                    .putBoolean(FIRST_LAUNCH_NOTICE_SHOWN, true)
                    .apply()
                openWirelessDebuggingAfterNoticeDismiss = true
            }
            .setOnCancelListener { finish() }
            .create()

        dialog.setOnDismissListener {
            if (openWirelessDebuggingAfterNoticeDismiss && !isFinishing) {
                openWirelessDebuggingAfterNoticeDismiss = false
                window.decorView.post { openWirelessDebuggingPage() }
            }
        }

        dialog.show()
        dialog.window?.apply {
            setLayout(
                (resources.displayMetrics.widthPixels * 0.85f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    private fun openWirelessDebuggingPage() {
        val wirelessDebuggingComponent = ComponentName(
            "com.android.settings",
            "com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging"
        )

        val directIntent = Intent(TileService.ACTION_QS_TILE_PREFERENCES).apply {
            putExtra(Intent.EXTRA_COMPONENT_NAME, wirelessDebuggingComponent)
        }

        val developerOptionsIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)

        try {
            when {
                directIntent.resolveActivity(packageManager) != null -> {
                    startActivity(directIntent)
                }
                developerOptionsIntent.resolveActivity(packageManager) != null -> {
                    startActivity(developerOptionsIntent)
                }
                else -> {
                    Toast.makeText(
                        this,
                        "找不到可開啟的開發者選項頁面",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "找不到可開啟的開發者選項頁面",
                Toast.LENGTH_LONG
            ).show()
        } finally {
            finish()
        }
    }
}

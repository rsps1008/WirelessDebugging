package com.rsps1008.wirelessdebugging

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Build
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
        const val FIRST_LAUNCH_NOTICE_SHOWN = "first_launch_notice_shown"
        const val NEW_WIRELESS_DEBUGGING_TILE =
            "com.android.settings.development.qstile.AdbWirelessDebuggingDevelopmentTile"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!getSharedPreferences(WirelessDebuggingPreferences.NAME, MODE_PRIVATE)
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
                getSharedPreferences(WirelessDebuggingPreferences.NAME, MODE_PRIVATE)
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
        val developerOptionsIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        val returnToDeveloperOptions = Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            getSharedPreferences(WirelessDebuggingPreferences.NAME, MODE_PRIVATE)
                .getBoolean(WirelessDebuggingPreferences.RETURN_TO_DEVELOPER_OPTIONS, false)
        val wirelessDebuggingComponentNames = listOf(
            // HyperOS 3 / Android 17 renamed the tile service.
            NEW_WIRELESS_DEBUGGING_TILE,
            // Earlier Android and Settings versions use this service name.
            "com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging"
        )
        val openedWirelessDebuggingPage = wirelessDebuggingComponentNames.any { className ->
            val intent = Intent(TileService.ACTION_QS_TILE_PREFERENCES).apply {
                // Do not resolve this intent in the caller: Settings owns this
                // private, non-exported tile service and resolves the extra.
                putExtra(
                    Intent.EXTRA_COMPONENT_NAME,
                    ComponentName("com.android.settings", className)
                )
            }
            try {
                if (returnToDeveloperOptions && className == NEW_WIRELESS_DEBUGGING_TILE &&
                    developerOptionsIntent.resolveActivity(packageManager) != null
                ) {
                    // Keep Developer options under the shortcut page so Back can return to it.
                    startActivities(arrayOf(developerOptionsIntent, intent))
                } else {
                    startActivity(intent)
                }
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }

        if (openedWirelessDebuggingPage) {
            finish()
            return
        }

        try {
            if (developerOptionsIntent.resolveActivity(packageManager) != null) {
                startActivity(developerOptionsIntent)
            } else {
                showSettingsUnavailableMessage()
            }
        } catch (_: ActivityNotFoundException) {
            showSettingsUnavailableMessage()
        }
        finish()
    }

    private fun showSettingsUnavailableMessage() {
            Toast.makeText(
                this,
                "找不到可開啟的開發者選項頁面",
                Toast.LENGTH_LONG
            ).show()
    }
}

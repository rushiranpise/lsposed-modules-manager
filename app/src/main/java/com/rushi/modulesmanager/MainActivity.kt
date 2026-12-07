package com.rushi.modulesmanager

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rushi.modulesmanager.data.AppTheme
import com.rushi.modulesmanager.data.Settings
import com.rushi.modulesmanager.ui.AppRoot
import com.rushi.modulesmanager.ui.theme.ModulesManagerTheme

class MainActivity : ComponentActivity() {

    private val installedAppsPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    /** Link shared into the app, handed to the view model and then cleared. */
    private var sharedLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        sharedLink = takeSharedLink(intent)
        val container = (application as ModulesManagerApplication).container
        requestInstalledAppsPermission(container.settings)
        setContent {
            val systemDark = isSystemInDarkTheme()
            val theme by container.settings.theme.collectAsStateWithLifecycle()
            val amoled by container.settings.amoled.collectAsStateWithLifecycle()
            val systemColors by container.settings.systemColors.collectAsStateWithLifecycle()
            val darkTheme = when (theme) {
                AppTheme.SYSTEM -> systemDark
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }
            ModulesManagerTheme(
                darkTheme = darkTheme,
                dynamicColor = systemColors,
                amoled = amoled,
            ) {
                val viewModel: AppViewModel = viewModel(factory = AppViewModel.factory(container))
                LaunchedEffect(sharedLink) {
                    sharedLink?.let { link ->
                        viewModel.openSharedLink(link)
                        sharedLink = null
                    }
                }
                AppRoot(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedLink = takeSharedLink(intent)
    }

    /**
     * Reads a shared link once and removes it, so a configuration change does not reopen the
     * module the user already landed on.
     */
    private fun takeSharedLink(intent: Intent?): String? {
        val link = when (intent?.action) {
            Intent.ACTION_SEND -> {
                val value = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
                intent.removeExtra(Intent.EXTRA_TEXT)
                value
            }
            Intent.ACTION_VIEW -> intent.dataString.also { intent.data = null }
            else -> null
        }
        return link?.takeIf { it.isNotEmpty() }
    }

    /**
     * HyperOS, ColorOS and similar ROMs also gate the installed package list behind this
     * runtime permission. It does not exist on stock Android, where nothing is asked.
     */
    private fun requestInstalledAppsPermission(settings: Settings) {
        val supported = runCatching {
            packageManager.getPermissionInfo(GET_INSTALLED_APPS_PERMISSION, 0)
        }.isSuccess
        if (!supported) return
        if (checkSelfPermission(GET_INSTALLED_APPS_PERMISSION) == PackageManager.PERMISSION_GRANTED) {
            return
        }
        if (settings.installedAppsPermissionAsked()) return
        settings.markInstalledAppsPermissionAsked()
        installedAppsPermission.launch(GET_INSTALLED_APPS_PERMISSION)
    }

    private companion object {
        const val GET_INSTALLED_APPS_PERMISSION = "com.android.permission.GET_INSTALLED_APPS"
    }
}

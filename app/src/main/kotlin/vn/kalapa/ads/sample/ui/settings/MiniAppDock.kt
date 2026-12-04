package vn.kalapa.ads.sample.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import vn.kalapa.ads.sample.R
import vn.kalapa.ads.sample.notification.MiniAppNotifications
import vn.kalapa.ads.sample.ui.theme.SampleSizes
import vn.kalapa.ads.sample.ui.theme.SampleSpacing

/** Opens the UAT mini-app directly or schedules a notification that opens it. */
@Composable
internal fun MiniAppDock(enabled: Boolean, uatProvisioned: Boolean, uatSigningEnabled: Boolean, onOpen: () -> Unit) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scheduledMessage = stringResource(R.string.notification_scheduled)
    val deniedMessage = stringResource(R.string.notification_denied)
    val settingsLabel = stringResource(R.string.tab_settings)
    fun say(message: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                message = message,
                actionLabel = action,
                // Short unless there is an action to reach: it covers the form's last row while it shows.
                duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }
    fun notifyLater() {
        MiniAppNotifications.schedule(context)
        say(scheduledMessage)
    }
    fun notificationsOff() = say(deniedMessage, settingsLabel) {
        // The per-app notification screen (channels included) starts at Android 8; before that, the app's details.
        val settings = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        }
        context.startActivity(settings)
    }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && MiniAppNotifications.enabled(context)) notifyLater() else notificationsOff()
    }
    val openButton: @Composable (Modifier) -> Unit = { modifier ->
        Button(
            modifier = modifier.heightIn(min = SampleSizes.MinTouchTarget),
            enabled = enabled,
            onClick = onOpen,
        ) {
            Text(stringResource(R.string.mini_app_open))
        }
    }
    val notifyButton: @Composable (Modifier) -> Unit = { modifier ->
        OutlinedButton(
            modifier = modifier.heightIn(min = SampleSizes.MinTouchTarget),
            onClick = {
                when {
                    MiniAppNotifications.enabled(context) -> notifyLater()
                    // Android 13+ asks once while the permission is missing; a turned-off app or channel, or an
                    // older Android, can only be fixed in the system settings.
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !MiniAppNotifications.appEnabled(context) ->
                        requestPermission.launch(MiniAppNotifications.PERMISSION)
                    else -> notificationsOff()
                }
            },
        ) {
            Text(stringResource(R.string.mini_app_notify))
        }
    }
    Column {
        SnackbarHost(snackbar, Modifier.padding(horizontal = SampleSpacing.Two))
        Surface(tonalElevation = SampleSpacing.Half) {
            Column(Modifier.fillMaxWidth().padding(horizontal = SampleSpacing.Two, vertical = SampleSpacing.One)) {
                Text(
                    text = stringResource(
                        when {
                            uatSigningEnabled -> R.string.uat_signing_enabled
                            uatProvisioned -> R.string.uat_signing_invalid
                            else -> R.string.uat_signing_off
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SampleSpacing.One)) {
                    notifyButton(Modifier.weight(1f))
                    openButton(Modifier.weight(1f))
                }
            }
        }
    }
}

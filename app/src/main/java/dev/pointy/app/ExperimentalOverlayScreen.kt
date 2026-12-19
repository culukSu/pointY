package dev.pointy.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun ExperimentalOverlayScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(ExperimentalPointerSession.status) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var mouseEnabled by remember { mutableStateOf(false) }
    var stylusEnabled by remember { mutableStateOf(false) }
    var filterEnabled by remember { mutableStateOf(PointerSettingsStore.isAppFilterEnabled(context)) }
    var allowedPackages by remember { mutableStateOf(PointerSettingsStore.allowedPackages(context)) }
    var packageInput by remember { mutableStateOf("") }
    var showWarning by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    val apiSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    DisposableEffect(Unit) {
        val removeListener = ExperimentalPointerSession.listen { status = it }
        onDispose { removeListener() }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayGranted = Settings.canDrawOverlays(context)
                if (!overlayGranted && ExperimentalPointerSession.status.running) {
                    ExperimentalPointerSession.stop()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun addPackage(rawPackage: String) {
        val packageName = rawPackage.trim()
        if (packageName.isEmpty()) {
            return
        }
        val updated = allowedPackages + packageName
        allowedPackages = updated
        PointerSettingsStore.setAllowedPackages(context, updated)
        packageInput = ""
    }

    fun removePackage(packageName: String) {
        val updated = allowedPackages - packageName
        allowedPackages = updated
        PointerSettingsStore.setAllowedPackages(context, updated)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.experimental_back))
        }
        Text(
            text = stringResource(R.string.experimental_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Text(
            text = stringResource(R.string.experimental_warning),
            color = Color(0xFFFFB36B)
        )
        if (!apiSupported) {
            Text(
                text = stringResource(R.string.experimental_api_unsupported),
                color = Color(0xFFD7E3ED)
            )
        } else {
            if (!overlayGranted) {
                Text(
                    text = stringResource(R.string.experimental_overlay_permission_required),
                    color = Color(0xFFD7E3ED)
                )
                Button(
                    onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.experimental_overlay_permission_action))
                }
            }
            if (!status.serviceConnected) {
                Text(
                    text = stringResource(R.string.experimental_service_required),
                    color = Color(0xFFD7E3ED)
                )
                Button(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.experimental_service_action))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.experimental_mouse_source),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFD7E3ED)
                )
                Switch(
                    checked = mouseEnabled,
                    onCheckedChange = { mouseEnabled = it },
                    enabled = !status.floatingVisible
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.experimental_stylus_source),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFD7E3ED)
                )
                Switch(
                    checked = stylusEnabled,
                    onCheckedChange = { stylusEnabled = it },
                    enabled = !status.floatingVisible
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.experimental_filter_enabled),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFD7E3ED)
                )
                Switch(
                    checked = filterEnabled,
                    onCheckedChange = { enabled ->
                        filterEnabled = enabled
                        PointerSettingsStore.setAppFilterEnabled(context, enabled)
                    }
                )
            }
            if (filterEnabled) {
                Text(
                    text = stringResource(R.string.experimental_privacy_note),
                    color = Color(0xFFD7E3ED)
                )
                status.foregroundPackage?.let { packageName ->
                    Text(
                        text = stringResource(R.string.experimental_foreground_format, packageName),
                        color = Color(0xFFD7E3ED)
                    )
                }
                status.lastExternalPackage?.let { packageName ->
                    Text(
                        text = stringResource(R.string.experimental_last_package_format, packageName),
                        color = Color(0xFFD7E3ED)
                    )
                    TextButton(
                        onClick = { addPackage(packageName) },
                        enabled = !allowedPackages.contains(packageName),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.experimental_add_last_package))
                    }
                }
                OutlinedTextField(
                    value = packageInput,
                    onValueChange = { packageInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.experimental_package_hint)) }
                )
                TextButton(
                    onClick = { addPackage(packageInput) },
                    enabled = packageInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.experimental_add_package))
                }
                if (allowedPackages.isEmpty()) {
                    Text(
                        text = stringResource(R.string.experimental_filter_empty),
                        color = Color(0xFFFFB36B)
                    )
                }
                allowedPackages.sorted().forEach { packageName ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = packageName,
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFD7E3ED)
                        )
                        TextButton(onClick = { removePackage(packageName) }) {
                            Text(stringResource(R.string.experimental_remove_package))
                        }
                    }
                }
            }
            Button(
                onClick = { showWarning = true },
                enabled = overlayGranted && status.serviceConnected && !status.floatingVisible &&
                    (mouseEnabled || stylusEnabled),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.experimental_start))
            }
            if (status.floatingVisible) {
                Button(
                    onClick = { ExperimentalPointerSession.stop() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.experimental_stop))
                }
            }
            Text(
                text = stringResource(R.string.experimental_default_render_note),
                color = Color(0xFFD7E3ED)
            )
            status.event?.let { event ->
                Text(
                    text = stringResource(
                        R.string.experimental_event_format,
                        event.source.toString(16),
                        event.action,
                        event.x,
                        event.y,
                        event.pressure,
                        event.count
                    ),
                    color = Color(0xFFD7E3ED)
                )
            }
        }
        status.message?.let { message ->
            Text(text = message, color = Color(0xFFD7E3ED))
        }
        localError?.let { message ->
            Text(text = message, color = Color(0xFFFFB36B))
        }
    }

    if (showWarning) {
        AlertDialog(
            onDismissRequest = { showWarning = false },
            title = { Text(stringResource(R.string.experimental_warning_title)) },
            text = { Text(stringResource(R.string.experimental_warning_dialog)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWarning = false
                        val started = ExperimentalPointerSession.start(mouseEnabled, stylusEnabled)
                        localError = if (started) {
                            null
                        } else {
                            context.getString(R.string.experimental_service_not_connected)
                        }
                    }
                ) {
                    Text(stringResource(R.string.experimental_warning_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showWarning = false }) {
                    Text(stringResource(R.string.experimental_warning_cancel))
                }
            }
        )
    }
}

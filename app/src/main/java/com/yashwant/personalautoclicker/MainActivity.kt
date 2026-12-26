package com.yashwant.personalautoclicker

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yashwant.personalautoclicker.ui.theme.PersonalAutoClickerTheme

object AutoClickerConfig {
    var tapX: Float = 500f
    var tapY: Float = 1000f
    var intervalMs: Long = 1000L
    var continuousMode: Boolean = true
    var repeatCount: Int = 1
}

class MainActivity : ComponentActivity() {

    private var accessibilityOn by mutableStateOf(false)
    private var overlayOn by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        refreshPermissionStatus()

        setContent {
            PersonalAutoClickerTheme {
                AutoClickerScreen(
                    accessibilityOn = accessibilityOn,
                    overlayOn = overlayOn,
                    openAccessibilitySettings = {
                        showAccessibilityExplanation()
                    },
                    openOverlayPermission = {
                        showOverlayExplanation()
                    },
                    startFloatingControls = {
                        startFloatingControlsIfAllowed()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionStatus()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            refreshPermissionStatus()
        }
    }

    private fun refreshPermissionStatus() {
        accessibilityOn = AutoClickerService.instance != null
        overlayOn = Settings.canDrawOverlays(this)
    }

    private fun showAccessibilityExplanation() {
        AlertDialog.Builder(this)
            .setTitle("Allow tap and swipe automation?")
            .setMessage(
                "Personal Auto Clicker uses Android Accessibility " +
                        "to perform the taps and swipes you configure " +
                        "on the screen, including over other apps.\n\n" +
                        "These actions can activate buttons and change " +
                        "things in the app currently on screen. " +
                        "Check your tap positions before starting.\n\n" +
                        "This version does not use Accessibility to read " +
                        "screen text or collect passwords. It does not " +
                        "send Accessibility data to a server.\n\n" +
                        "You start sequences using the floating controls. " +
                        "Use Stop to stop a sequence. You can turn off " +
                        "this access at any time in Android Accessibility " +
                        "Settings.\n\n" +
                        "Choose Agree and continue to open Android " +
                        "Settings. You will still need to enable " +
                        "Personal Auto Clicker yourself."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Agree and continue") { _, _ ->
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
            .show()
    }

    private fun showOverlayExplanation() {
        if (Settings.canDrawOverlays(this)) {
            refreshPermissionStatus()
            Toast.makeText(
                this,
                "Floating controls permission is already enabled.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Allow floating controls?")
            .setMessage(
                "Personal Auto Clicker needs permission to display " +
                        "controls and tap or swipe markers over other apps.\n\n" +
                        "This lets you position actions and start or stop " +
                        "your sequences while another app is open.\n\n" +
                        "You can close the floating controls when finished " +
                        "and revoke this permission in Android Settings.\n\n" +
                        "Choose Agree and continue to open the permission " +
                        "settings. After granting permission, return here " +
                        "and tap Show Floating Controls."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Agree and continue") { _, _ ->
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            .show()
    }

    private fun startFloatingControlsIfAllowed() {
        refreshPermissionStatus()

        if (!overlayOn) {
            Toast.makeText(
                this,
                "Please allow floating controls first.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!accessibilityOn) {
            Toast.makeText(
                this,
                "Please enable Personal Auto Clicker in Accessibility Settings first.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        startService(
            Intent(this, FloatingControlService::class.java)
        )
    }
}

@Composable
fun AutoClickerScreen(
    accessibilityOn: Boolean,
    overlayOn: Boolean,
    openAccessibilitySettings: () -> Unit,
    openOverlayPermission: () -> Unit,
    startFloatingControls: () -> Unit
) {
    var intervalText by rememberSaveable {
        mutableStateOf(AutoClickerConfig.intervalMs.toString())
    }

    var continuousMode by rememberSaveable {
        mutableStateOf(AutoClickerConfig.continuousMode)
    }

    var repeatCountText by rememberSaveable {
        mutableStateOf(
            AutoClickerConfig.repeatCount.coerceAtLeast(1).toString()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Personal Auto Clicker",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Create tap and swipe automations, run them over other apps, and save reusable profiles.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        StatusCard(
            accessibilityOn = accessibilityOn,
            overlayOn = overlayOn,
            openAccessibilitySettings = openAccessibilitySettings
        )

        AutomationSettingsCard(
            intervalText = intervalText,
            onIntervalChange = { intervalText = it },
            continuousMode = continuousMode,
            onContinuousModeChange = { continuousMode = it },
            repeatCountText = repeatCountText,
            onRepeatCountChange = { repeatCountText = it }
        )

        FloatingControlsCard(
            overlayOn = overlayOn,
            openOverlayPermission = openOverlayPermission,
            showFloatingControls = {
                val interval = intervalText
                    .toLongOrNull()
                    ?.coerceAtLeast(100L)
                    ?: 1000L

                val repeats = repeatCountText
                    .toIntOrNull()
                    ?.coerceAtLeast(1)
                    ?: 1

                intervalText = interval.toString()
                repeatCountText = repeats.toString()

                AutoClickerConfig.intervalMs = interval
                AutoClickerConfig.continuousMode = continuousMode
                AutoClickerConfig.repeatCount = repeats

                startFloatingControls()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun StatusCard(
    accessibilityOn: Boolean,
    overlayOn: Boolean,
    openAccessibilitySettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = if (accessibilityOn) {
                    "Accessibility connected"
                } else {
                    "Accessibility not connected"
                },
                fontWeight = FontWeight.Medium
            )

            Text(
                text = if (overlayOn) {
                    "Floating controls permission enabled"
                } else {
                    "Floating controls permission not enabled"
                }
            )

            Text(
                text = if (accessibilityOn && overlayOn) {
                    "Ready. Tap Show Floating Controls to begin."
                } else {
                    "Enable both permissions to use automation."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = openAccessibilitySettings
            ) {
                Text("Accessibility Settings")
            }
        }
    }
}

@Composable
private fun AutomationSettingsCard(
    intervalText: String,
    onIntervalChange: (String) -> Unit,
    continuousMode: Boolean,
    onContinuousModeChange: (Boolean) -> Unit,
    repeatCountText: String,
    onRepeatCountChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Automation Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = intervalText,
                onValueChange = onIntervalChange,
                label = { Text("Default interval (ms)") },
                supportingText = {
                    Text("1000 ms = 1 second. Minimum: 100 ms.")
                },
                singleLine = true
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Continuous mode",
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Keep repeating until you press Stop",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = continuousMode,
                    onCheckedChange = onContinuousModeChange
                )
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = repeatCountText,
                onValueChange = onRepeatCountChange,
                enabled = !continuousMode,
                label = { Text("Repeat count") },
                singleLine = true
            )
        }
    }
}

@Composable
private fun FloatingControlsCard(
    overlayOn: Boolean,
    openOverlayPermission: () -> Unit,
    showFloatingControls: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Floating Automation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Create multiple taps, swipes, delays, sequences and saved profiles over other apps.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = openOverlayPermission,
                enabled = !overlayOn
            ) {
                Text(
                    if (overlayOn) {
                        "Floating Permission Enabled"
                    } else {
                        "Allow Floating Controls"
                    }
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = showFloatingControls
            ) {
                Text("Show Floating Controls")
            }
        }
    }
}
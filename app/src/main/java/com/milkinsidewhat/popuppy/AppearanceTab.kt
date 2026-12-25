package com.milkinsidewhat.popuppy

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.roundToInt

@Composable
fun AppearanceTab(prefs: SharedPreferences) {

    val context = LocalContext.current

    var popupDurationSec by remember {
        mutableStateOf(prefs.getInt("popup_duration_sec", 6))
    }

    var hasOverlay by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    val previewOverlay = remember {
        PopupOverlay(context)
    }

    var imageSizeDp by remember {
        mutableStateOf(prefs.getInt("image_size_dp", 100))
    }

    var cardWidthPercent by remember {
        mutableStateOf(prefs.getInt("card_width_percent", 85))
    }

    var cornerRadiusDp by remember {
        mutableStateOf(prefs.getInt("corner_radius_dp", 24))
    }

    var popupPosition by remember {
        mutableStateOf(prefs.getInt("popup_position", 0))
    }

    var deviceNamePosition by remember {
        mutableStateOf(prefs.getInt("name_pos_int", 1))
    }

    var batteryNamePosition by remember {
        mutableStateOf(prefs.getInt("batt_pos_int", 1))
    }

    var customUri by remember {
        mutableStateOf(prefs.getString("custom_image_uri", null))
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),

        onResult = { uri ->
            if (uri != null) {
                try {
                    val addPic: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    context.contentResolver.takePersistableUriPermission(uri, addPic)
                } catch (e: SecurityException) {
                }

                prefs.edit().putString("custom_image_uri", uri.toString()).apply()
                customUri = uri.toString()

            }
        }
    )

    LifecycleResumeEffect(Unit) {
        hasOverlay = Settings.canDrawOverlays(context)
        onPauseOrDispose {}
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        OutlinedCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
        {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {

                val popupPOSstring = when (popupPosition) {
                    0 -> "Down"

                    1 -> "Center"

                    else -> "Up"
                }

                val deviceNamePositionStr = when (deviceNamePosition) {
                    0 -> "Left"

                    1 -> "Center"

                    else -> "Right"
                }

                val batteryNamePositionStr = when (batteryNamePosition) {
                    0 -> "Left"

                    1 -> "Center"

                    else -> "Right"
                }

                Text("Popup Appearance", style = MaterialTheme.typography.titleMedium)
                Text(
                    text =
                        if (customUri != null) {
                            "Custom Image / GIF is active"
                        } else "Using default headphones icon",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp))
                {
                    FilledTonalButton(
                        onClick = {
                            imagePickerLauncher.launch(arrayOf("image/*"))
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)
                    ) { Text("Choose Custom\nImage / GIF") }

                    OutlinedButton(
                        onClick = {
                            prefs.edit().remove("custom_image_uri").apply(); customUri = null
                        },
                        enabled = customUri != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Reset\nto Default") }
                }

                Text(
                    "Display duration: $popupDurationSec sec",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = popupDurationSec.toFloat(),
                    onValueChange = { newValue ->
                        val sec = newValue.roundToInt()
                        popupDurationSec = sec
                        prefs.edit().putInt("popup_duration_sec", sec).apply()
                    },
                    valueRange = 2f..10f,
                    steps = 7
                )

                Text(
                    "Image Size: $imageSizeDp dp",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = imageSizeDp.toFloat(),
                    onValueChange = { newValue ->
                        val dp = newValue.roundToInt()
                        imageSizeDp = dp
                        prefs.edit().putInt("image_size_dp", dp).apply()
                    },
                    valueRange = 60f..160f,
                    steps = 9
                )

                Text(
                    "Card Width: $cardWidthPercent%",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = cardWidthPercent.toFloat(),
                    onValueChange = { newValue ->
                        val percent = newValue.roundToInt()
                        cardWidthPercent = percent
                        prefs.edit().putInt("card_width_percent", percent).apply()
                    },
                    valueRange = 60f..95f,
                    steps = 6
                )

                Text(
                    "Corner Radius: $cornerRadiusDp dp",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = cornerRadiusDp.toFloat(),
                    onValueChange = { newValue ->
                        val dp = newValue.roundToInt()
                        cornerRadiusDp = dp
                        prefs.edit().putInt("corner_radius_dp", dp).apply()
                    },
                    valueRange = 0f..48f,
                    steps = 11
                )

                Text(
                    "Popup Position: $popupPOSstring",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = popupPosition.toFloat(),
                    onValueChange = { newValue ->
                        val numPosition = newValue.roundToInt()
                        popupPosition = numPosition
                        prefs.edit().putInt("popup_position", numPosition).apply()
                    },
                    valueRange = 0f..2f,
                    steps = 1
                )

                Text(
                    "Name Position: $deviceNamePositionStr",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = deviceNamePosition.toFloat(),
                    onValueChange = { newValue ->
                        val numPosition = newValue.roundToInt()
                        deviceNamePosition = numPosition
                        prefs.edit().putInt("name_pos_int", numPosition).apply()
                    },
                    valueRange = 0f..2f,
                    steps = 1
                )

                Text(
                    "Battery Position: $batteryNamePositionStr",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = batteryNamePosition.toFloat(),
                    onValueChange = { newValue ->
                        val numPosition = newValue.roundToInt()
                        batteryNamePosition = numPosition
                        prefs.edit().putInt("batt_pos_int", numPosition).apply()
                    },
                    valueRange = 0f..2f,
                    steps = 1
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                )
                {

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp))
                    {

                        Button(
                            onClick = {
                                prefs.edit()
                                    .remove("image_size_dp")
                                    .remove("card_width_percent")
                                    .remove("corner_radius_dp")
                                    .remove("popup_position")
                                    .remove("name_pos_int")
                                    .remove("batt_pos_int")
                                    .apply()

                                imageSizeDp = 100
                                cardWidthPercent = 85
                                cornerRadiusDp = 24
                                popupPosition = 0
                                deviceNamePosition = 1
                                batteryNamePosition = 1
                            },
                            enabled = imageSizeDp != 100 || cardWidthPercent != 85 || cornerRadiusDp != 24 || popupPosition != 0 || deviceNamePosition != 1 || batteryNamePosition != 1,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("Reset Layout to Default") }

                        OutlinedButton(
                            onClick = {
                                if (!hasOverlay) {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                } else {
                                    previewOverlay.show("Your Device Name", "Battery: 85%")
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("Test Popup") }
                    }
                }
            }
        }
    }
}
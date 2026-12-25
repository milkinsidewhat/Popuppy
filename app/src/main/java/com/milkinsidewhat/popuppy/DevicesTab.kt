package com.milkinsidewhat.popuppy

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.SharedPreferences
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@SuppressLint("MissingPermission")

@Composable fun DevicesTab(prefs: SharedPreferences, hasBluetooth: Boolean) {
    val context = LocalContext.current

    val clipboardManager = LocalClipboardManager.current

    var ignoredDevices by remember {
        mutableStateOf(prefs.getStringSet("ignored_devices", emptySet()) ?: emptySet())
    }

    val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java)?.adapter

    val bondedDevices = if (hasBluetooth == true) {
        bluetoothAdapter?.bondedDevices?.toList() ?: emptyList() } else { emptyList() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {

        OutlinedCard(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
        )
        {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                Text("Devices", style = MaterialTheme.typography.titleMedium)

                if (bondedDevices.isEmpty()) {
                    Text(
                        "No paired Bluetooth devices found",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    bondedDevices.forEach { device ->
                        val isEnabled = !ignoredDevices.contains(device.address)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {
                            // Text(text = device.name ?: device.address)

                            Column(modifier = Modifier.weight(1f))
                            {
                                Text(text = device.name ?: device.address)

                                Text(
                                    text = device.address,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    modifier = Modifier
                                        .clickable { clipboardManager.setText(AnnotatedString(device.address)) }
                                )
                            }



                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { checked ->
                                    val updated = ignoredDevices.toMutableSet()
                                    if (checked) updated.remove(device.address) else updated.add(
                                        device.address
                                    )
                                    ignoredDevices = updated
                                    prefs.edit().putStringSet("ignored_devices", updated).apply()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
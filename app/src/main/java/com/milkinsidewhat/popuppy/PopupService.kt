package com.milkinsidewhat.popuppy

import android.Manifest
import android.Manifest.permission
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat

class PopupService : Service()
{

    private lateinit var popupOverlay: PopupOverlay
    val receiver = object : BroadcastReceiver()
    {
        @SuppressLint("MissingPermission")
        override fun onReceive(
            context: Context?,
            intent: Intent?

        ) {
            //функция запускающая попап при подключении устройства
            if(intent?.action == BluetoothDevice.ACTION_ACL_CONNECTED)
            {
                val device = IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE,
                    BluetoothDevice::class.java)
                //deviceInfo = "${device?.name} (${device?.address})"
                // проверка было ли сопряжено когда-то устройство, если да, вылезает попап, если нет - null
                if (device?.bondState == BluetoothDevice.BOND_BONDED) {

                    val title = if (device?.name?.contains("JBL", ignoreCase = true) == true) {
                        Log.d("POPUP_SERVICE", "JBL detected: (${device?.name})")
                        "${device?.name}"
                    } else if (device?.name?.contains("Sony", ignoreCase = true) == true) {
                        Log.d("POPUP_SERVICE", "Sony detected: (${device?.name})")
                        "${device?.name}"
                    } else {
                        Log.d("POPUP_SERVICE", "*Random kid:* ${device?.name}")
                        "Unknown brand: (${device?.name})"
                    }

                    val level = getBatteryLevel(device)
                    val batteryText = if (level >= 0) "Battery: $level%" else "Connected"

                    popupOverlay.show(title, batteryText)
                }
            }

            //при отключении
            else if(intent?.action == BluetoothDevice.ACTION_ACL_DISCONNECTED)
            {
                val device = IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE,
                    BluetoothDevice::class.java)
                Log.d("POPUP_SERVICE", "Device disconnected ${device?.name}")
                popupOverlay.hide()
            }

            //при изменении заряда батареи без перерисовывания карточки :Ъ
            else if (intent?.action == "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
            {
                if (!popupOverlay.isShowing()) return
                val level = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                if (level >= 0)
                {
                    popupOverlay.updateBattery("Battery: $level%")
                }
            }
        }
    }



    override fun onCreate()
    {
        super.onCreate()
        popupOverlay = PopupOverlay(this)
        val filter = IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED)
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        filter.addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }

    override fun onDestroy() {
        popupOverlay.hide()
        super.onDestroy()
        unregisterReceiver(receiver)
    }
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun getBatteryLevel(device: BluetoothDevice?): Int {
        if (device == null) return -1
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            method.invoke(device) as? Int ?: -1
        } catch (e: Exception) {
            -1
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
        {
            stopSelf()
            return START_NOT_STICKY
        }

        val channel = NotificationChannel(
            "popup_channel", "Foreground Service Popuppy (hewwooo!!)",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(this, "popup_channel")
        .setContentTitle("Popuppy working")
            .setContentText("Waiting for devices... i think u understand")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        }
        else
        {
            startForeground(1, notification)
        }
        return START_STICKY
    }
}
package com.milkinsidewhat.popuppy

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.milkinsidewhat.popuppy.ui.theme.PopuppyTheme
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PopuppyTheme {
                Scaffold(modifier = Modifier.fillMaxSize(), topBar = {CenterAlignedTopAppBar(title = {Text(text = buildAnnotatedString {
                    append("\n")
                    append("Welcome to \n")

                    withStyle(
                        style = SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9C27B0)
                        )
                    ) {
                        append("Popuppy")
                    }
                    append(" Control Panel!\n")
                },
                    fontSize = 22.sp,
                    color = Color(0xFF9C27B0)

                )})} ) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)

                    )
                }
            }
        }
    }
}


//Этот кусок текста отвечает за UI (User Interface, грубо говоря Пользовательский Интерфейс... ну ты понял)
@SuppressLint("MissingPermission")
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier)
{
    val context = LocalContext.current

    val clipboardManager = LocalClipboardManager.current

    val prefs = remember {
        context.getSharedPreferences("popuppy_prefs", Context.MODE_PRIVATE)
    }

    var showWindow by remember {
        mutableStateOf(false)
    }

    var tapCount by remember {
        mutableStateOf(0)
    }

    var lastTapTime by remember {
        mutableStateOf(0L)
    }

    var customUri by remember {
        mutableStateOf(prefs.getString("custom_image_uri", null))
    }

    var popupDurationSec by remember {
        mutableStateOf(prefs.getInt("popup_duration_sec", 6))
    }

    val previewOverlay = remember {
        PopupOverlay(context)
    }

    var hasBluetooth by remember {
        mutableStateOf(checkBluetoothPermission(context))
    }

    var hasOverlay by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    var hasNotifications by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }

    var ignoredDevices by remember {
        mutableStateOf(prefs.getStringSet("ignored_devices", emptySet()) ?: emptySet())
    }

    val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java)?.adapter

    val bondedDevices = if (hasBluetooth == true)
    {
        bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }
    else
    {
        emptyList()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasBluetooth = checkBluetoothPermission(context)
            hasNotifications = NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    )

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
        hasBluetooth = checkBluetoothPermission(context)
        hasOverlay = Settings.canDrawOverlays(context)
        hasNotifications = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose {}
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        // карточка с запуском и тестом попапаапапапапа
        ElevatedCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
        {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            )
            {

                Text("Service & Preview", style = MaterialTheme.typography.titleMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp))
                {

                    // кнопка запуска сервиса + ранняя проверка на разрешения - иначе падение по java.lang.SecurityException
                    Button(
                        onClick = {
                            val intent = Intent(context, PopupService::class.java)
                            val bluetoothAdapter =
                                context.getSystemService(BluetoothManager::class.java)?.adapter

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ContextCompat.checkSelfPermission
                                    (context,Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) }
                            else if (!Settings.canDrawOverlays(context)) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } else if (bluetoothAdapter?.isEnabled != true) {
                                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                                context.startActivity(intent)
                                } else {
                                ContextCompat.startForegroundService(context, intent)
                            }
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)
                    ) { Text("Start Service") }

                    OutlinedButton(
                        onClick = {

                            context.stopService(Intent(context, PopupService::class.java))

                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)
                    ) { Text("Stop Service") }

                }
                FilledTonalButton(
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
                    }, modifier = Modifier.fillMaxWidth()
                ) { Text("Test Popup") }
            }
        }

        // попап настройкаитд
        OutlinedCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
        {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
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
                        }, enabled = customUri != null, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)
                    ) { Text("Reset\nto Default") }
                }
                Text("Display duration: $popupDurationSec sec", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = popupDurationSec.toFloat(),
                    onValueChange = { newValue ->
                        val sec = newValue.roundToInt()
                        popupDurationSec = sec
                        prefs.edit().putInt("popup_duration_sec", sec).apply() },
                    valueRange = 2f..10f,
                    steps = 7
                )
            }
        }

        // выдача разрешереееен
        OutlinedCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
        {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                Text("Permissions", style = MaterialTheme.typography.titleMedium)

                PermissionRow(
                    title = "Bluetooth",
                    isGranted = hasBluetooth
                ) {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    {
                        permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    }
                    else
                    {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }

                PermissionRow(
                    title = "Always on Top",
                    isGranted = hasOverlay
                ) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}"))
                    context.startActivity(intent)
                }

                PermissionRow(
                    title = "Notifications",
                    isGranted = hasNotifications,
                    isOptional = true
                ) {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    else
                    {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        context.startActivity(intent)
                    }
                }
            }
        }

        OutlinedCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth())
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
                }

                else {
                    bondedDevices.forEach{
                        device -> val isEnabled = !ignoredDevices.contains(device.address)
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
                                    if (checked) updated.remove(device.address) else updated.add(device.address)
                                    ignoredDevices = updated
                                    prefs.edit().putStringSet("ignored_devices", updated).apply()
                                }
                            )
                        }
                    }
                }
            }
        }

        Text(
            text="v0.2.0-αlphα",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null )
            {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastTapTime > 1000L) {
                    tapCount = 1
                } else {
                    tapCount++
                }
                lastTapTime = currentTime

                if(tapCount == 5)
                {
                    showWindow = true
                    tapCount = 0
                }
            }
        )

        if(showWindow) {
            AlertDialog(
                onDismissRequest = { showWindow = false},
                confirmButton = {
                    TextButton(onClick = { showWindow = false}){
                        Text("Okay..?")}
                },
                text = { Text("0nce was 399") }
            )
        }
    }
}




@Composable
private fun PermissionRow(title: String, isGranted: Boolean, isOptional: Boolean = false, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically)
    {
        Column(modifier = Modifier.weight(1f))
        {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!isGranted) {
                Text(text = if (isOptional) "Optional" else "Required")
            }
        }

        if (isGranted) {
            Text(
                "Granted",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        } else {
            FilledTonalButton(
                onClick = onClick
            ) { Text("Grant") }
        }
    }
}




private fun checkBluetoothPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PopuppyTheme {
        Greeting("Android")
    }
}
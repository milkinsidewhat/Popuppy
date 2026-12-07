package com.milkinsidewhat.popuppy

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.milkinsidewhat.popuppy.ui.theme.PopuppyTheme
import kotlin.contracts.contract


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PopuppyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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

        val prefs = remember { context.getSharedPreferences("popuppy_prefs", Context.MODE_PRIVATE) }

        val permissssssionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted -> }
        )


        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),

            onResult = { uri -> if (uri != null) {
                try {
                    val addPic: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    context.contentResolver.takePersistableUriPermission(uri, addPic)
                } catch (e: Exception) {}

                prefs.edit().putString("custom_image_uri", uri.toString()).apply()

                }
            }
        )






        Column(modifier = modifier)
        {

            Text(text = buildAnnotatedString {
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
                fontSize = 25.sp,
                color = Color(0xFF9C27B0)

            )

            Button(
                onClick = {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    {
                        permissssssionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    }
                    else
                    {
                        permissssssionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }


                },
                enabled = true
            ) { Text("Give Bluetooth Permission") }

            Button(
                onClick = {
                    imagePickerLauncher.launch(arrayOf("image/*"))
                }
            ) {Text("Choose Custom Image / GIF")}

            Button(
                onClick = {
                    prefs.edit().remove("custom_image_uri").apply()
                }
            ) {Text("Reset Icon to Default")}

            Button(
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}"))
                        context.startActivity(intent)
                },
            ) { Text("Turn On Always on top") }

            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                    permissssssionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                    else if(!NotificationManagerCompat.from(context).areNotificationsEnabled())
                    {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            context.startActivity(intent)
                    }
                },
            ) { Text("Give Notification Permission") }

            // кнопка запуска сервиса + ранняя проверка на разрешения - иначе падение по java.lang.SecurityException
            Button(
                onClick = {
                    val intent = Intent(context, PopupService::class.java)
                    val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java)?.adapter

                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(context,
                            Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
                    {
                        permissssssionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    }

                    else if(!Settings.canDrawOverlays(context))
                    {
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}"))
                        context.startActivity(intent)
                    }

                    else if(bluetoothAdapter?.isEnabled != true)
                    {
                        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                        context.startActivity(intent)
                    }

                    else
                    {
                        ContextCompat.startForegroundService(context, intent)
                    }
                }
            ) { Text("Start Foreground Service") }

            Text(text="v0.1.0-αlpha")
        }
    }

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PopuppyTheme {
        Greeting("Android")
    }
}
package com.captain.audiosense

import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class OutputDevice(val id: Int, val name: String, val kind: String)

class MainActivity : ComponentActivity() {
    private lateinit var audioManager: AudioManager
    private var outputs by mutableStateOf<List<OutputDevice>>(emptyList())

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = refresh()
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioManager = getSystemService(AudioManager::class.java)
        audioManager.registerAudioDeviceCallback(callback, null)
        refresh()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF75E0C1),
                background = Color(0xFF0B1118),
                surface = Color(0xFF151F2A)
            )) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B1118)) {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {
                        Text("AudioSense", fontSize = 30.sp, color = Color.White)
                        Text("Audio output monitor", color = Color.LightGray)
                        Spacer(Modifier.height(24.dp))
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp)) {
                                Text(outputs.size.toString(), fontSize = 34.sp, color = Color(0xFF75E0C1))
                                Text("AVAILABLE OUTPUT DEVICES")
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Text("Connected outputs", fontSize = 18.sp, color = Color.White)
                        Spacer(Modifier.height(10.dp))
                        if (outputs.isEmpty()) {
                            Text("No output devices detected.", color = Color.LightGray)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(outputs, key = { it.id }) { item ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(16.dp)) {
                                            Text(item.name, color = Color.White, fontSize = 16.sp)
                                            Text(item.kind, color = Color(0xFF75E0C1), fontSize = 12.sp)
                                            Text("Device ID: ${item.id}", color = Color.LightGray, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("Updates automatically when audio devices connect or disconnect.", color = Color.Gray, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Android does not let ordinary apps inspect the exact active output route of every other app.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    private fun refresh() {
        outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map { d ->
            val kind = when (d.type) {
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Phone speaker"
                AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Earpiece"
                AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired headset"
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired headphones"
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth call audio"
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth media audio"
                AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "USB audio"
                AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_HDMI_ARC -> "HDMI audio"
                AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER -> "Bluetooth LE audio"
                else -> "Other audio device"
            }
            OutputDevice(d.id, d.productName?.toString()?.takeIf { it.isNotBlank() } ?: kind, kind)
        }
    }

    override fun onDestroy() {
        if (::audioManager.isInitialized) audioManager.unregisterAudioDeviceCallback(callback)
        super.onDestroy()
    }
}

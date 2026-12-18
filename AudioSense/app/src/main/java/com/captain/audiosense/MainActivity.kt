package com.captain.audiosense

import android.app.Activity
import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var audioManager: AudioManager
    private lateinit var statusText: TextView
    private lateinit var devicesText: TextView
    private lateinit var deviceCallback: AudioDeviceCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createInterface()

        deviceCallback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                refreshDevices()
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                refreshDevices()
            }
        }
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
        refreshDevices()
    }

    private fun createInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(0xFF101820.toInt())
        }

        root.addView(TextView(this).apply {
            text = "AudioSense"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
        }, matchWrap())

        root.addView(TextView(this).apply {
            text = "Audio output monitor"
            textSize = 14f
            setTextColor(0xFFB8C7D1.toInt())
            setPadding(0, dp(4), 0, dp(22))
        }, matchWrap())

        statusText = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF7DE3B1.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFF1D303A.toInt())
        }
        root.addView(statusText, matchWrap())

        root.addView(TextView(this).apply {
            text = "AVAILABLE OUTPUT DEVICES"
            textSize = 12f
            setTextColor(0xFF9DB2BF.toInt())
            setPadding(0, dp(24), 0, dp(10))
        }, matchWrap())

        devicesText = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setLineSpacing(dp(8).toFloat(), 1f)
        }
        val scroll = ScrollView(this).apply { addView(devicesText) }
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        root.addView(TextView(this).apply {
            text = "AudioSense lists output devices currently available to Android and refreshes when devices connect or disconnect. Android restricts ordinary apps from inspecting the exact active audio route of every other app."
            textSize = 12f
            setTextColor(0xFF9DB2BF.toInt())
            setPadding(0, dp(18), 0, 0)
        }, matchWrap())

        setContentView(root)
    }

    private fun refreshDevices() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        statusText.text = if (outputs.isEmpty()) {
            "No audio output devices detected"
        } else {
            "${outputs.size} output device(s) detected"
        }

        devicesText.text = if (outputs.isEmpty()) {
            "Connect headphones, a Bluetooth device, USB audio, or use the built-in speaker."
        } else {
            outputs.mapIndexed { index, device ->
                val product = device.productName?.toString()?.takeIf { it.isNotBlank() }
                val name = product ?: deviceTypeName(device.type)
                "${index + 1}. $name\n   ${deviceTypeName(device.type)}"
            }.joinToString("\n\n")
        }
    }

    private fun deviceTypeName(type: Int): String = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Built-in earpiece"
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Built-in speaker"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired headset"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired headphones"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP"
        AudioDeviceInfo.TYPE_USB_DEVICE -> "USB audio device"
        AudioDeviceInfo.TYPE_USB_HEADSET -> "USB headset"
        AudioDeviceInfo.TYPE_HDMI -> "HDMI audio"
        AudioDeviceInfo.TYPE_HDMI_ARC -> "HDMI ARC"
        AudioDeviceInfo.TYPE_HEARING_AID -> "Hearing aid"
        AudioDeviceInfo.TYPE_BLE_HEADSET -> "Bluetooth LE headset"
        AudioDeviceInfo.TYPE_BLE_SPEAKER -> "Bluetooth LE speaker"
        else -> "Audio device (type $type)"
    }

    override fun onDestroy() {
        if (::deviceCallback.isInitialized && ::audioManager.isInitialized) {
            audioManager.unregisterAudioDeviceCallback(deviceCallback)
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
}

package com.fury.assistant.actions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import android.view.KeyEvent
import com.fury.assistant.data.remote.DeviceActionPayload
import com.fury.assistant.model.PendingActionConfirmation

sealed class ActionResult {
    data class Executed(val message: String) : ActionResult()
    data class NeedsConfirmation(val confirmation: PendingActionConfirmation) : ActionResult()
    data class Failed(val reason: String) : ActionResult()
}

class AndroidActionEngine(private val context: Context) {

    fun execute(payload: DeviceActionPayload): ActionResult {
        return when (payload.type.uppercase()) {
            "OPEN_APP" -> openApp(payload.target.orEmpty())
            "FLASHLIGHT_ON" -> setFlashlight(true)
            "FLASHLIGHT_OFF" -> setFlashlight(false)
            "SET_ALARM" -> setAlarm(payload.hour ?: 6, payload.minute ?: 0, payload.target ?: "FURY Alarm")
            "SET_TIMER" -> setTimer(payload.minute ?: 5, payload.target ?: "FURY Timer")
            "OPEN_WIFI" -> openSettings(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi Settings")
            "OPEN_BLUETOOTH" -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth Settings")
            "OPEN_DEVICE_INFO" -> openSettings(Settings.ACTION_DEVICE_INFO_SETTINGS, "Device Info")
            "OPEN_SETTINGS" -> openSettings(Settings.ACTION_SETTINGS, "System Settings")
            "VOLUME_UP" -> adjustVolume(AudioManager.ADJUST_RAISE, "Increased media volume")
            "VOLUME_DOWN" -> adjustVolume(AudioManager.ADJUST_LOWER, "Decreased media volume")
            "MEDIA_PAUSE", "MEDIA_PLAY", "MEDIA_TOGGLE" -> toggleMediaPlayback()
            "PREPARE_CALL" -> {
                val number = payload.target.orEmpty()
                ActionResult.NeedsConfirmation(
                    PendingActionConfirmation(
                        title = "Confirm Call",
                        description = "Open dialer for ${number.ifBlank { "selected number" }}?",
                        onConfirm = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                )
            }
            "PREPARE_SMS" -> {
                val target = payload.target.orEmpty()
                ActionResult.NeedsConfirmation(
                    PendingActionConfirmation(
                        title = "Confirm Message",
                        description = "Prepare SMS to ${target.ifBlank { "recipient" }}?",
                        onConfirm = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$target")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )
                )
            }
            else -> ActionResult.Failed("Unsupported or non-allowlisted action: ${payload.type}")
        }
    }

    fun openApp(appNameOrPackage: String): ActionResult {
        if (appNameOrPackage.isBlank()) return ActionResult.Failed("No app name specified.")
        val pm = context.packageManager
        val directIntent = pm.getLaunchIntentForPackage(appNameOrPackage)
        if (directIntent != null) {
            directIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(directIntent)
            return ActionResult.Executed("Opened $appNameOrPackage")
        }

        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        val match = apps.firstOrNull {
            it.loadLabel(pm).toString().contains(appNameOrPackage, ignoreCase = true)
        }
        return if (match != null) {
            val launch = pm.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                ActionResult.Executed("Opened ${match.loadLabel(pm)}")
            } else {
                ActionResult.Failed("Could not launch ${match.loadLabel(pm)}")
            }
        } else {
            ActionResult.Failed("App '$appNameOrPackage' not found on this device.")
        }
    }

    fun setFlashlight(enabled: Boolean): ActionResult {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return ActionResult.Failed("No camera flash available on this device.")
            cm.setTorchMode(cameraId, enabled)
            ActionResult.Executed(if (enabled) "Flashlight turned ON" else "Flashlight turned OFF")
        } catch (e: Exception) {
            ActionResult.Failed("Flashlight error: ${e.localizedMessage ?: "Permission or hardware unavailable"}")
        }
    }

    fun setAlarm(hour: Int, minute: Int, label: String): ActionResult {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
                putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult.Executed(String.format("Alarm prepared for %02d:%02d", hour, minute))
        } catch (e: Exception) {
            ActionResult.Failed("Could not open Clock app for alarm.")
        }
    }

    fun setTimer(minutes: Int, label: String): ActionResult {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, (minutes.coerceAtLeast(1)) * 60)
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult.Executed("Timer prepared for $minutes min")
        } catch (e: Exception) {
            ActionResult.Failed("Could not open Clock app for timer.")
        }
    }

    fun openSettings(action: String, title: String): ActionResult {
        return try {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            ActionResult.Executed("Opened $title")
        } catch (e: Exception) {
            ActionResult.Failed("Unable to open $title")
        }
    }

    private fun adjustVolume(direction: Int, successMsg: String): ActionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        return ActionResult.Executed(successMsg)
    }

    private fun toggleMediaPlayback(): ActionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        return ActionResult.Executed("Toggled media playback")
    }
}

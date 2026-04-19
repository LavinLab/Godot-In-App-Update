package com.lavinlab.gupgotlib

import android.app.Activity
import android.content.Intent
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.appupdate.AppUpdateOptions
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

class GodotPlayUpdate(godot: Godot) : GodotPlugin(godot) {

    private val activity: Activity = godot.getActivity()!!
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)
    private var updateMode: Int = AppUpdateType.IMMEDIATE  // Default to immediate

    companion object {
        private const val REQUEST_IMMEDIATE = 1001
        private const val REQUEST_FLEXIBLE = 1002
    }

    override fun getPluginName() = "GodotPlayUpdate"

    override fun getPluginSignals(): MutableSet<SignalInfo> {
        return mutableSetOf(
            SignalInfo("update_available"),
            SignalInfo("no_update_available"),
            SignalInfo("update_error", String::class.java),
            SignalInfo("update_completed")
        )
    }

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> {
                if (updateMode == AppUpdateType.FLEXIBLE) {
                    appUpdateManager.completeUpdate()
                }
            }
            InstallStatus.INSTALLED -> emitSignal("update_completed")
            InstallStatus.FAILED -> emitSignal("update_error", "Install failed: ${state.installErrorCode()}")
            else -> { /* ignore other states */ }
        }
    }

    @UsedByGodot
    fun initPlugin() {
        appUpdateManager.registerListener(installListener)
    }

    @UsedByGodot
    fun setUpdateMode(mode: String) {
        updateMode = if (mode == "flexible") AppUpdateType.FLEXIBLE else AppUpdateType.IMMEDIATE
    }

    @UsedByGodot
    fun checkForUpdates() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            when {
                info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(updateMode) -> {
                    emitSignal("update_available")
                    startUpdate(info)
                }
                info.updateAvailability() == UpdateAvailability.UPDATE_NOT_AVAILABLE -> {
                    emitSignal("no_update_available")
                }
                info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                    startUpdate(info)
                }
                else -> {
                    emitSignal("update_error", "Update not available or not allowed")
                }
            }
        }.addOnFailureListener { e ->
            emitSignal("update_error", e.message ?: "Check failed")
        }
    }

    private fun startUpdate(info: com.google.android.play.core.appupdate.AppUpdateInfo) {
        try {
            activity.runOnUiThread {
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    activity,
                    AppUpdateOptions.newBuilder(updateMode).build(),
                    if (updateMode == AppUpdateType.IMMEDIATE) REQUEST_IMMEDIATE else REQUEST_FLEXIBLE
                )
            }
        } catch (e: Exception) {
            emitSignal("update_error", e.message ?: "Failed to start update")
        }
    }

    override fun onMainActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onMainActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_CANCELED) {
            emitSignal("update_error", "User cancelled")
        }
    }

    override fun onMainDestroy() {
        appUpdateManager.unregisterListener(installListener)
        super.onMainDestroy()
    }
}
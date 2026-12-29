package dev.josermorales.simpleradiobrowser.updates

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import dev.josermorales.simpleradiobrowser.App

/** Receives what Android says about an installation: that it needs a confirmation, or that it failed. */
class InstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        when (status) {
            PackageInstaller.STATUS_SUCCESS -> Unit
            PackageInstaller.STATUS_PENDING_USER_ACTION -> askDriver(context, intent)
            else -> reportFailure(context, status)
        }
    }

    private fun askDriver(context: Context, intent: Intent) {
        val question = intent.confirmation()?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            if (question != null) context.startActivity(question)
        } catch (_: ActivityNotFoundException) {
            reportFailure(context, PackageInstaller.STATUS_FAILURE_BLOCKED)
        }
    }

    private fun reportFailure(context: Context, status: Int) {
        (context.applicationContext as App).container.appUpdater.onInstallFailed(status)
    }

    private fun Intent.confirmation(): Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelableExtra(Intent.EXTRA_INTENT)
    }
}

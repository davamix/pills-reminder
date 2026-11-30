package io.github.davamix.pillsreminder.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Opens Android's language setting for this app, where English, Spanish or the phone's language is chosen for the app
 * alone (NF-12). HyperOS has no menu that leads to it (P9 T2), so Settings opens it (P9 SPEC §4.3.8). Android keeps the
 * choice and applies it; the app stores none. Falls back to the app's App info, as the check's lines do (P7).
 */
fun openAppLanguage(activity: Context) {
    val app = Uri.fromParts("package", activity.packageName, null)
    for (action in listOf(Settings.ACTION_APP_LOCALE_SETTINGS, Settings.ACTION_APPLICATION_DETAILS_SETTINGS)) {
        try {
            activity.startActivity(Intent(action, app))
            return
        } catch (e: ActivityNotFoundException) {
            continue
        }
    }
}

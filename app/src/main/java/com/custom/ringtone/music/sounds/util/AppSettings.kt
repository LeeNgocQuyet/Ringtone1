package com.custom.ringtone.music.sounds.util

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.custom.ringtone.music.sounds.BuildConfig

fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

fun openPrivacyPolicy(context: Context) {
    openUrl(context, BuildConfig.PRIVACY_POLICY_URL)
}

fun openTermsOfUse(context: Context) {
    openUrl(context, BuildConfig.TERMS_URL)
}

fun openFeedbackEmail(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:${BuildConfig.SUPPORT_EMAIL}".toUri()
        putExtra(Intent.EXTRA_SUBJECT, "${BuildConfig.STORE_NAME} Feedback")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

fun shareApp(context: Context) {
    val playStoreUrl =
        "https://play.google.com/store/apps/details?id=${context.packageName}"
    val message = "Check out ${BuildConfig.STORE_NAME}!\n$playStoreUrl"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

fun openPlayStoreListing(context: Context) {
    val packageName = context.packageName
    val marketUri = "market://details?id=$packageName".toUri()
    val webUri =
        "https://play.google.com/store/apps/details?id=$packageName".toUri()
    val marketIntent = Intent(Intent.ACTION_VIEW, marketUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (marketIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(marketIntent)
    } else {
        openUrl(context, webUri.toString())
    }
}

package com.bharatseva.hub.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.bharatseva.hub.BuildConfig
import com.bharatseva.hub.data.CatalogEntity

/** Direct app intents, official package listing, or Chrome Custom Tabs; never webview scrapes. */
object LinkActions {
    fun open(context: Context, item: CatalogEntity) {
        require(item.status == "live") { "Old or unverified services cannot be opened directly" }
        if (item.type == "app") {
            val pkg = requireNotNull(item.packageId)
            val installed = context.packageManager.getLaunchIntentForPackage(pkg)
            if (installed != null) {
                try {
                    context.startActivity(installed.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    return
                } catch (_: ActivityNotFoundException) {
                    // The app may have been disabled or removed after the lookup.
                } catch (_: SecurityException) {
                    // Fall back if the installed app does not allow the launch.
                }
            }
            try {
                val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                    .setPackage("com.android.vending")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(market)
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: SecurityException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        } else {
            try {
                CustomTabsIntent.Builder().setShowTitle(true).build()
                    .launchUrl(context, Uri.parse(item.url))
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun share(context: Context, item: CatalogEntity, description: String, disclaimer: String, title: String) {
        val text = "${item.name}\n$description\n${item.url}\n$disclaimer"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    /** Draft only: requires an email recipient configured by app publisher before public release. */
    fun reportBrokenLink(context: Context, item: CatalogEntity, labels: ReportLabels) {
        val draft = makeReportDraft(item, labels)
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_SUBJECT, draft.subject)
            putExtra(Intent.EXTRA_TEXT, draft.body)
            if (BuildConfig.REPORT_EMAIL.isNotBlank())
                putExtra(Intent.EXTRA_EMAIL, arrayOf(BuildConfig.REPORT_EMAIL))
        }
        try {
            context.startActivity(Intent.createChooser(intent, labels.title))
        } catch (_: ActivityNotFoundException) {
            // Some devices lack a mail handler: fall back to any installed share target.
            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, draft.subject)
                putExtra(Intent.EXTRA_TEXT, draft.body)
            }, labels.fallbackTitle))
        }
    }
}

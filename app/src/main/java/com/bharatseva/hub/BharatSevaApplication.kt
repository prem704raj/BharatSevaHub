package com.bharatseva.hub

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bharatseva.hub.worker.CatalogRefreshWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val CATALOG_REFRESH_WORK = "catalog_daily_refresh"

@HiltAndroidApp
class BharatSevaApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // No background requests until the publisher configures a genuine HTTPS catalog URL.
        if (BuildConfig.CATALOG_URL.isNotBlank()) {
            val request = PeriodicWorkRequestBuilder<CatalogRefreshWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                CATALOG_REFRESH_WORK, ExistingPeriodicWorkPolicy.KEEP, request
            )
        } else {
            // An older build may have scheduled this work before the URL was removed.
            WorkManager.getInstance(this).cancelUniqueWork(CATALOG_REFRESH_WORK)
        }
    }
}

package com.bharatseva.hub.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bharatseva.hub.BuildConfig
import com.bharatseva.hub.data.CatalogRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CatalogRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: CatalogRepository
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        // A previously scheduled worker may start while its cancellation is pending.
        if (BuildConfig.CATALOG_URL.isBlank()) return Result.success()
        return if (repository.refresh().isSuccess) Result.success() else Result.retry()
    }
}

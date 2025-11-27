package com.example.cosmiccanvas.controller

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.cosmiccanvas.CosmicApp
import com.example.cosmiccanvas.data.repository.ApodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class WallpaperWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    // Helper to get repository (Manual DI)
    private val repository: ApodRepository
        get() = (applicationContext as CosmicApp).container.repository

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Get today's date
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

                // 2. Fetch APOD
                val apod = repository.getApodForDate(today) ?: return@withContext Result.retry()

                if (apod.mediaType != "image") {
                    // Cannot set video as wallpaper
                    return@withContext Result.success()
                }

                // 3. Download Image
                val imageUrl = apod.hdUrl ?: apod.url
                val bitmap = downloadBitmap(imageUrl) ?: return@withContext Result.retry()

                // 4. Set Wallpaper
                val wallpaperManager = WallpaperManager.getInstance(applicationContext)
                wallpaperManager.setBitmap(bitmap)

                Result.success()
            } catch (e: Exception) {
                Log.e("WallpaperWorker", "Error setting wallpaper", e)
                Result.retry()
            }
        }
    }

    private fun downloadBitmap(url: String): Bitmap? {
        return try {
            val inputStream = URL(url).openStream()
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        private const val WORK_NAME = "DailyWallpaperUpdate"

        fun schedule(context: Context, frequencyHours: Long = 24, wifiOnly: Boolean = true) {
            val constraintsBuilder = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)

            val request = PeriodicWorkRequestBuilder<WallpaperWorker>(frequencyHours, TimeUnit.HOURS)
                .setConstraints(constraintsBuilder.build())
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
             WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}

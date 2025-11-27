package com.example.cosmiccanvas.controller

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.cosmiccanvas.data.local.ApodEntity
import com.example.cosmiccanvas.data.repository.ApodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.URL
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BulkDownloadManager(
    private val context: Context,
    private val repository: ApodRepository
) {
    private val _downloadStatus = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
    val downloadStatus: StateFlow<DownloadStatus> = _downloadStatus.asStateFlow()

    sealed class DownloadStatus {
        object Idle : DownloadStatus()
        object FetchingMetadata : DownloadStatus()
        data class DownloadingImages(val progress: Int, val total: Int) : DownloadStatus()
        object Zipping : DownloadStatus()
        object Success : DownloadStatus()
        data class Error(val message: String) : DownloadStatus()
    }

    suspend fun downloadMonth(year: Int, month: Int) {
        withContext(Dispatchers.IO) {
            try {
                _downloadStatus.value = DownloadStatus.FetchingMetadata

                // Construct dates
                val start = String.format("%04d-%02d-01", year, month)
                // Simple logic to find end of month
                val end = if (month == 12) {
                    String.format("%04d-%02d-31", year, month)
                } else {
                    // Logic to get last day of month could be better, but assuming 31 for simplicity or using Calendar
                    // Let's use a safe bet or a library. I'll use simple string manipulation for now.
                    // Actually, APOD API handles range queries.
                    // Let's just fetch 1st to 31st (API handles invalid dates gracefully usually, or we use Calendar)
                    val nextMonth = if (month == 12) 1 else month + 1
                    val nextYear = if (month == 12) year + 1 else year
                    // To do it properly:
                    val cal = java.util.Calendar.getInstance()
                    cal.set(year, month - 1, 1)
                    val maxDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
                    String.format("%04d-%02d-%02d", year, month, maxDay)
                }

                val apods = repository.fetchApodsForRange(start, end).filter { it.mediaType == "image" }

                if (apods.isEmpty()) {
                    _downloadStatus.value = DownloadStatus.Error("No images found for this month.")
                    return@withContext
                }

                // Temp directory for images
                val tempDir = File(context.cacheDir, "temp_bulk_${System.currentTimeMillis()}")
                tempDir.mkdirs()

                var count = 0
                _downloadStatus.value = DownloadStatus.DownloadingImages(0, apods.size)

                for (apod in apods) {
                    val urlStr = apod.hdUrl ?: apod.url
                    val fileName = "${apod.date}.jpg"
                    val file = File(tempDir, fileName)

                    try {
                        val url = URL(urlStr)
                        url.openStream().use { input ->
                            FileOutputStream(file).use { output ->
                                input.copyTo(output)
                            }
                        }
                    } catch (e: Exception) {
                        // Skip failed downloads
                        e.printStackTrace()
                    }
                    count++
                    _downloadStatus.value = DownloadStatus.DownloadingImages(count, apods.size)
                }

                _downloadStatus.value = DownloadStatus.Zipping

                // Create Zip
                val zipFileName = "APOD_${year}_${month}.zip"
                // For API 29+, use MediaStore. For now, let's write to cache and move/notify DownloadManager.
                // Actually, simplest way to put in Downloads is DownloadManager but that downloads URLs.
                // To save a generated file to Downloads, we use MediaStore (API 29+) or File IO (API < 29).

                // Write zip to cache first
                val zipFile = File(context.cacheDir, zipFileName)
                zip(tempDir.listFiles()?.toList() ?: emptyList(), zipFile)

                // Move to Public Downloads
                saveToDownloads(zipFile, zipFileName)

                // Cleanup
                tempDir.deleteRecursively()
                zipFile.delete()

                _downloadStatus.value = DownloadStatus.Success

            } catch (e: Exception) {
                e.printStackTrace()
                _downloadStatus.value = DownloadStatus.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun zip(files: List<File>, zipFile: File) {
        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { out ->
            for (file in files) {
                FileInputStream(file).use { fi ->
                    BufferedInputStream(fi).use { origin ->
                        val entry = ZipEntry(file.name)
                        out.putNextEntry(entry)
                        origin.copyTo(out)
                    }
                }
            }
        }
    }

    private fun saveToDownloads(file: File, fileName: String) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri).use { output ->
                    FileInputStream(file).use { input ->
                        input.copyTo(output!!)
                    }
                }
            }
        } else {
            // Legacy Storage
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destFile = File(downloadsDir, fileName)
            FileInputStream(file).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
    }
}

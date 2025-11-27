package com.example.cosmiccanvas.controller

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cosmiccanvas.CosmicApp
import com.example.cosmiccanvas.data.local.ApodEntity
import com.example.cosmiccanvas.data.repository.ApodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class ApodController(application: Application) : AndroidViewModel(application) {

    private val repository: ApodRepository = (application as CosmicApp).container.repository
    private val bulkDownloadManager = BulkDownloadManager(application, repository)

    // UI State for Gallery
    val allApods: StateFlow<List<ApodEntity>> = repository.getAllApods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI State for Favorites
    val favorites: StateFlow<List<ApodEntity>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI State for current selected APOD (Detail view)
    private val _selectedApod = MutableStateFlow<ApodEntity?>(null)
    val selectedApod: StateFlow<ApodEntity?> = _selectedApod

    // UI State for Bulk Download
    val downloadStatus = bulkDownloadManager.downloadStatus

    // API Key management
    fun updateApiKey(newKey: String) {
        repository.apiKey = newKey
        // In a real app, save to SharedPreferences here
        val prefs = getApplication<Application>().getSharedPreferences("cosmic_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("api_key", newKey).apply()
    }

    fun getApiKey(): String {
        return repository.apiKey
    }

    // Initialize key
    init {
        val prefs = getApplication<Application>().getSharedPreferences("cosmic_prefs", Context.MODE_PRIVATE)
        val savedKey = prefs.getString("api_key", "DEMO_KEY") ?: "DEMO_KEY"
        repository.apiKey = savedKey
    }

    fun selectApod(apod: ApodEntity) {
        _selectedApod.value = apod
    }

    fun loadApodByDate(date: String) {
        viewModelScope.launch {
            val apod = repository.getApodForDate(date)
            _selectedApod.value = apod
        }
    }

    fun toggleFavorite(apod: ApodEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(apod.date, apod.isFavorite)
            // Update selected if needed
            if (_selectedApod.value?.date == apod.date) {
                _selectedApod.value = apod.copy(isFavorite = !apod.isFavorite)
            }
        }
    }

    fun setWallpaper(apod: ApodEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // Download image to cache first to share it with Intent
            try {
                val urlStr = apod.hdUrl ?: apod.url
                val file = File(getApplication<Application>().cacheDir, "wallpaper_temp.jpg")
                URL(urlStr).openStream().use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }

                // Launch Intent on Main Thread
                withContext(Dispatchers.Main) {
                    val uri = FileProvider.getUriForFile(
                        getApplication(),
                        "${getApplication<Application>().packageName}.provider",
                        file
                    )

                    val intent = Intent(Intent.ACTION_ATTACH_DATA).apply {
                        setDataAndType(uri, "image/*")
                        putExtra("mimeType", "image/*")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    val chooser = Intent.createChooser(intent, "Set Wallpaper")
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    getApplication<Application>().startActivity(chooser)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                     Toast.makeText(getApplication(), "Failed to prepare image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun startBulkDownload(year: Int, month: Int) {
        viewModelScope.launch {
            bulkDownloadManager.downloadMonth(year, month)
        }
    }

    fun scheduleUpdates(frequencyHours: Long, wifiOnly: Boolean) {
        WallpaperWorker.schedule(getApplication(), frequencyHours, wifiOnly)
    }

    fun cancelUpdates() {
        WallpaperWorker.cancel(getApplication())
    }
}

package com.example.cosmiccanvas.data.repository

import com.example.cosmiccanvas.data.local.ApodDao
import com.example.cosmiccanvas.data.local.ApodEntity
import com.example.cosmiccanvas.data.remote.ApodApiService
import com.example.cosmiccanvas.data.remote.ApodDto
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class ApodRepository(
    private val apiService: ApodApiService,
    private val apodDao: ApodDao,
    // Simple way to allow changing key at runtime for this project scope
    var apiKey: String = "DEMO_KEY"
) {

    fun getAllApods(): Flow<List<ApodEntity>> = apodDao.getAllApods()

    fun getFavorites(): Flow<List<ApodEntity>> = apodDao.getFavorites()

    suspend fun getApodForDate(date: String): ApodEntity? {
        val local = apodDao.getApodByDate(date)
        if (local != null) {
            return local
        }

        // Fetch from API
        try {
            val dto = apiService.getApod(apiKey, date)
            val entity = dto.toEntity()
            apodDao.insertApod(entity)
            return entity
        } catch (e: Exception) {
            // Log error or rethrow
            return null
        }
    }

    suspend fun fetchApodsForRange(startDate: String, endDate: String): List<ApodEntity> {
        try {
            val dtos = apiService.getApodRange(apiKey, startDate, endDate)
            val entities = dtos.map { it.toEntity() }
            // Insert all into DB
            entities.forEach { apodDao.insertApod(it) }
            return entities
        } catch (e: IOException) {
            // Network error
            throw e
        }
    }

    suspend fun toggleFavorite(date: String, currentStatus: Boolean) {
        apodDao.updateFavoriteStatus(date, !currentStatus)
    }

    private fun ApodDto.toEntity(): ApodEntity {
        return ApodEntity(
            date = this.date,
            title = this.title,
            explanation = this.explanation,
            mediaType = this.mediaType,
            url = this.url,
            hdUrl = this.hdUrl
        )
    }
}

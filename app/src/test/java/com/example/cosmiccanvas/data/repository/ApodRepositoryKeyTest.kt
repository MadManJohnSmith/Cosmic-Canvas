package com.example.cosmiccanvas.data.repository

import com.example.cosmiccanvas.data.local.ApodDao
import com.example.cosmiccanvas.data.remote.ApodApiService
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.flow.flowOf
import com.example.cosmiccanvas.data.local.ApodEntity
import com.example.cosmiccanvas.data.remote.ApodDto

class ApodRepositoryKeyTest {

    private val fakeDao = object : ApodDao {
        override fun getAllApods() = flowOf(emptyList<ApodEntity>())
        override fun getFavorites() = flowOf(emptyList<ApodEntity>())
        override suspend fun getApodByDate(date: String) = null
        override suspend fun insertApod(apod: ApodEntity) {}
        override suspend fun updateApod(apod: ApodEntity) {}
        override suspend fun updateFavoriteStatus(date: String, isFavorite: Boolean) {}
    }

    private val fakeApiService = object : ApodApiService {
        override suspend fun getApod(apiKey: String, date: String?): ApodDto {
            throw NotImplementedError()
        }
        override suspend fun getApodRange(apiKey: String, start: String, end: String): List<ApodDto> {
            throw NotImplementedError()
        }
    }

    @Test
    fun `Repository api key can be updated`() {
        val repo = ApodRepository(fakeApiService, fakeDao)
        assertEquals("DEMO_KEY", repo.apiKey)

        repo.apiKey = "NEW_KEY"
        assertEquals("NEW_KEY", repo.apiKey)
    }
}

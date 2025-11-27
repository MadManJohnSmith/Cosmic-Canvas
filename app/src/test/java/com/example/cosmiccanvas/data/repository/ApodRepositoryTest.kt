package com.example.cosmiccanvas.data.repository

import com.example.cosmiccanvas.data.local.ApodDao
import com.example.cosmiccanvas.data.local.ApodEntity
import com.example.cosmiccanvas.data.remote.ApodApiService
import com.example.cosmiccanvas.data.remote.ApodDto
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Collections

class ApodRepositoryTest {

    // Simple manual mock since we don't have Mockk/Mockito set up in build.gradle yet
    // I will add them if I need more complex tests, but manual mocks work for this.

    private val fakeDao = object : ApodDao {
        val db = mutableMapOf<String, ApodEntity>()
        override fun getAllApods() = flowOf(db.values.toList())
        override fun getFavorites() = flowOf(db.values.filter { it.isFavorite })
        override suspend fun getApodByDate(date: String) = db[date]
        override suspend fun insertApod(apod: ApodEntity) { db[apod.date] = apod }
        override suspend fun updateApod(apod: ApodEntity) { db[apod.date] = apod }
        override suspend fun updateFavoriteStatus(date: String, isFavorite: Boolean) {
            val item = db[date] ?: return
            db[date] = item.copy(isFavorite = isFavorite)
        }
    }

    private val fakeApiService = object : ApodApiService {
        override suspend fun getApod(apiKey: String, date: String?): ApodDto {
            return ApodDto(
                date = date ?: "2023-01-01",
                explanation = "Test explanation",
                hdUrl = "http://example.com/hd.jpg",
                mediaType = "image",
                serviceVersion = "v1",
                title = "Test Title",
                url = "http://example.com/image.jpg"
            )
        }

        override suspend fun getApodRange(
            apiKey: String,
            startDate: String,
            endDate: String
        ): List<ApodDto> {
            return listOf(
                 ApodDto(
                    date = startDate,
                    explanation = "Test explanation 1",
                    hdUrl = "http://example.com/hd1.jpg",
                    mediaType = "image",
                    serviceVersion = "v1",
                    title = "Test Title 1",
                    url = "http://example.com/image1.jpg"
                )
            )
        }
    }

    private val repository = ApodRepository(fakeApiService, fakeDao)

    @Test
    fun `getApodForDate returns local data if available`() = runBlocking {
        val date = "2023-10-27"
        val cachedEntity = ApodEntity(date, "Cached Title", "Desc", "image", "url", "hdurl")
        fakeDao.insertApod(cachedEntity)

        val result = repository.getApodForDate(date)
        assertEquals("Cached Title", result?.title)
    }

    @Test
    fun `getApodForDate fetches from API if local missing`() = runBlocking {
        val date = "2023-10-28"
        val result = repository.getApodForDate(date)

        assertEquals("Test Title", result?.title)
        assertEquals(date, fakeDao.getApodByDate(date)?.date)
    }

    @Test
    fun `toggleFavorite updates database`() = runBlocking {
        val date = "2023-10-29"
        val entity = ApodEntity(date, "Title", "Desc", "image", "url", "hdurl", isFavorite = false)
        fakeDao.insertApod(entity)

        repository.toggleFavorite(date, false)

        assertEquals(true, fakeDao.getApodByDate(date)?.isFavorite)
    }
}

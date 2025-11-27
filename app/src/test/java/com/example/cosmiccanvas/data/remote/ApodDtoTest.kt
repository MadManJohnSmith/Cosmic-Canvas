package com.example.cosmiccanvas.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class ApodDtoTest {

    @Test
    fun `ApodDto mapping is correct`() {
        val dto = ApodDto(
            date = "2023-11-01",
            explanation = "A great photo",
            hdUrl = "http://hd.url",
            mediaType = "image",
            serviceVersion = "v1",
            title = "Mars",
            url = "http://sd.url"
        )

        assertEquals("2023-11-01", dto.date)
        assertEquals("Mars", dto.title)
        assertEquals("image", dto.mediaType)
    }
}

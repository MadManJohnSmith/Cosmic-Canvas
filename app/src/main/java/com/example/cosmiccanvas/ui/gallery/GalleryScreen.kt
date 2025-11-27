package com.example.cosmiccanvas.ui.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cosmiccanvas.controller.ApodController

@Composable
fun GalleryScreen(
    controller: ApodController,
    onImageSelected: () -> Unit
) {
    val apods by controller.allApods.collectAsState()

    Scaffold(
        topBar = {
            // Minimal header if needed
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 128.dp),
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            // Filter out videos visually in gallery if they snuck in
            items(apods.filter { it.mediaType == "image" }) { apod ->
                GalleryItem(
                    imageUrl = apod.url,
                    title = apod.title,
                    onClick = {
                        controller.selectApod(apod)
                        onImageSelected()
                    }
                )
            }
        }
    }
}

@Composable
fun GalleryItem(
    imageUrl: String,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(4.dp)
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Optional: Title overlay
        }
    }
}

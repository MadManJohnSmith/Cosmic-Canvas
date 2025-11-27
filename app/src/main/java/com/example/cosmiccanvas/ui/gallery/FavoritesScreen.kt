package com.example.cosmiccanvas.ui.gallery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cosmiccanvas.controller.ApodController

@Composable
fun FavoritesScreen(
    controller: ApodController,
    onImageSelected: () -> Unit
) {
    val favorites by controller.favorites.collectAsState()

    Scaffold(
        topBar = {
            // Minimal header
        }
    ) { padding ->
        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No favorites yet.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 128.dp),
                contentPadding = PaddingValues(4.dp),
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                items(favorites) { apod ->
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
}

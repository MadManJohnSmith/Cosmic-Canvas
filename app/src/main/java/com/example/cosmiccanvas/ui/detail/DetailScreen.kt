package com.example.cosmiccanvas.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cosmiccanvas.controller.ApodController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    controller: ApodController,
    onBack: () -> Unit
) {
    val apod by controller.selectedApod.collectAsState()

    if (apod == null) {
        // Handle null case
        return
    }

    val item = apod!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.title, maxLines = 1) },
                navigationIcon = {
                     // Back button logic typically handled by NavController, but adding placeholder
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { controller.toggleFavorite(item) }) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite"
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            AsyncImage(
                model = item.hdUrl ?: item.url,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                contentScale = ContentScale.FillWidth
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.explanation,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { controller.setWallpaper(item) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Set as Wallpaper")
                }
            }
        }
    }
}

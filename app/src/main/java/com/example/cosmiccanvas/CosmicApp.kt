package com.example.cosmiccanvas

import android.app.Application

class CosmicApp : Application() {
    // Manual DI Container
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

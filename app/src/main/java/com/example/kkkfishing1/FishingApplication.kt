package com.example.kkkfishing1

import android.app.Application
import com.example.kkkfishing1.di.AppContainer
import com.example.kkkfishing1.di.DefaultAppContainer

class FishingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        container.applyColdStartSessionPolicy()
    }
}

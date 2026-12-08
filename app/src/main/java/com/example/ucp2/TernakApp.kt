package com.example.ucp2

import android.app.Application
import com.example.ucp2.di.AppContainer

/** Application class: tempat AppContainer hidup selama aplikasi berjalan. */
class TernakApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

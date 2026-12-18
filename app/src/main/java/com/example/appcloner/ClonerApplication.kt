package com.example.appcloner

import android.app.Application
import com.example.appcloner.di.AppModule

class ClonerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
    }
}

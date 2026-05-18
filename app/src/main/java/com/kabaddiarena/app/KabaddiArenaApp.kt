package com.kabaddiarena.app

import android.app.Application
import com.kabaddiarena.app.data.AppDatabase
import com.kabaddiarena.app.data.KabaddiRepository

class KabaddiArenaApp : Application() {
    val repository: KabaddiRepository by lazy {
        KabaddiRepository(AppDatabase.getDatabase(this).kabaddiDao())
    }
}

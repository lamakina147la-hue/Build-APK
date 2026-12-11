package com.example.iptvplayer

import android.app.Application
import androidx.room.Room
import com.example.iptvplayer.data.AppDb
import com.example.iptvplayer.data.PlaylistRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class App : Application() {
    val repo: PlaylistRepository by lazy {
        val db = Room.databaseBuilder(this, AppDb::class.java, "iptv.db").build()
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
        PlaylistRepository(db.dao(), client, contentResolver)
    }
}

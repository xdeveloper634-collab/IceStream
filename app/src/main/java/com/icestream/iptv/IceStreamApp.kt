package com.icestream.iptv

import android.app.Application
import com.icestream.iptv.data.FavoritesStore

class IceStreamApp : Application() {

    lateinit var favoritesStore: FavoritesStore
        private set

    override fun onCreate() {
        super.onCreate()
        favoritesStore = FavoritesStore(this)
    }
}

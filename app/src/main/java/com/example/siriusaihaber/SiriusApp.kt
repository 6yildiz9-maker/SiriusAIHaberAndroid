package com.example.siriusaihaber

import android.app.Application
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SiriusApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        val backgroundScope = CoroutineScope(Dispatchers.IO)
        backgroundScope.launch {
            MobileAds.initialize(this@SiriusApp) {}
        }
    }
}
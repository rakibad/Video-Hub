package com.example.ads

import android.app.Activity
import android.util.Log

// Abstracted AdManager so the user can plug in Monetag, Start.io or others without changing the UI code
object AdManager {

    var adsEnabled: Boolean = true

    fun init(activity: Activity) {
        // e.g. StartAppSDK.init(activity, "Your App ID", false)
        Log.d("AdManager", "Ad SDK Initialized")
    }

    fun showVideoAd(activity: Activity, onAdClosed: () -> Unit) {
        if (!adsEnabled) {
            onAdClosed()
            return
        }
        
        // Placeholder simulation of showing a full screen video/interstitial ad
        // In real app: StartAppAd.showAd(activity, object : AdDisplayListener { ... })
        Log.d("AdManager", "Showing Video/Interstitial Ad")
        
        // Simulating the ad closing immediately for development
        // Replace this with real ad callback
        onAdClosed()
    }
    
    fun showInterstitialOnBack(activity: Activity) {
        if (!adsEnabled) return
        
        // In real app: StartAppAd.onBackPressed(activity) or similar
        Log.d("AdManager", "Showing Ad on Back pressed")
    }
}

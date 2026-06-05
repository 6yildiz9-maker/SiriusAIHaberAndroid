package com.example.siriusaihaber.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.siriusaihaber.R
import com.example.siriusaihaber.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdUnits {
    val BOTTOM_BANNER: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/6300978111"
        } else {
            "ca-app-pub-3710029547742219/5778644747"
        }

    val CONTENT_NATIVE: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/2247696110"
        } else {
            "ca-app-pub-3710029547742219/3859058419"
        }

    val SUPPORT_REWARDED: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/5224354917"
        } else {
            "ca-app-pub-3710029547742219/6793482557"
        }
}

private object NativeAdSlotCache {
    private const val MAX_CACHED_NATIVE_ADS = 6
    private val ads = mutableStateMapOf<String, NativeAd>()
    private val accessOrder = mutableStateListOf<String>()
    private val loadingSlots = mutableSetOf<String>()

    fun get(slotKey: String): NativeAd? {
        val ad = ads[slotKey]
        if (ad != null) touch(slotKey)
        return ad
    }

    fun load(
        context: Context,
        slotKey: String,
        adUnitId: String
    ) {
        if (ads[slotKey] != null || slotKey in loadingSlots) return
        loadingSlots.add(slotKey)

        val loader = AdLoader.Builder(context.applicationContext, adUnitId)
            .forNativeAd { ad ->
                ads[slotKey]?.destroy()
                ads[slotKey] = ad
                touch(slotKey)
                trimToMemoryBudget()
                loadingSlots.remove(slotKey)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingSlots.remove(slotKey)
                }
            })
            .build()

        loader.loadAd(AdRequest.Builder().build())
    }

    fun clear(slotPrefix: String? = null) {
        val keys = ads.keys
            .filter { key -> slotPrefix == null || key.startsWith(slotPrefix) }
        keys.forEach { key ->
            ads.remove(key)?.destroy()
            accessOrder.remove(key)
        }
    }

    private fun touch(slotKey: String) {
        accessOrder.remove(slotKey)
        accessOrder.add(slotKey)
    }

    private fun trimToMemoryBudget() {
        while (ads.size > MAX_CACHED_NATIVE_ADS && accessOrder.isNotEmpty()) {
            val oldestKey = accessOrder.removeAt(0)
            ads.remove(oldestKey)?.destroy()
        }
    }
}

@Composable
fun AdMobBanner(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoaded by remember(adUnitId) { mutableStateOf(false) }
    val adView = remember(adUnitId) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            this.adUnitId = adUnitId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    isLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoaded = false
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    AndroidView(
        factory = { adView },
        modifier = modifier
            .fillMaxWidth()
            .height(if (isLoaded) 50.dp else 0.dp)
    )
}

@Composable
fun AdMobNativeAd(
    adUnitId: String,
    slotKey: String,
    modifier: Modifier = Modifier,
    fallbackText: String? = null
) {
    val context = LocalContext.current
    val nativeAd = NativeAdSlotCache.get(slotKey)

    DisposableEffect(adUnitId, slotKey) {
        NativeAdSlotCache.load(context, slotKey, adUnitId)
        onDispose {}
    }

    val ad = nativeAd
    if (ad != null) {
        AndroidView(
            factory = { ctx ->
                val view = LayoutInflater.from(ctx)
                    .inflate(R.layout.native_ad_layout, null) as NativeAdView
                view.populate(ad)
                view
            },
            update = { it.populate(ad) },
            modifier = modifier.fillMaxWidth()
        )
    } else if (!fallbackText.isNullOrBlank()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Text(
                text = fallbackText,
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SupportAdButton(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Reklam İzleyerek Destek Ver") }

    fun loadAd() {
        if (isLoading || rewardedAd != null) return
        isLoading = true
        statusText = "Destek reklamı hazırlanıyor"
        RewardedAd.load(
            context,
            AdUnits.SUPPORT_REWARDED,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isLoading = false
                    statusText = "Reklam şu anda hazır değil"
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoading = false
                    statusText = "Reklam İzleyerek Destek Ver"
                }
            }
        )
    }

    DisposableEffect(Unit) {
        loadAd()
        onDispose {
            rewardedAd = null
        }
    }

    OutlinedButton(
        onClick = {
            val activity = context.findActivity()
            val ad = rewardedAd
            if (activity == null) {
                Toast.makeText(context, "Reklam şu anda gösterilemiyor", Toast.LENGTH_SHORT).show()
                return@OutlinedButton
            }
            if (ad != null) {
                ad.show(activity) {
                    Toast.makeText(context, "Desteğin için teşekkürler", Toast.LENGTH_SHORT).show()
                    rewardedAd = null
                    loadAd()
                }
                return@OutlinedButton
            }

            if (!isLoading) {
                loadAd()
            }
            Toast.makeText(context, statusText, Toast.LENGTH_SHORT).show()
        },
        modifier = modifier,
        enabled = !isLoading,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(statusText)
    }
}

private fun NativeAdView.populate(nativeAd: NativeAd) {
    val headlineView = findViewById<TextView>(R.id.ad_headline)
    val bodyView = findViewById<TextView>(R.id.ad_body)
    val callToActionView = findViewById<Button>(R.id.ad_call_to_action)

    headlineView.text = nativeAd.headline
    bodyView.text = nativeAd.body.orEmpty()
    bodyView.visibility = if (nativeAd.body.isNullOrBlank()) View.GONE else View.VISIBLE
    callToActionView.text = nativeAd.callToAction.orEmpty()
    callToActionView.visibility = if (nativeAd.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE

    this.headlineView = headlineView
    this.bodyView = bodyView
    this.callToActionView = callToActionView
    setNativeAd(nativeAd)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

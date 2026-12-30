package com.pantrypal.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages AdMob advertisements for the free tier.
 *
 * Ad Types:
 * - Banner ads: shown on home and results screens
 * - Rewarded video: watch to unlock "Chef's Special" recipes
 *
 * Uses test ad unit IDs. Replace with real IDs for production.
 */
class AdManager(private val context: Context) {

    companion object {
        // Test ad unit IDs (replace with real IDs in production)
        const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }

    private var rewardedAd: RewardedAd? = null

    private val _isRewardedAdLoaded = MutableStateFlow(false)
    val isRewardedAdLoaded: StateFlow<Boolean> = _isRewardedAdLoaded.asStateFlow()

    /**
     * Initializes the Mobile Ads SDK.
     * Call once from Application.onCreate().
     */
    fun initialize() {
        MobileAds.initialize(context) {}
        loadRewardedAd()
    }

    /**
     * Loads a rewarded ad for the Chef's Special feature.
     */
    fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            REWARDED_AD_UNIT_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _isRewardedAdLoaded.value = true
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    rewardedAd = null
                    _isRewardedAdLoaded.value = false
                }
            }
        )
    }

    /**
     * Shows the rewarded ad. Calls [onRewarded] when the user earns the reward.
     *
     * @param activity The activity context
     * @param onRewarded Callback when user earns the reward
     * @param onDismissed Callback when ad is dismissed (with or without reward)
     */
    fun showRewardedAd(
        activity: Activity,
        onRewarded: () -> Unit,
        onDismissed: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad != null) {
            ad.show(activity) { rewardItem ->
                onRewarded()
            }
            // Pre-load next rewarded ad
            rewardedAd = null
            _isRewardedAdLoaded.value = false
            loadRewardedAd()
        }
    }
}

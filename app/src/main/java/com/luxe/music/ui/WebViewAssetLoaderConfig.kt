package com.luxe.music.ui

import android.content.Context
import androidx.webkit.WebViewAssetLoader
import com.luxe.music.util.Logger

object WebViewAssetLoaderConfig {

    fun create(context: Context): WebViewAssetLoader {
        return WebViewAssetLoader.Builder()
            .setDomain("luxe.local")
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .addPathHandler("/res/", WebViewAssetLoader.ResourcesPathHandler(context))
            .build()
    }

    fun createWithCustomHandler(
        context: Context,
        customHandler: WebViewAssetLoader.PathHandler
    ): WebViewAssetLoader {
        return WebViewAssetLoader.Builder()
            .setDomain("luxe.local")
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .addPathHandler("/res/", WebViewAssetLoader.ResourcesPathHandler(context))
            .addPathHandler("/api/", customHandler)
            .build()
    }
}
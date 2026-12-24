package com.luxe.music.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.WebChromeClient
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewAssetLoader
import com.luxe.music.R
import com.luxe.music.player.LuxeMediaController
import com.luxe.music.ui.theme.ThemeManager
import com.luxe.music.util.CoroutineScopes
import com.luxe.music.util.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var mediaController: LuxeMediaController

    @Inject
    lateinit var themeManager: ThemeManager

    @Inject
    lateinit var settingsDataStore: com.luxe.music.data.settings.SettingsDataStore

    private lateinit var webView: WebView
    private lateinit var webViewAssetLoader: WebViewAssetLoader
    private var nativeFolderUri: Uri? = null
    private var hasWritePermission = false

    // Activity Result Launchers
    private val pickFolderLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let { handleFolderSelected(it) }
    }

    private val requestWritePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let { handleWritePermissionResult(it) }
    }

    private val requestAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        webView.evaluateJavascript("window.LUXEAndroid && window.LUXEAndroid.onAudioPermission($isGranted);", null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply theme after super.onCreate so themeManager is initialized
        themeManager.applyTheme(this)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        setupWebView()
        setupBackPress()
        setupIntentHandlers()

        // Restore folder permission
        restoreFolderPermission()

        // Initialize visualizer connection
        // setupVisualizerBridge()
    }

    private fun enableEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    @SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface")
    private fun setupWebView() {
        // Use the configured loader with domain "luxe.local" so requests to
        // luxe.local/assets/... are intercepted and served from assets.
        webViewAssetLoader = WebViewAssetLoaderConfig.create(this)

        val settings = webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            allowContentAccess = true
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            textZoom = 100
            loadWithOverviewMode = false
            useWideViewPort = false
            cacheMode = WebSettings.LOAD_DEFAULT
            databasePath = cacheDir.absolutePath
        }

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, url: String?): WebResourceResponse? {
                return webViewAssetLoader.shouldInterceptRequest(Uri.parse(url ?: "")) ?:
                    super.shouldInterceptRequest(view, url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectJavaScriptBridge()
                notifyPageReady()
            }

            override fun onReceivedError(view: WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
                super.onReceivedError(view, request, error)
                Logger.e("WebView error: ${error?.description}")
            }
        }

        webView.addJavascriptInterface(JavaScriptBridge(this, mediaController, lifecycleScope), "LUXEAndroid")
        val html = assets.open("index.html").bufferedReader().use { it.readText() }
        webView.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
    }

    private fun injectJavaScriptBridge() {
        // Signal to bridge.js (which loaded before onPageFinished) that the
        // native LUXEAndroid interface is now available. bridge.js listens for
        // luxe:native-ready and re-checks window.LUXEAndroid.pickMusicFolder.
        val script = """
            (function() {
                window.dispatchEvent(new Event('luxe:native-ready'));
            })();
        """
        webView.evaluateJavascript(script, null)
    }

    private fun notifyPageReady() {
        // Send initial state to WebView
        lifecycleScope.launch {
            mediaController.playbackState.collect { state ->
                sendPlaybackStateToWeb(state)
            }
        }
    }

    private fun sendPlaybackStateToWeb(state: com.luxe.music.data.model.PlaybackState) {
        val script = "window.LuxeAndroidNativeState && window.LuxeAndroidNativeState(${state.toJson()});"
        webView.evaluateJavascript(script, null)
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val handled = webView.evaluateJavascript(
                    "(function(){try{return !!(window.LuxeBack&&window.LuxeBack());}catch(e){return false;}})()",
                    null
                )
                // WebView.evaluateJavascript is async, so we need a different approach
                // Use runJavaScript and handle in JavaScript
                webView.evaluateJavascript("window.LuxeBack ? window.LuxeBack() : false") { result ->
                    if (result != "true") {
                        moveTaskToBack(true)
                    }
                }
            }
        })
    }

    private fun setupIntentHandlers() {
        intent?.let { handleIntent(it) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        when (intent.action) {
            Intent.ACTION_VIEW -> {
                intent.data?.let { uri ->
                    if ("luxe.local".equals(uri.host, ignoreCase = true)) {
                        // Deep link handling
                    }
                }
            }
            "android.media.action.MEDIA_PLAY_FROM_SEARCH" -> {
                // Voice command play
            }
        }
    }

    private fun restoreFolderPermission() {
        lifecycleScope.launch {
            val uriStr = try { settingsDataStore.get(com.luxe.music.data.settings.SettingsKeys.LAST_FOLDER_URI, "") } catch (e: Exception) { "" }
            if (uriStr.isBlank()) return@launch
            val uri = Uri.parse(uriStr)
            // ensure persistable permission still granted
            val persisted = contentResolver.persistedUriPermissions.any { it.uri.toString() == uri.toString() && it.isReadPermission }
            if (!persisted) return@launch
            nativeFolderUri = uri
            hasWritePermission = contentResolver.persistedUriPermissions.any { it.uri.toString() == uri.toString() && it.isWritePermission }
            // notify WebView after page load; store for later
            webView.post {
                webView.evaluateJavascript("window.LUXEAndroid && window.LUXEAndroid.onFolderSelected('${uri.toString()}');", null)
            }
        }
    }

    private fun handleFolderSelected(uri: Uri) {
        val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
            Intent.FLAG_GRANT_PREFIX_URI_PERMISSION

        try {
            contentResolver.takePersistableUriPermission(uri, takeFlags)
            nativeFolderUri = uri
            hasWritePermission = checkWritePermission(uri)

            // Notify WebView
            val script = "window.LUXEAndroid && window.LUXEAndroid.onFolderSelected('${uri.toString()}');"
            webView.evaluateJavascript(script, null)

            // Save to DataStore
            lifecycleScope.launch {
                try {
                    settingsDataStore.update { prefs -> prefs[com.luxe.music.data.settings.SettingsKeys.LAST_FOLDER_URI] = uri.toString() }
                } catch (e: Exception) { Logger.w("Failed to save folder uri", e) }
            }
        } catch (e: SecurityException) {
            Logger.w("Failed to persist folder permission", e)
        }
    }

    private fun checkWritePermission(uri: Uri): Boolean {
        val permissions = contentResolver.persistedUriPermissions
        return permissions.any { it.uri.toString() == uri.toString() && it.isWritePermission }
    }

    private fun handleWritePermissionResult(uri: Uri) {
        val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION

        try {
            contentResolver.takePersistableUriPermission(uri, takeFlags)
            hasWritePermission = checkWritePermission(uri)
        } catch (e: Exception) {
            Logger.w("Failed to get write permission", e)
        }
    }

    fun requestFolderPick() {
        pickFolderLauncher.launch(null)
    }

    fun rescanFolder() {
        nativeFolderUri?.let { handleFolderSelected(it) }
    }

    fun forgetFolder() {
        nativeFolderUri?.let { uri ->
            try {
                contentResolver.releasePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                nativeFolderUri = null
                hasWritePermission = false
                lifecycleScope.launch { try { settingsDataStore.update { it.remove(com.luxe.music.data.settings.SettingsKeys.LAST_FOLDER_URI) } } catch (e: Exception) { } }
                webView.evaluateJavascript("window.LUXEAndroid && window.LUXEAndroid.onFolderCleared();", null)
            } catch (e: Exception) {
                Logger.e("Failed to forget folder", e)
            }
        }
    }

    fun requestWritePermission() {
        nativeFolderUri?.let { uri ->
            requestWritePermissionLauncher.launch(uri)
        }
    }

    fun requestAudioPermission() {
        requestAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    fun keepScreenOn(enabled: Boolean) {
        runOnUiThread {
            if (enabled) {
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    fun setScreenBrightness(value: Double) {
        runOnUiThread {
            val params = window.attributes
            params.screenBrightness = value.toFloat().coerceIn(0.01f, 1f)
            window.attributes = params
        }
    }

    fun getScreenBrightness(): Float {
        val brightness = window.attributes.screenBrightness
        return if (brightness < 0) 0.5f else brightness
    }

    fun hasWritePermission(): Boolean = hasWritePermission

    fun getNativeFolderUri(): Uri? = nativeFolderUri

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Handle audio permission for visualizer
    }
}
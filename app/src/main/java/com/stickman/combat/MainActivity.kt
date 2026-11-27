package com.stickman.combat

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.WebViewAssetLoader

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private var pendingTestNotificationAfterGrant = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingTestNotificationAfterGrant) {
            NotificationHelper.showNotification(
                context = this,
                title = "Alerts Enabled · 1.5X Boosters Ready!",
                body = "You'll get notified about 1.5X Daily Coins, Rank Promotions, and Mystery Crates.",
                channelType = NotificationHelper.CHANNEL_DAILY_REWARDS
            )
            NotificationHelper.scheduleDailyReminder(this, true)
        }
        pendingTestNotificationAfterGrant = false
        notifyWebPermissionResult(granted)
    }

    private fun notifyWebPermissionResult(granted: Boolean) {
        if (!::webView.isInitialized) return
        webView.post {
            webView.evaluateJavascript(
                "window.__onAndroidNotificationPermissionResult && window.__onAndroidNotificationPermissionResult($granted);",
                null
            )
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.ensureChannels(this)
        enableImmersiveMode()

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#050508"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = true
                allowContentAccess = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
            }

            addJavascriptInterface(AndroidNotificationsBridge(), "AndroidNotifications")

            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this@MainActivity))
                .build()

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    super.onReceivedError(view, request, error)
                    Log.e("StickmanCombat", "WebView error: ${error.description}")
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                    Log.d(
                        "StickmanCombatJS",
                        "${consoleMessage.message()} -- line ${consoleMessage.lineNumber()} of ${consoleMessage.sourceId()}"
                    )
                    return true
                }
            }
        }

        setContentView(webView)
        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private inner class AndroidNotificationsBridge {
        @JavascriptInterface
        fun isAndroidApp(): Boolean = true

        @JavascriptInterface
        fun hasPermission(): Boolean = NotificationHelper.hasPermission(this@MainActivity)

        @JavascriptInterface
        fun requestPermission(sendWelcomeIfGranted: Boolean) {
            runOnUiThread {
                if (NotificationHelper.hasPermission(this@MainActivity)) {
                    if (sendWelcomeIfGranted) {
                        NotificationHelper.showNotification(
                            context = this@MainActivity,
                            title = "Alerts Active · 1.5X Daily Boosters",
                            body = "Daily booster & arena milestone notifications are turned on!",
                            channelType = NotificationHelper.CHANNEL_DAILY_REWARDS
                        )
                    }
                    notifyWebPermissionResult(true)
                    return@runOnUiThread
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pendingTestNotificationAfterGrant = sendWelcomeIfGranted
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notifyWebPermissionResult(true)
                }
            }
        }

        @JavascriptInterface
        fun showNotification(title: String, body: String, channelType: String) {
            runOnUiThread {
                NotificationHelper.showNotification(
                    context = this@MainActivity,
                    title = title,
                    body = body,
                    channelType = channelType
                )
            }
        }

        @JavascriptInterface
        fun scheduleDailyReminder(enabled: Boolean, title: String, body: String) {
            runOnUiThread {
                NotificationHelper.scheduleDailyReminder(
                    context = this@MainActivity,
                    enabled = enabled,
                    title = title,
                    body = body
                )
            }
        }
    }

    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableImmersiveMode()
        }
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        webView.destroy()
    }
}

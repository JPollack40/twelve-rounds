package com.serena.twelverounds

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.window.OnBackInvokedDispatcher
import java.io.File

/**
 * The whole app: a full-screen WebView showing the game's PWA build, which is packed into the APK
 * (assets/game/, copied from ../docs at build time).
 *
 * The page is served from https://appassets.androidplatform.net/game/ (a host Android reserves for
 * exactly this), so it gets a normal https origin: saves in localStorage stay put across updates.
 */
class MainActivity : Activity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        if (Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        web = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#0d0f1d"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            addJavascriptInterface(Bridge(), "TRApp")
            webViewClient = GameClient()
        }
        setContentView(web)
        hideSystemBars()

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(START)
        }

        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { back() }
        }
    }

    @Deprecated("Android 12 and older")
    override fun onBackPressed() = back()

    /** Back closes an open dialog in the game; otherwise the game goes to the background (it saves as you play). */
    private fun back() {
        web.evaluateJavascript("window.TRAppBack?TRAppBack():false") { handled ->
            if (handled != "true") moveTaskToBack(true)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        web.onResume()
    }

    override fun onPause() {
        web.onPause()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            // Android 15+ (targetSdk 35+) is always edge to edge.
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT < 35) window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.hide(WindowInsets.Type.systemBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    /** Serves the game from assets/game/; everything else (web fonts) goes to the network as usual. */
    private inner class GameClient : WebViewClient() {
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            val url = request.url
            if (url.host != HOST) return null
            val path = url.path.orEmpty().removePrefix("/")
            if (!path.startsWith("game/") || path.contains("..")) return notFound()
            return try {
                WebResourceResponse(mimeOf(path), if (path.endsWith(".html")) "utf-8" else null, assets.open(path))
            } catch (e: Exception) {
                notFound()
            }
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            if (request.url.host == HOST) return false
            // Any outside link opens in the browser, never inside the game.
            try { startActivity(Intent(Intent.ACTION_VIEW, request.url)) } catch (e: Exception) {}
            return true
        }

        private fun notFound() = WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), "".byteInputStream())

        private fun mimeOf(path: String) = when (path.substringAfterLast('.')) {
            "html" -> "text/html"
            "png" -> "image/png"
            "json" -> "application/json"
            "js" -> "text/javascript"
            else -> "application/octet-stream"
        }
    }

    /** window.TRApp in the page. See src/js/72-android.js. Called on a WebView background thread. */
    private inner class Bridge {
        /**
         * A save code waiting to be moved into the app, or "". Put it there with adb (see android/README.md):
         * /sdcard/Android/data/com.serena.twelverounds/files/import.txt
         */
        @JavascriptInterface
        fun takeImport(): String = try {
            importFile()?.takeIf { it.isFile }?.readText().orEmpty()
        } catch (e: Exception) {
            ""
        }

        /** The game has used the waiting code (or found it invalid): remove it so it's imported only once. */
        @JavascriptInterface
        fun importDone() {
            try { importFile()?.delete() } catch (e: Exception) {}
        }

        @JavascriptInterface
        fun copy(text: String) {
            runOnUiThread {
                (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager)
                    .setPrimaryClip(ClipData.newPlainText("Twelve Rounds", text))
            }
        }

        /** Keeps the screen on during a fight (the game's wake lock). */
        @JavascriptInterface
        fun keepAwake(on: Boolean) {
            runOnUiThread {
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        private fun importFile(): File? = getExternalFilesDir(null)?.let { File(it, "import.txt") }
    }

    private companion object {
        const val HOST = "appassets.androidplatform.net"
        val START: String = Uri.parse("https://$HOST/game/index.html").toString()
    }
}

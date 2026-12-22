package com.sayon.vehiclemonitor

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    private val deviceUrl = "https://raspberrypi.tailc34c91.ts.net/"
    private val navy = Color.rgb(16, 24, 39)
    private val panel = Color.rgb(30, 41, 59)
    private val green = Color.rgb(34, 197, 94)
    private lateinit var root: FrameLayout
    private var webView: WebView? = null
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        showHome()
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun button(text: String, color: Int, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 16f
            isAllCaps = false
            setBackgroundColor(color)
            setOnClickListener { onClick() }
        }
    }

    private fun showHome() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
        root = FrameLayout(this).apply { setBackgroundColor(navy) }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
        }

        val icon = label("🚘", 58f, Color.WHITE)
        content.addView(icon, LinearLayout.LayoutParams(-1, 100))
        content.addView(label("VEHICLE MONITOR", 25f, Color.WHITE, true),
            LinearLayout.LayoutParams(-1, 54))
        content.addView(label("GPS TRACKING & CAMERA MONITORING", 11f,
            Color.rgb(148, 163, 184)), LinearLayout.LayoutParams(-1, 34))

        val status = TextView(this).apply {
            text = "●  DISCONNECTED"
            textSize = 13f
            setTextColor(Color.rgb(203, 213, 225))
            gravity = Gravity.CENTER
            setBackgroundColor(panel)
            setPadding(18, 16, 18, 16)
        }
        val statusParams = LinearLayout.LayoutParams(-1, 54).apply {
            topMargin = 34
            bottomMargin = 28
        }
        content.addView(status, statusParams)

        val connect = button("CONNECT", green) { showMonitor() }
        content.addView(connect, LinearLayout.LayoutParams(-1, 62))
        content.addView(label("Connect to your Raspberry Pi device", 12f,
            Color.rgb(148, 163, 184)), LinearLayout.LayoutParams(-1, 54))

        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showMonitor() {
        root = FrameLayout(this).apply { setBackgroundColor(navy) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
            setBackgroundColor(navy)
        }
        val title = TextView(this).apply {
            text = "VEHICLE MONITOR"
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        header.addView(title, LinearLayout.LayoutParams(0, 52, 1f))
        header.addView(button("DISCONNECT", Color.rgb(220, 38, 38)) { showHome() },
            LinearLayout.LayoutParams(-2, 48))
        page.addView(header)

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.VISIBLE
        }
        page.addView(progress, LinearLayout.LayoutParams(-1, 4))

        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.setBackgroundColor(Color.WHITE)
        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                progress.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                progress.visibility = View.GONE
            }
            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    progress.visibility = View.GONE
                    view?.loadData(
                        "<html><body style='font-family:sans-serif;padding:28px;color:#111'>" +
                        "<h2>Could not connect</h2><p>Check your internet connection and make sure " +
                        "your Android phone is connected to the same Tailscale network as the " +
                        "Raspberry Pi. Then press CONNECT again.</p></body></html>",
                        "text/html", "UTF-8"
                    )
                }
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (fullscreenView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                fullscreenView = view
                fullscreenCallback = callback
                root.addView(view, FrameLayout.LayoutParams(-1, -1))
                page.visibility = View.GONE
            }
            override fun onHideCustomView() {
                fullscreenView?.let { root.removeView(it) }
                fullscreenView = null
                fullscreenCallback?.onCustomViewHidden()
                fullscreenCallback = null
                page.visibility = View.VISIBLE
            }
        }
        page.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(page, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        webView = web
        web.loadUrl(deviceUrl)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (fullscreenView != null) {
            webView?.evaluateJavascript("document.exitFullscreen && document.exitFullscreen()", null)
            return
        }
        if (webView != null) {
            showHome()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView?.destroy()
        super.onDestroy()
    }
}

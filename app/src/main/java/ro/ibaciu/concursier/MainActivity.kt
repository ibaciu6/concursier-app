package ro.ibaciu.concursier

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import java.io.ByteArrayInputStream

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    // Apply the altele filter once, on a plain app start only:
    // deep links keep their exact page, and the user can change
    // the filter afterwards without it being forced back.
    private var pendingDefaultFilter = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        assets.open("blocked_domains.txt").use { AdBlocker.load(it) }

        val root = FrameLayout(this)
        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = true
                // Multiple windows ON only so onCreateWindow can route
                // target=_blank organizer links to the browser instead
                // of dropping them / showing a white page.
                setSupportMultipleWindows(true)
                javaScriptCanOpenWindowsAutomatically = true
                userAgentString = userAgentString.replace("; wv", "")
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView, request: WebResourceRequest
                ): WebResourceResponse? {
                    val host = request.url.host
                    return if (AdBlocker.isBlocked(host)) {
                        WebResourceResponse(
                            "text/plain", "utf-8", ByteArrayInputStream(ByteArray(0))
                        )
                    } else null
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView, request: WebResourceRequest
                ): Boolean {
                    val url = request.url
                    if (!NavPolicy.openExternal(
                            url.scheme, url.host, request.isForMainFrame
                        )
                    ) return false // concursier.ro: stay in-app, adblock applies
                    // Organizer/entry page: browser, where cookies,
                    // popups and Gleam/affiliate hosts work. If no
                    // browser handles it, fall back to loading in-app.
                    return runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, url))
                        true
                    }.getOrDefault(false)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript(AdBlocker.cosmeticJs, null)
                    if (pendingDefaultFilter &&
                        NavPolicy.isFreeContestsPage(url)
                    ) {
                        pendingDefaultFilter = false
                        view.evaluateJavascript(NavPolicy.defaultFilterJs, null)
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onCreateWindow(
                    view: WebView, isDialog: Boolean,
                    isUserGesture: Boolean, resultMsg: android.os.Message
                ): Boolean {
                    // target=_blank / window.open: capture the URL in a
                    // throwaway WebView, then route it like a normal
                    // navigation (external -> browser, internal -> here).
                    val popup = WebView(view.context)
                    popup.webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            v: WebView, request: WebResourceRequest
                        ): Boolean {
                            val url = request.url
                            if (NavPolicy.openExternal(
                                    url.scheme, url.host, isMainFrame = true
                                )
                            ) {
                                runCatching {
                                    startActivity(Intent(Intent.ACTION_VIEW, url))
                                }.onFailure { webView.loadUrl(url.toString()) }
                            } else {
                                webView.loadUrl(url.toString())
                            }
                            popup.destroy()
                            return true
                        }
                    }
                    val transport = resultMsg.obj as WebView.WebViewTransport
                    transport.webView = popup
                    resultMsg.sendToTarget()
                    return true
                }

                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progressBar.progress = newProgress
                    progressBar.visibility =
                        if (newProgress in 1..99) android.view.View.VISIBLE
                        else android.view.View.GONE
                }

                override fun onShowFileChooser(
                    view: WebView,
                    callback: ValueCallback<Array<Uri>>,
                    params: FileChooserParams
                ): Boolean {
                    fileCallback?.onReceiveValue(null)
                    fileCallback = callback
                    return runCatching {
                        @Suppress("DEPRECATION")
                        startActivityForResult(params.createIntent(), FILE_CHOOSER)
                        true
                    }.getOrElse {
                        fileCallback = null
                        false
                    }
                }

                override fun onPermissionRequest(request: PermissionRequest) {
                    // Receipt scanner may need camera; deny mic/location etc.
                    val wanted = request.resources.filter {
                        it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
                    }.toTypedArray()
                    if (wanted.isNotEmpty() &&
                        request.origin.host?.endsWith("concursier.ro") == true
                    ) request.grant(wanted) else request.deny()
                }
            }
        }
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 6
            )
        }
        root.addView(webView)
        root.addView(progressBar)
        setContentView(root)

        if (savedInstanceState == null) {
            pendingDefaultFilter = intent?.dataString == null
            webView.loadUrl(intent?.dataString ?: HOME)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.dataString?.let { webView.loadUrl(it) }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER) {
            val uris = WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            fileCallback?.onReceiveValue(uris)
            fileCallback = null
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    companion object {
        // Start on free contests, altele filter applied once.
        const val HOME = NavPolicy.START_URL
        const val FILE_CHOOSER = 1001
    }
}

package com.albaz.prayeratlas

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class MainActivity : android.app.Activity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 4001
        private const val LOCAL_HOST = "appassets.androidplatform.net"
        private const val LOCAL_ORIGIN = "https://$LOCAL_HOST"
        private const val START_URL = "$LOCAL_ORIGIN/assets/web/index.html"
        private const val MAX_EXPORT_BYTES = 64 * 1024 * 1024
    }

    private lateinit var webView: WebView
    private lateinit var assetLoader: WebViewAssetLoader
    private var pendingGeoOrigin: String? = null
    private var pendingGeoCallback: GeolocationPermissions.Callback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        configureServiceWorker()

        webView = WebView(this)
        setContentView(webView)
        configureWebView()
        configureMessageBridge()
        registerBackHandler()

        if (savedInstanceState == null) {
            webView.loadUrl(START_URL)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun configureServiceWorker() {
        val basic = WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_BASIC_USAGE)
        val intercept = WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_SHOULD_INTERCEPT_REQUEST)
        if (!basic || !intercept) return

        ServiceWorkerControllerCompat.getInstance().setServiceWorkerClient(
            object : ServiceWorkerClientCompat() {
                override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }
            }
        )
    }

    @Suppress("SetJavaScriptEnabled")
    private fun configureWebView() {
        val debug = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        WebView.setWebContentsDebuggingEnabled(debug)

        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            setGeolocationEnabled(true)
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            builtInZoomControls = false
            displayZoomControls = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request.url)
                    ?: super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                val uri = request.url
                if (uri.host.equals(LOCAL_HOST, ignoreCase = true)) return false

                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: Exception) {
                    false
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                if (Uri.parse(url).host.equals(LOCAL_HOST, ignoreCase = true)) {
                    installExportBridge()
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(
                origin: String,
                callback: GeolocationPermissions.Callback
            ) {
                val trusted = runCatching {
                    val uri = Uri.parse(origin)
                    uri.scheme == "https" && uri.host == LOCAL_HOST
                }.getOrDefault(false)

                if (!trusted) {
                    callback.invoke(origin, false, false)
                    return
                }

                if (hasLocationPermission()) {
                    callback.invoke(origin, true, false)
                } else {
                    pendingGeoOrigin = origin
                    pendingGeoCallback = callback
                    requestPermissions(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ),
                        LOCATION_PERMISSION_REQUEST
                    )
                }
            }
        }
    }

    private fun configureMessageBridge() {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) return

        WebViewCompat.addWebMessageListener(
            webView,
            "AlbazAndroid",
            setOf(LOCAL_ORIGIN),
            object : WebViewCompat.WebMessageListener {
                override fun onPostMessage(
                    view: WebView,
                    message: WebMessageCompat,
                    sourceOrigin: Uri,
                    isMainFrame: Boolean,
                    replyProxy: JavaScriptReplyProxy
                ) {
                    if (!isMainFrame) return
                    if (sourceOrigin.scheme != "https" || sourceOrigin.host != LOCAL_HOST) return
                    val payload = message.data ?: return
                    Thread({ processExportMessage(payload) }, "AlbazExport").start()
                }
            }
        )
    }

    private fun hasLocationPermission(): Boolean {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != LOCATION_PERMISSION_REQUEST) return

        val origin = pendingGeoOrigin
        val callback = pendingGeoCallback
        pendingGeoOrigin = null
        pendingGeoCallback = null

        if (origin != null && callback != null) {
            callback.invoke(origin, hasLocationPermission(), false)
        }
    }

    private fun installExportBridge() {
        val script = """
            (() => {
              if (window.__albazAndroidExportInstalled) return;
              if (!window.AlbazAndroid || typeof window.AlbazAndroid.postMessage !== 'function') return;
              window.__albazAndroidExportInstalled = true;

              const sendToAndroid = async (url, fileName) => {
                try {
                  let dataUrl = url;
                  if (url.startsWith('blob:')) {
                    const response = await fetch(url);
                    const blob = await response.blob();
                    dataUrl = await new Promise((resolve, reject) => {
                      const reader = new FileReader();
                      reader.onloadend = () => resolve(reader.result);
                      reader.onerror = reject;
                      reader.readAsDataURL(blob);
                    });
                  }

                  if (typeof dataUrl === 'string' && dataUrl.startsWith('data:')) {
                    window.AlbazAndroid.postMessage(JSON.stringify({
                      type: 'saveDataUrl',
                      fileName: fileName || 'ALBAZ-export',
                      dataUrl
                    }));
                  }
                } catch (error) {
                  console.error('[ALBAZ Android] export failed', error);
                }
              };

              document.addEventListener('click', (event) => {
                const target = event.target;
                const anchor = target && target.closest ? target.closest('a[download]') : null;
                if (!anchor) return;
                const url = anchor.href || '';
                if (url.startsWith('blob:') || url.startsWith('data:')) {
                  event.preventDefault();
                  sendToAndroid(url, anchor.download || 'ALBAZ-export');
                }
              }, true);

              window.dispatchEvent(new CustomEvent('albaz-android-ready', {
                detail: { version: '1.0.0', local: true }
              }));
            })();
        """.trimIndent()

        webView.evaluateJavascript(script, null)
    }

    private fun processExportMessage(payload: String) {
        runCatching {
            val json = JSONObject(payload)
            require(json.optString("type") == "saveDataUrl") { "Unsupported bridge message" }

            val fileName = json.optString("fileName", "ALBAZ-export")
            val dataUrl = json.optString("dataUrl")
            require(dataUrl.startsWith("data:")) { "Invalid data URL" }

            val comma = dataUrl.indexOf(',')
            require(comma > 4) { "Invalid data URL" }

            val header = dataUrl.substring(0, comma)
            val encoded = dataUrl.substring(comma + 1)
            val mimeType = Regex("^data:([^;,]+)")
                .find(header)
                ?.groupValues
                ?.getOrNull(1)
                ?.ifBlank { null }
                ?: "application/octet-stream"

            val bytes = if (header.contains(";base64", ignoreCase = true)) {
                Base64.decode(encoded, Base64.DEFAULT)
            } else {
                Uri.decode(encoded).toByteArray(Charsets.UTF_8)
            }

            require(bytes.size <= MAX_EXPORT_BYTES) { "Export is too large" }
            saveExport(sanitizeFileName(fileName), mimeType, bytes)
        }.onFailure {
            runOnUiThread {
                Toast.makeText(
                    this,
                    getString(R.string.export_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun sanitizeFileName(value: String?): String {
        val raw = value?.trim().orEmpty().ifEmpty { "ALBAZ-export" }
        return raw
            .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
            .take(120)
            .ifEmpty { "ALBAZ-export" }
    }

    private fun saveExport(fileName: String, mimeType: String, bytes: ByteArray) {
        val savedName: String

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType.lowercase(Locale.ROOT))
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/ALBAZ Prayer Atlas"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create export")

            try {
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: error("Unable to open export stream")

                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
                savedName = fileName
            } catch (error: Throwable) {
                contentResolver.delete(uri, null, null)
                throw error
            }
        } else {
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
            val exportDir = File(dir, "ALBAZ Prayer Atlas").apply { mkdirs() }
            FileOutputStream(File(exportDir, fileName)).use { it.write(bytes) }
            savedName = fileName
        }

        runOnUiThread {
            Toast.makeText(
                this,
                getString(R.string.export_saved, savedName),
                Toast.LENGTH_LONG
            ).show()
            val escaped = savedName
                .replace("\\", "\\\\")
                .replace("'", "\\'")
            webView.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('albaz-export-saved',{detail:{name:'$escaped'}}));",
                null
            )
        }
    }

    private fun registerBackHandler() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) { handleBack() }
        }
    }

    private fun handleBack() {
        if (webView.canGoBack()) webView.goBack() else finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            handleBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        pendingGeoCallback = null
        pendingGeoOrigin = null
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }
}

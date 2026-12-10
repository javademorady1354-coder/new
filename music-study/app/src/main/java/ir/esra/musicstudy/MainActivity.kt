package ir.esra.musicstudy

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var page: WebView

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 22, 38)
        window.navigationBarColor = Color.rgb(10, 22, 38)
        page = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.rgb(10, 22, 38))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            addJavascriptInterface(PrintBridge(), "AndroidPrint")
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        setContentView(page)
        if (savedInstanceState == null) {
            page.loadUrl("file:///android_asset/index.html")
        } else {
            page.restoreState(savedInstanceState)
        }
    }

    private inner class PrintBridge {
        @JavascriptInterface
        fun printPage(): Boolean {
            return try {
                runOnUiThread {
                    try {
                        val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
                        val adapter = page.createPrintDocumentAdapter("کتابچه موسیقی")
                        val attributes = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(PrintAttributes.Resolution("music_pdf", "PDF", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                        printManager.print("چاپ کتابچه موسیقی", adapter, attributes)
                    } catch (error: Exception) {
                        runOnUiThread {
                            android.widget.Toast.makeText(
                                this@MainActivity,
                                "باز کردن چاپ ناموفق بود؛ دوباره تلاش کنید.",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
                true
            } catch (error: Exception) {
                false
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        page.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::page.isInitialized && page.canGoBack()) page.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::page.isInitialized) page.destroy()
        super.onDestroy()
    }
}

package com.ncorti.kotlin.template.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private var modeEcoActif = true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        urlInput = findViewById(R.id.urlInput)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
        appliquerModeEco(true)

        webView.addJavascriptInterface(WebAppInterface(), "Android")
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (url != null && !url.startsWith("file:///android_asset")) {
                    urlInput.setText(url)
                } else {
                    urlInput.setText("")
                }
            }
        }

        webView.loadUrl("file:///android_asset/home.html")

        urlInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                chargerUrl(urlInput.text.toString())
                true
            } else false
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        findViewById<Button>(R.id.btnForward).setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        findViewById<Button>(R.id.btnHome).setOnClickListener { webView.loadUrl("file:///android_asset/home.html") }
        findViewById<Button>(R.id.btnReload).setOnClickListener { webView.reload() }
    }

    private fun chargerUrl(saisie: String) {
        var url = saisie.trim()
        if (url.isEmpty()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = if (url.contains(".")) "https://$url" else "https://google.com"
        }
        webView.loadUrl(url)
    }

    private fun appliquerModeEco(actif: Boolean) {
        modeEcoActif = actif
        webView.settings.loadsImagesAutomatically = !actif
        webView.settings.blockNetworkImage = actif
    }

    inner class WebAppInterface {
        @JavascriptInterface
        fun setModeEco(actif: Boolean) {
            runOnUiThread {
                appliquerModeEco(actif)
                val etat = if (actif) "activé (images bloquées)" else "désactivé"
                Toast.makeText(this@MainActivity, "Mode Éco $etat", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

package com.example.adbrowser

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        val addressBar = findViewById<EditText>(R.id.addressBar)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            userAgentString = userAgentString.replace("; wv", "")
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webViewClient = object : WebViewClient() {

            // Блокируем запросы к рекламным доменам
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val url = request.url.toString()
                return if (AdBlocker.shouldBlock(url)) AdBlocker.blockedResponse() else null
            }

            // Открываем ссылки внутри приложения
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val url = request.url.toString()
                return if (url.startsWith("http")) {
                    view.loadUrl(url)
                    true
                } else true
            }

            override fun onPageFinished(view: WebView, url: String) {
                addressBar.setText(view.url)
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (newProgress == 100) addressBar.setText(view.url)
            }
        }

        // Кнопка Go на клавиатуре — переход
        addressBar.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadFromAddress(v.text.toString())
                true
            } else false
        }

        if (savedInstanceState == null) {
            webView.loadUrl("https://ya.ru")
        }
    }

    private fun loadFromAddress(input: String) {
        val url = when {
            input.startsWith("http://") || input.startsWith("https://") -> input
            input.contains(".") && !input.contains(" ") -> "https://$input"
            else -> "https://yandex.ru/search/?text=" + java.net.URLEncoder.encode(input, "UTF-8")
        }
        webView.loadUrl(url)
    }

    // Кнопка «Назад» — навигация внутри WebView
    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }
}

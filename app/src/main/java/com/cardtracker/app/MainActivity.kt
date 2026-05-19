package com.cardtracker.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity

/**
 * 결제일 가계부 — assets/index.html 을 전체 화면 WebView 로 띄우는 래퍼 액티비티.
 * 데이터는 WebView 의 localStorage 에 저장됩니다(앱을 지우지 않는 한 유지).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFFECE5D7.toInt())
            webViewClient = WebViewClient()
            settings.apply {
                javaScriptEnabled = true       // 앱 동작에 필수
                domStorageEnabled = true       // localStorage 저장에 필수
                cacheMode = WebSettings.LOAD_DEFAULT
                loadsImagesAutomatically = true
                useWideViewPort = false
            }
        }
        setContentView(webView)

        // 앱 화면(에셋)을 로드
        webView.loadUrl("file:///android_asset/index.html")

        // 안드로이드 하드웨어 '뒤로' 버튼 처리:
        // 열린 시트가 있으면 닫고, 상세 화면이면 홈으로, 그 외에는 앱 종료.
        onBackPressedDispatcher.addCallback(this) {
            webView.evaluateJavascript(
                "(window.androidBack && androidBack()) || 'exit'"
            ) { result ->
                if (result == null || result.contains("exit")) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }
}

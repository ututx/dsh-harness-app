package com.dsh.container

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

/**
 * DSH WebUI 控制台（纯 Android framework API，无第三方库）
 * - 状态条：HttpURLConnection 探测容器 webui（2 秒超时）
 * - 容器控制：通过 KernelSU 的 su 执行模块脚本（绝对路径）
 * - WebView：加载 webui，JS/DOM storage 启用，UA 保持默认
 */
class MainActivity : Activity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView
    private lateinit var tvWebUrl: TextView

    private val url get() = Prefs.webUrl(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvResult = findViewById(R.id.tvResult)
        tvWebUrl = findViewById(R.id.tvWebUrl)

        findViewById<Button>(R.id.btnRefresh).setOnClickListener { checkStatus() }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            runScript(ModuleScripts.start(), "启动")
        }
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            runScript(ModuleScripts.stop(), "停止")
        }
        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            runScript(ModuleScripts.restart(), "重启")
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.btnCopy).setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("webui", url))
            Toast.makeText(this, "已复制地址", Toast.LENGTH_SHORT).show()
        }

        initWebView()
        checkStatus()
    }

    /** 状态条探测：2 秒超时，失败即离线（后台线程，避免 ANR） */
    private fun checkStatus() {
        tvStatus.text = "检测中…"
        Thread {
            val ok = HttpProbe.probe(url)
            runOnUiThread {
                tvStatus.text = if (ok) "● 容器在线" else "○ 容器离线"
                tvStatus.setTextColor(if (ok) Color.parseColor("#2E7D32") else Color.parseColor("#C62828"))
            }
        }.start()
    }

    /** su 执行容器脚本（后台线程 + 结果回传 UI） */
    private fun runScript(action: String, label: String) {
        tvResult.visibility = View.VISIBLE
        tvResult.text = "$label 中…"
        Thread {
            val out = SuExecutor.exec(action)
            runOnUiThread {
                tvResult.text = "$label 完成\n$out"
                checkStatus()
            }
        }.start()
    }

    private fun initWebView() {
        val webView: WebView = findViewById(R.id.webView)
        tvWebUrl.text = url

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            // UA 保持默认，webui 正常渲染，不做任何自定义
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?) = false
        }
        webView.loadUrl(url)
    }

    @Deprecated("使用 onBackPressedDispatcher")
    override fun onBackPressed() {
        val webView: WebView = findViewById(R.id.webView)
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}

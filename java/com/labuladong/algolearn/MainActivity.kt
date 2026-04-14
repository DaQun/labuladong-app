package com.labuladong.algolearn

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.*
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingText: TextView

    private val websiteUrl = "https://labuladong.online/zh/algo/home/"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupEdgeToEdge()
        setupViews()
        setupWebView()
        loadWebsite()
    }

    private fun setupEdgeToEdge() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        
        window.decorView.post {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun setupViews() {
        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        loadingText = findViewById(R.id.loadingText)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        }
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = true
            userAgentString = userAgentString.replace("Version/4.0", "")
        }
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                findViewById<View>(R.id.loadingContainer).visibility = View.GONE
                injectSafeScript(view)
            }
        }
        webView.addJavascriptInterface(JsBridge(this), "Android")
    }

    /**
     * 安全的 JS 注入：只针对具体按钮，不影响网页结构
     */
    /**
     * 安全的 JS 注入：只针对具体按钮，不影响网页结构
     */
    private fun injectSafeScript(view: WebView?) {
        val js = """
            (function() {
                // 1. 强力 CSS 屏蔽与样式调整
                var style = document.createElement('style');
                style.innerHTML = `
                    /* 屏蔽 AI 助教 */
                    [class*="ai-assistant"], [id*="ai-assistant"], .ai-btn, #ai-btn, [aria-label*="AI"] {
                        display: none !important;
                        visibility: hidden !important;
                    }

                    /* 强制取消“此页内容”及其容器的所有吸顶属性 */
                    [class*="theme-doc-toc-mobile"],
                    [class*="tocMobile"],
                    .table-of-contents,
                    .theme-doc-toc-mobile-container {
                        position: relative !important;
                        top: 0 !important;
                        display: block !important;
                        width: 100% !important;
                        z-index: 1 !important;
                        box-shadow: none !important;
                    }
                    
                    /* 针对按钮本身 */
                    .theme-doc-toc-mobile > button,
                    [class*="tocMobile"] > button {
                        position: relative !important;
                        top: 0 !important;
                    }
                `;
                document.head.appendChild(style);

                // 2. 深度溯源：寻找并取消父容器的吸顶
                var doFix = function() {
                    var all = document.querySelectorAll('*');
                    for (var i = 0; i < all.length; i++) {
                        var el = all[i];
                        // 匹配“此页内容”文字
                        if (el.textContent.trim() === '此页内容' || (el.tagName === 'BUTTON' && el.innerText.includes('此页内容'))) {
                            var p = el;
                            // 向上查找 5 层，只要发现吸顶定位就改为相对定位
                            for (var j = 0; j < 5; j++) {
                                if (!p || p === document.body) break;
                                var s = window.getComputedStyle(p);
                                if (s.position === 'fixed' || s.position === 'sticky') {
                                    p.style.setProperty('position', 'relative', 'important');
                                    p.style.setProperty('top', '0', 'important');
                                }
                                p = p.parentElement;
                            }
                        }
                    }
                    
                    // 3. 侧边栏注入清理按钮
                    if (!document.getElementById('app-clear-btn')) {
                        var sidebar = document.querySelector('.navbar-sidebar__items') || 
                                      document.querySelector('.menu__list');
                        if (sidebar) {
                            var li = document.createElement('li');
                            li.id = 'app-clear-btn';
                            li.className = 'menu__list-item';
                            li.innerHTML = '<a class="menu__link" style="color:#ff4d4f; font-weight:bold; cursor:pointer;">🧹 清理 App 缓存</a>';
                            li.onclick = function() { window.Android.clearCache(); };
                            sidebar.appendChild(li);
                        }
                    }
                };

                // 监听 DOM 变化并执行修复
                var observer = new MutationObserver(doFix);
                observer.observe(document.body, { childList: true, subtree: true });
                
                setInterval(doFix, 1500);
                doFix();
            })();
        """.trimIndent()
        view?.evaluateJavascript(js, null)
    }

    fun performClearCache() {
        webView.clearCache(true)
        CookieManager.getInstance().removeAllCookies(null)
        WebStorage.getInstance().deleteAllData()
        Toast.makeText(this, "缓存已清理", Toast.LENGTH_SHORT).show()
        webView.reload()
    }

    private fun loadWebsite() {
        webView.loadUrl(websiteUrl)
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}

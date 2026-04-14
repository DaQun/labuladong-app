package com.labuladong.algolearn

import android.content.Context
import android.webkit.JavascriptInterface
import android.widget.Toast

class JsBridge(private val context: Context) {

    @JavascriptInterface
    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    @JavascriptInterface
    fun getAppVersion(): String {
        return "1.0"
    }

    @JavascriptInterface
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * 清理应用缓存
     */
    @JavascriptInterface
    fun clearCache() {
        if (context is MainActivity) {
            context.runOnUiThread {
                context.performClearCache()
            }
        }
    }
}

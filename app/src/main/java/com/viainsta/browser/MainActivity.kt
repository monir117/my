package com.viainsta.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.viainsta.browser.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentProfile: BrowserProfile = UserAgentManager.INSTAGRAM_OFFICIAL_ANDROID

    companion object {
        private const val INSTAGRAM_SIGNUP_URL = "https://www.instagram.com/accounts/emailsignup/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCookies()
        setupWebView()
        setupOmnibar()
        setupViaBottomBar()
        setupBackHandler()

        loadPage(INSTAGRAM_SIGNUP_URL)
    }

    private fun setupCookies() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(binding.webView, true)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            userAgentString = currentProfile.userAgent
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                binding.progressBar.progress = newProgress
                binding.progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }
        }

        binding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    val headers = UserAgentManager.buildExtraHeaders(currentProfile, url)
                    view?.loadUrl(url, headers)
                    return true
                }
                // Stay inside WebView instead of bouncing out to external Instagram app intent
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                url?.let { binding.inputUrl.setText(it) }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                CookieManager.getInstance().flush()
                updateCookieCountBadge(url.orEmpty())
            }
        }
    }

    private fun setupOmnibar() {
        binding.inputUrl.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                val raw = v.text.toString().trim()
                if (raw.isNotEmpty()) {
                    val target = if (raw.startsWith("http://") || raw.startsWith("https://")) {
                        raw
                    } else if (raw.contains(".") && !raw.contains(" ")) {
                        "https://$raw"
                    } else {
                        "https://www.google.com/search?q=$raw"
                    }
                    loadPage(target)
                }
                true
            } else {
                false
            }
        }

        binding.btnReload.setOnClickListener { binding.webView.reload() }
    }

    private fun setupViaBottomBar() {
        binding.btnBack.setOnClickListener {
            if (binding.webView.canGoBack()) binding.webView.goBack()
        }

        binding.btnForward.setOnClickListener {
            if (binding.webView.canGoForward()) binding.webView.goForward()
        }

        binding.btnHome.setOnClickListener {
            loadPage(INSTAGRAM_SIGNUP_URL)
        }

        binding.btnCookies.setOnClickListener {
            val url = binding.webView.url ?: INSTAGRAM_SIGNUP_URL
            CookieViewerSheet(url) {
                binding.webView.clearCache(true)
                updateCookieCountBadge(url)
            }.show(supportFragmentManager, "CookieViewerSheet")
        }

        binding.btnMenu.setOnClickListener { showViaMenuDialog() }
    }

    private fun showViaMenuDialog() {
        val options = arrayOf(
            "Profile: ${currentProfile.label}",
            "Open Instagram Official Signup",
            "New Fresh Identity (Wipe Cookies + Cache)",
            "Switch User-Agent Preset"
        )
        AlertDialog.Builder(this)
            .setTitle("ViaInsta Browser Menu")
            .setItems(options) { _, which ->
                when (which) {
                    1 -> loadPage(INSTAGRAM_SIGNUP_URL)
                    2 -> resetBrowserIdentity()
                    3 -> showUserAgentPicker()
                }
            }
            .show()
    }

    private fun showUserAgentPicker() {
        val labels = UserAgentManager.ALL_PROFILES.map { it.label }.toTypedArray()
        val checked = UserAgentManager.ALL_PROFILES.indexOfFirst { it.id == currentProfile.id }
        AlertDialog.Builder(this)
            .setTitle("Select Browser Profile")
            .setSingleChoiceItems(labels, checked) { dialog, idx ->
                currentProfile = UserAgentManager.ALL_PROFILES[idx]
                binding.webView.settings.userAgentString = currentProfile.userAgent
                Toast.makeText(this, "Switched to ${currentProfile.label}", Toast.LENGTH_SHORT).show()
                binding.webView.reload()
                dialog.dismiss()
            }
            .show()
    }

    private fun resetBrowserIdentity() {
        val cm = CookieManager.getInstance()
        cm.removeAllCookies {
            cm.flush()
            WebStorage.getInstance().deleteAllData()
            runOnUiThread {
                binding.webView.clearCache(true)
                binding.webView.clearFormData()
                binding.webView.clearHistory()
                loadPage(INSTAGRAM_SIGNUP_URL)
                Toast.makeText(this, "Fresh session ready for new signup", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadPage(url: String) {
        val headers = UserAgentManager.buildExtraHeaders(currentProfile, url)
        binding.webView.loadUrl(url, headers)
    }

    private fun updateCookieCountBadge(url: String) {
        val raw = CookieManager.getInstance().getCookie(url).orEmpty()
        val count = if (raw.isBlank()) 0 else raw.split(";").count { it.contains("=") }
        binding.cookieBadge.text = count.toString()
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }
}

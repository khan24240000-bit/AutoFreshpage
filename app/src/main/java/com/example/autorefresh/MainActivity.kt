package com.example.autorefresh

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.autorefresh.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private var isActive = false
    private var reloadCount = 0
    private var secondsLeft = 3

    private val refreshRunnable = object : Runnable {
        override fun run() {
            if (!isActive) return

            if (secondsLeft > 0) {
                binding.tvCountdown.text = "ACTIVE • Refresh in ${secondsLeft}s"
                secondsLeft--
                handler.postDelayed(this, 1000L)
            } else {
                reloadCount++
                binding.webView.reload()
                binding.tvReloads.text = "Reloads: $reloadCount"
                secondsLeft = selectedInterval()
                binding.tvCountdown.text = "RELOADING..."
                handler.postDelayed(this, 1000L)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
        }

        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                binding.progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progressBar.visibility = View.GONE
            }
        }

        binding.btnGo.setOnClickListener { loadInputUrl() }
        binding.btnBack.setOnClickListener { if (binding.webView.canGoBack()) binding.webView.goBack() }
        binding.btnForward.setOnClickListener { if (binding.webView.canGoForward()) binding.webView.goForward() }

        binding.switchAutoRefresh.setOnCheckedChangeListener { _, checked ->
            if (checked) startRefresh() else stopRefresh()
        }

        binding.chipIntervals.setOnCheckedStateChangeListener { _, _ ->
            secondsLeft = selectedInterval()
            if (!isActive) {
                binding.tvCountdown.text = "READY • Next: ${secondsLeft}s"
            } else {
                binding.tvCountdown.text = "ACTIVE • Refresh in ${secondsLeft}s"
            }
        }

        loadInputUrl()
    }

    private fun selectedInterval(): Int = when (binding.chipIntervals.checkedChipId) {
        R.id.chip3s -> 3
        R.id.chip4s -> 4
        R.id.chip5s -> 5
        R.id.chipRandom -> Random.nextInt(3, 6)
        else -> 3
    }

    private fun loadInputUrl() {
        var url = binding.etUrl.text.toString().trim()
        if (url.isEmpty()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
            binding.etUrl.setText(url)
        }
        binding.webView.loadUrl(url)
    }

    private fun startRefresh() {
        isActive = true
        secondsLeft = selectedInterval()
        binding.switchAutoRefresh.text = "ON"
        handler.removeCallbacks(refreshRunnable)
        handler.post(refreshRunnable)
    }

    private fun stopRefresh() {
        isActive = false
        handler.removeCallbacks(refreshRunnable)
        binding.switchAutoRefresh.text = "OFF"
        binding.tvCountdown.text = "READY • Next: ${selectedInterval()}s"
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRefresh()
    }
}

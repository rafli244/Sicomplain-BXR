package com.example.benito_tia

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment

class Map : Fragment() {

    private var webViewMap: WebView? = null
    private var progressBarMap: ProgressBar? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val search = view.findViewById<EditText>(R.id.etMapSearch)
        webViewMap = view.findViewById(R.id.webViewMap)
        progressBarMap = view.findViewById(R.id.progressBarMap)

        webViewMap?.apply {
            with(settings) {
                javaScriptEnabled = true
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return false
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBarMap?.progress = newProgress
                    progressBarMap?.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
                }
            }

            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        v.parent.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.parent.requestDisallowInterceptTouchEvent(false)
                }
                false
            }

            loadUrl("https://www.openstreetmap.org/#map=13/0.5071/101.4478")
        }

        search.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val keyword = textView.text.toString().trim()
                if (keyword.isNotEmpty()) {
                    searchOnOsm(keyword)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Masukkan kata kunci lokasi",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                true
            } else {
                false
            }
        }

        view.findViewById<View>(R.id.mapReport1).setOnClickListener {
            showReport("Jalan Berlubang - Jl. Melati", "Jl. Melati Pekanbaru")
        }

        view.findViewById<View>(R.id.mapReport2).setOnClickListener {
            showReport("Lampu Jalan Mati - Jl. Sudirman", "Jl. Sudirman Pekanbaru")
        }

        view.findViewById<View>(R.id.mapReport3).setOnClickListener {
            showReport("Drainase Tersumbat - Area permukiman", "Pekanbaru")
        }
    }

    private fun searchOnOsm(query: String) {
        val url = Uri.parse("https://www.openstreetmap.org/search").buildUpon()
            .appendQueryParameter("query", query)
            .build()
            .toString()
        webViewMap?.loadUrl(url)
    }

    private fun showReport(message: String, osmQuery: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        searchOnOsm(osmQuery)
    }

    override fun onDestroyView() {
        webViewMap?.destroy()
        webViewMap = null
        progressBarMap = null
        super.onDestroyView()
    }
}

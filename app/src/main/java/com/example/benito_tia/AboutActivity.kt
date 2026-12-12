package com.example.benito_tia

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.benito_tia.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAbout.setNavigationOnClickListener { finish() }
        binding.btnOpenPortal.setOnClickListener {
            WebViewActivity.open(this)
        }
    }
}

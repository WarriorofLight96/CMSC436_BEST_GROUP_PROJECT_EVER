package com.example.terpnotes

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.terpnotes.controller.UploadActivity
import com.example.terpnotes.databinding.ActivityMainBinding
import com.example.terpnotes.view.padForSystemBars
import com.example.terpnotes.view.setUp

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.bottomBar.homeButton.isSelected = true
        binding.topBar.root.padForSystemBars(top = true)
        binding.bottomBar.setUp(
            {},  // home: already here
            { startActivity(Intent(this, UploadActivity::class.java)) }
        )
    }
}
package com.taximeter.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.taximeter.ui.main.MainActivity
import com.taximeter.app.databinding.ActivitySplashBinding
import com.taximeter.app.ui.auth.LoginActivity
import com.taximeter.app.viewmodels.AuthViewModel

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = viewModel.getCurrentUser()
            val intent = if (currentUser != null) {
                Intent(this, MainActivity::class.java)   // Logged in → Main
            } else {
                Intent(this, LoginActivity::class.java)  // Not logged in → Login
            }
            startActivity(intent)
            finish()
        }, 2000)
    }
}
package com.caterlink.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.databinding.ActivitySplashBinding
import com.caterlink.app.ui.auth.LoginActivity
import com.caterlink.app.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pastikan database (dan seeding) terinisialisasi.
        (application as CaterLinkApplication).database

        Handler(Looper.getMainLooper()).postDelayed({
            val session = (application as CaterLinkApplication).sessionManager
            val target = if (session.isLoggedIn) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this, target))
            finish()
        }, 1200)
    }
}

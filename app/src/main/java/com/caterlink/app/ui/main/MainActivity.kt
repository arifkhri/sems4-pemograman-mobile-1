package com.caterlink.app.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.caterlink.app.R
import com.caterlink.app.databinding.ActivityMainBinding
import com.caterlink.app.ui.dapur.DapurFragment
import com.caterlink.app.ui.keuangan.KeuanganFragment
import com.caterlink.app.ui.pengaturan.PengaturanActivity
import com.caterlink.app.ui.pesanan.PesananFragment
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            loadFragment(PesananFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_pesanan -> loadFragment(PesananFragment())
                R.id.nav_dapur -> loadFragment(DapurFragment())
                R.id.nav_keuangan -> loadFragment(KeuanganFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }

        binding.btnProfil.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }
        binding.btnNotifikasi.setOnClickListener {
            Snackbar.make(binding.root, R.string.pesanan_subtitle, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}

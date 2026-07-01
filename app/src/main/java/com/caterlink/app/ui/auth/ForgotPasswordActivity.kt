package com.caterlink.app.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.caterlink.app.R
import com.caterlink.app.databinding.ActivityForgotPasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnLanjutkan.setOnClickListener {
            val identitas = binding.etIdentitas.text?.toString()?.trim().orEmpty()
            if (identitas.isEmpty()) {
                binding.etIdentitas.error = getString(R.string.validasi_identitas_kosong)
                return@setOnClickListener
            }
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.lupa_sukses_judul)
                .setMessage(R.string.lupa_sukses_pesan)
                .setPositiveButton(R.string.tombol_ok) { d, _ ->
                    d.dismiss()
                    finish()
                }
                .show()
        }
    }
}

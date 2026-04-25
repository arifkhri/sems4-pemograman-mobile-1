package com.example.layout

import android.os.Bundle
import android.util.Patterns
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.layout.databinding.ActivityForgotPasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBackToLogin.setOnClickListener {
            finish()
        }

        binding.sendResetButton.setOnClickListener {
            val email = binding.emailField.text.toString().trim()

            when {
                email.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_kosong_judul),
                    pesan = getString(R.string.validasi_email_kosong_pesan)
                )
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_format_judul),
                    pesan = getString(R.string.validasi_email_format_pesan)
                )
                else -> {
                    // Tampilkan dialog sukses
                    MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.forgot_success_judul))
                        .setMessage(getString(R.string.forgot_success_pesan))
                        .setPositiveButton(getString(R.string.tombol_ok)) { dialog, _ ->
                            dialog.dismiss()
                            finish() // Kembali ke Login
                        }
                        .show()
                }
            }
        }
    }

    // Menampilkan alert dialog Material dengan judul dan pesan
    private fun tampilkanPeringatan(judul: String, pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton(getString(R.string.tombol_ok)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}

package com.example.layout

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.layout.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvSignUp.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        binding.loginButton.setOnClickListener {
            val email = binding.emailField.text.toString().trim()
            val password = binding.passwordField.text.toString().trim()

            when {
                email.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_kosong_judul),
                    pesan = getString(R.string.validasi_email_kosong_pesan)
                )
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_format_judul),
                    pesan = getString(R.string.validasi_email_format_pesan)
                )
                password.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_password_kosong_judul),
                    pesan = getString(R.string.validasi_password_kosong_pesan)
                )
                else -> {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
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

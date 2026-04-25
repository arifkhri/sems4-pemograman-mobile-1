package com.example.layout

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.layout.databinding.ActivityRegisterBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvSignIn.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.registerButton.setOnClickListener {
            val name = binding.nameField.text.toString().trim()
            val email = binding.emailField.text.toString().trim()
            val phone = binding.phoneField.text.toString().trim()
            val password = binding.passwordField.text.toString().trim()
            val confirmPassword = binding.confirmPasswordField.text.toString().trim()

            when {
                name.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_nama_kosong_judul),
                    pesan = getString(R.string.validasi_nama_kosong_pesan)
                )
                email.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_kosong_judul),
                    pesan = getString(R.string.validasi_email_kosong_pesan)
                )
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_email_format_judul),
                    pesan = getString(R.string.validasi_email_format_pesan)
                )
                phone.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_phone_kosong_judul),
                    pesan = getString(R.string.validasi_phone_kosong_pesan)
                )
                password.isEmpty() -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_password_kosong_judul),
                    pesan = getString(R.string.validasi_password_kosong_pesan)
                )
                password.length < 6 -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_password_pendek_judul),
                    pesan = getString(R.string.validasi_password_pendek_pesan)
                )
                confirmPassword.isEmpty() || password != confirmPassword -> tampilkanPeringatan(
                    judul = getString(R.string.validasi_password_mismatch_judul),
                    pesan = getString(R.string.validasi_password_mismatch_pesan)
                )
                else -> {
                    // Registrasi sukses - kembali ke Login
                    println("Result : Success (Nama : $name, Email : $email, Phone : $phone)")
                    val intent = Intent(this, LoginActivity::class.java)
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

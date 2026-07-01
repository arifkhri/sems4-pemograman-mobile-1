package com.caterlink.app.ui.auth

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.databinding.ActivityRegisterBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory((application as CaterLinkApplication).authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvMasuk.setOnClickListener { finish() }
        binding.btnDaftar.setOnClickListener { submit() }

        observe()
    }

    private fun submit() {
        val namaBisnis = binding.etNamaBisnis.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val noWa = binding.etNoWa.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString()?.trim().orEmpty()

        when {
            namaBisnis.isEmpty() -> toast(getString(R.string.validasi_nama_bisnis_kosong))
            email.isEmpty() -> toast(getString(R.string.validasi_email_kosong))
            noWa.isEmpty() -> toast(getString(R.string.validasi_wa_kosong))
            password.length < 8 -> toast(getString(R.string.validasi_password_pendek))
            !binding.cbSetuju.isChecked -> toast(getString(R.string.validasi_sk))
            else -> viewModel.register(namaBisnis, email, noWa, password)
        }
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.btnDaftar.isEnabled = !state.isLoading
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is AuthEvent.RegisterSuccess -> {
                                toast(getString(R.string.register_sukses))
                                finish()
                            }
                            is AuthEvent.ShowMessage -> toast(event.message)
                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun toast(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}

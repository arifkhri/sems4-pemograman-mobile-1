package com.caterlink.app.ui.pengaturan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.data.local.entity.UserEntity
import com.caterlink.app.databinding.ActivityPengaturanBinding
import com.caterlink.app.ui.auth.LoginActivity
import com.caterlink.app.util.WhatsAppQrHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding

    private val viewModel: PengaturanViewModel by lazy {
        val app = application as CaterLinkApplication
        androidx.lifecycle.ViewModelProvider(
            this, PengaturanViewModel.Factory(app.authRepository)
        )[PengaturanViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnSimpanQr.setOnClickListener { simpanQrDanBukaWa() }
        binding.btnLogout.setOnClickListener { konfirmasiLogout() }
        binding.btnHapusAkun.setOnClickListener { konfirmasiHapus() }

        observe()
        viewModel.load()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        state.user?.let { fill(it) }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is PengaturanEvent.Saved ->
                                Snackbar.make(binding.root, R.string.profil_tersimpan, Snackbar.LENGTH_SHORT).show()
                            is PengaturanEvent.LoggedOut,
                            is PengaturanEvent.AccountDeleted -> goToLogin()
                        }
                    }
                }
            }
        }
    }

    private fun fill(user: UserEntity) {
        binding.etNamaBisnis.setText(user.namaBisnis)
        binding.etNamaPemilik.setText(user.namaPemilik)
        binding.etEmail.setText(user.email)
        binding.etTelepon.setText(user.noWa)
    }

    private fun simpan() {
        viewModel.simpanProfil(
            namaBisnis = binding.etNamaBisnis.text?.toString()?.trim().orEmpty(),
            namaPemilik = binding.etNamaPemilik.text?.toString()?.trim().orEmpty(),
            email = binding.etEmail.text?.toString()?.trim().orEmpty(),
            noTelepon = binding.etTelepon.text?.toString()?.trim().orEmpty()
        )
    }

    private fun simpanQrDanBukaWa() {
        val tersimpan = WhatsAppQrHelper.saveQrToGallery(this)
        WhatsAppQrHelper.openWhatsApp(this)
        val pesan = if (tersimpan) {
            getString(R.string.wa_qr_tersimpan)
        } else {
            getString(R.string.wa_qr_gagal)
        }
        Snackbar.make(binding.root, pesan, Snackbar.LENGTH_LONG).show()
    }

    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_konfirmasi)
            .setNegativeButton(R.string.tombol_batal, null)
            .setPositiveButton(R.string.tombol_ya) { _, _ -> viewModel.logout() }
            .show()
    }

    private fun konfirmasiHapus() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.hapus_akun)
            .setMessage(R.string.hapus_akun_konfirmasi)
            .setNegativeButton(R.string.tombol_batal, null)
            .setPositiveButton(R.string.tombol_hapus) { _, _ -> viewModel.hapusAkun() }
            .show()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

package com.caterlink.app.ui.dapur

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.databinding.ActivityFormMenuBinding
import com.caterlink.app.databinding.ItemFormBahanBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class FormMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormMenuBinding
    private val bahanRows = mutableListOf<ItemFormBahanBinding>()

    private val idMenu: Long by lazy { intent.getLongExtra(EXTRA_ID, 0L) }
    private val isEdit: Boolean get() = idMenu > 0L
    private var gambarUrl: String? = null

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            gambarUrl = uri.toString()
            showImage(gambarUrl)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = getString(
            if (isEdit) R.string.form_edit_menu else R.string.form_tambah_menu
        )
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.imageContainer.setOnClickListener { pickImage.launch("image/*") }
        binding.btnTambahBahan.setOnClickListener { addBahanRow() }
        binding.btnSimpan.setOnClickListener { simpan() }

        if (isEdit) {
            loadMenu()
        } else {
            addBahanRow()
        }
    }

    private fun loadMenu() {
        val repo = (application as CaterLinkApplication).menuRepository
        lifecycleScope.launch {
            val menu = repo.getMenu(idMenu) ?: return@launch
            binding.etNama.setText(menu.nama)
            binding.etHarga.setText(menu.hargaPorsi.toString())
            binding.etDeskripsi.setText(menu.deskripsi)
            gambarUrl = menu.gambarUrl
            showImage(gambarUrl)
            if (menu.bahan.isEmpty()) {
                addBahanRow()
            } else {
                menu.bahan.forEach { b ->
                    addBahanRow(b.nama, b.jumlah.toString(), b.satuan)
                }
            }
        }
    }

    private fun showImage(url: String?) {
        if (url.isNullOrBlank()) {
            binding.imgMenu.visibility = View.GONE
            binding.imagePlaceholder.visibility = View.VISIBLE
            return
        }
        binding.imgMenu.visibility = View.VISIBLE
        binding.imagePlaceholder.visibility = View.GONE
        Glide.with(this).load(url).centerCrop().into(binding.imgMenu)
    }

    private fun addBahanRow(nama: String = "", jumlah: String = "", satuan: String = "") {
        val row = ItemFormBahanBinding.inflate(layoutInflater, binding.containerBahan, false)
        row.etNamaBahan.setText(nama)
        row.etJumlah.setText(jumlah)
        row.etSatuan.setText(satuan)
        row.btnHapus.setOnClickListener {
            binding.containerBahan.removeView(row.root)
            bahanRows.remove(row)
        }
        bahanRows.add(row)
        binding.containerBahan.addView(row.root)
    }

    private fun simpan() {
        val nama = binding.etNama.text?.toString()?.trim().orEmpty()
        val harga = binding.etHarga.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val deskripsi = binding.etDeskripsi.text?.toString()?.trim().orEmpty()

        if (nama.isEmpty()) {
            toast(getString(R.string.validasi_menu_nama))
            return
        }
        if (harga <= 0) {
            toast(getString(R.string.validasi_menu_harga))
            return
        }

        val bahan = bahanRows.mapNotNull { row ->
            val namaBahan = row.etNamaBahan.text?.toString()?.trim().orEmpty()
            val jumlah = row.etJumlah.text?.toString()?.trim()?.toDoubleOrNull() ?: 0.0
            val satuan = row.etSatuan.text?.toString()?.trim().orEmpty()
            if (namaBahan.isEmpty() || jumlah <= 0.0) {
                null
            } else {
                MenuBahanEntity(
                    idMenu = 0,
                    namaBahan = namaBahan,
                    jumlah = jumlah,
                    satuan = satuan.ifEmpty { "pcs" },
                    hargaSatuan = 0
                )
            }
        }

        val app = application as CaterLinkApplication
        val idUser = app.sessionManager.idUser
        lifecycleScope.launch {
            app.menuRepository.saveMenu(idMenu, idUser, nama, harga, deskripsi, gambarUrl, bahan)
            toast(getString(R.string.menu_tersimpan))
            finish()
        }
    }

    private fun toast(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_ID = "extra_id_menu"
    }
}

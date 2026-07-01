package com.caterlink.app.ui.dapur

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.databinding.ActivityDetailMenuBinding
import com.caterlink.app.domain.model.MenuUiModel
import com.caterlink.app.util.Formatters
import kotlinx.coroutines.launch

class DetailMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailMenuBinding
    private val bahanAdapter = BahanMenuAdapter()
    private val idMenu: Long by lazy { intent.getLongExtra(EXTRA_ID, -1L) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvBahan.layoutManager = LinearLayoutManager(this)
        binding.rvBahan.adapter = bahanAdapter

        binding.btnBack.setOnClickListener { finish() }
        binding.btnEdit.setOnClickListener { openEdit() }
        binding.btnEditTop.setOnClickListener { openEdit() }
        binding.btnKalkulasi.setOnClickListener {
            KalkulasiBiayaBottomSheet.newInstance(idMenu, 1)
                .show(supportFragmentManager, "kalkulasi")
        }
    }

    override fun onResume() {
        super.onResume()
        loadMenu()
    }

    private fun loadMenu() {
        val repo = (application as CaterLinkApplication).menuRepository
        lifecycleScope.launch {
            val menu = repo.getMenu(idMenu) ?: return@launch
            render(menu)
        }
    }

    private fun render(menu: MenuUiModel) {
        binding.tvNama.text = menu.nama
        binding.tvHarga.text = Formatters.rupiah(menu.hargaPorsi)
        binding.tvDeskripsi.text = menu.deskripsi
        Glide.with(this)
            .load(menu.gambarUrl)
            .placeholder(R.drawable.bg_menu_placeholder)
            .error(R.drawable.bg_menu_placeholder)
            .centerCrop()
            .into(binding.imgMenu)
        bahanAdapter.submitList(menu.bahan)
    }

    private fun openEdit() {
        val intent = Intent(this, FormMenuActivity::class.java)
        intent.putExtra(FormMenuActivity.EXTRA_ID, idMenu)
        startActivity(intent)
    }

    companion object {
        const val EXTRA_ID = "extra_id_menu"
    }
}

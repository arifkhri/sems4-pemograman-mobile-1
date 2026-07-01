package com.caterlink.app.ui.pesanan

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.databinding.ActivityDetailPesananBinding
import com.caterlink.app.databinding.ItemEstimasiLineBinding
import com.caterlink.app.databinding.ItemOrderLineBinding
import com.caterlink.app.databinding.ItemStepBinding
import com.caterlink.app.domain.model.EstimasiItem
import com.caterlink.app.domain.model.ItemPesananUi
import com.caterlink.app.domain.model.PesananUiModel
import com.caterlink.app.domain.model.StatusPesanan
import com.caterlink.app.ui.dapur.KalkulasiBiayaBottomSheet
import com.caterlink.app.util.Formatters
import com.caterlink.app.util.WhatsAppHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DetailPesananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPesananBinding

    private val idPesanan: Long by lazy { intent.getLongExtra(EXTRA_ID, -1L) }

    private val viewModel: DetailPesananViewModel by lazy {
        val app = application as CaterLinkApplication
        androidx.lifecycle.ViewModelProvider(
            this,
            DetailPesananViewModel.Factory(app.pesananRepository, app.menuRepository, idPesanan)
        )[DetailPesananViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPesananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnUpdateStatus.setOnClickListener { viewModel.updateStatus() }
        binding.btnGenerateInvoice.setOnClickListener { viewModel.generateInvoice() }

        observe()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        state.pesanan?.let { render(it, state.estimasiBahan) }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is DetailPesananEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun render(pesanan: PesananUiModel, estimasi: List<EstimasiItem>) {
        bindBayarChip(pesanan.lunas)
        renderStepper(pesanan.status)

        binding.tvNoPesanan.text = getString(R.string.nomor_pesanan_format, pesanan.noPesanan)
        binding.tvNamaPelanggan.text = pesanan.namaPelanggan
        binding.tvNoWa.text = pesanan.noWaPelanggan
        binding.tvMetode.text = pesanan.metodePembayaran
        binding.tvTanggalKirim.text = pesanan.tanggalKirim
        binding.tvJamTiba.text = pesanan.jamTiba
        binding.tvAlamat.text = pesanan.alamatKirim

        binding.btnCall.setOnClickListener {
            WhatsAppHelper.call(this, pesanan.noWaPelanggan)
        }
        binding.btnWhatsapp.setOnClickListener {
            WhatsAppHelper.openChat(
                this,
                pesanan.noWaPelanggan,
                "Halo ${pesanan.namaPelanggan}, terkait pesanan ${pesanan.noPesanan}."
            )
        }

        // Catatan
        if (pesanan.catatan.isBlank()) {
            binding.labelCatatan.visibility = View.GONE
            binding.tvCatatan.visibility = View.GONE
        } else {
            binding.labelCatatan.visibility = View.VISIBLE
            binding.tvCatatan.visibility = View.VISIBLE
            binding.tvCatatan.text = "\"${pesanan.catatan}\""
        }

        renderItems(pesanan.items)
        renderEstimasi(estimasi)

        // Tombol aksi status dinamis
        val actionLabel = pesanan.status.nextActionLabel
        if (actionLabel == null) {
            binding.btnUpdateStatus.visibility = View.GONE
        } else {
            binding.btnUpdateStatus.visibility = View.VISIBLE
            binding.btnUpdateStatus.isEnabled = true
            binding.btnUpdateStatus.text = actionLabel
            val warna = when (pesanan.status.next) {
                StatusPesanan.KONFIRMASI -> R.color.status_empty
                StatusPesanan.MASAK -> R.color.status_pending
                StatusPesanan.KIRIM -> R.color.status_cooking
                StatusPesanan.SELESAI -> R.color.primary
                else -> R.color.primary
            }
            binding.btnUpdateStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, warna))
        }

        binding.btnKalkulasi.setOnClickListener {
            val first = pesanan.items.firstOrNull() ?: return@setOnClickListener
            KalkulasiBiayaBottomSheet
                .newInstance(first.idMenu, first.jumlahPorsi)
                .show(supportFragmentManager, "kalkulasi")
        }
    }

    private fun renderItems(items: List<ItemPesananUi>) {
        binding.containerItem.removeAllViews()
        items.forEach { item ->
            val row = ItemOrderLineBinding.inflate(layoutInflater, binding.containerItem, false)
            row.tvNamaMenu.text = item.namaMenu
            row.tvPorsi.text = getString(R.string.porsi_format, item.jumlahPorsi)
            row.tvSubtotal.text = Formatters.rupiah(item.subtotal)
            binding.containerItem.addView(row.root)
        }
    }

    private fun renderEstimasi(estimasi: List<EstimasiItem>) {
        binding.containerEstimasi.removeAllViews()
        estimasi.forEach { item ->
            val row = ItemEstimasiLineBinding.inflate(layoutInflater, binding.containerEstimasi, false)
            row.tvNamaBahan.text = item.nama
            row.tvNilai.text = Formatters.jumlahSatuan(item.totalJumlah, item.satuan)
            binding.containerEstimasi.addView(row.root)
        }
    }

    private fun bindBayarChip(lunas: Boolean) {
        binding.chipBayar.text = getString(if (lunas) R.string.bayar_lunas else R.string.bayar_belum)
        val textColor = if (lunas) R.color.paid else R.color.unpaid
        val bgColor = if (lunas) R.color.paid_bg else R.color.unpaid_bg
        binding.chipBayar.setTextColor(ContextCompat.getColor(this, textColor))
        binding.chipBayar.chipBackgroundColor =
            ColorStateList.valueOf(ContextCompat.getColor(this, bgColor))
    }

    private fun renderStepper(status: StatusPesanan) {
        val steps = listOf(
            Triple(binding.step1, StatusPesanan.EMPTY, R.drawable.ic_info),
            Triple(binding.step2, StatusPesanan.KONFIRMASI, R.drawable.ic_check),
            Triple(binding.step3, StatusPesanan.MASAK, R.drawable.ic_dapur),
            Triple(binding.step4, StatusPesanan.KIRIM, R.drawable.ic_delivery),
            Triple(binding.step5, StatusPesanan.SELESAI, R.drawable.ic_done_outline)
        )
        val currentIndex = status.stepIndex
        steps.forEachIndexed { index, (stepBinding, stepStatus, icon) ->
            val completed = index < currentIndex
            val active = index == currentIndex
            renderStep(stepBinding, stepStatus.stepLabel, icon, completed, active)
        }
    }

    private fun renderStep(
        step: ItemStepBinding,
        label: String,
        iconRes: Int,
        completed: Boolean,
        active: Boolean
    ) {
        step.stepLabel.text = label
        val circleColor: Int
        val iconColor: Int
        val labelColor: Int
        when {
            completed -> {
                circleColor = R.color.primary
                iconColor = R.color.on_primary
                labelColor = R.color.primary
                step.stepIcon.setImageResource(R.drawable.ic_check)
            }
            active -> {
                circleColor = R.color.status_cooking
                iconColor = R.color.on_primary
                labelColor = R.color.status_cooking
                step.stepIcon.setImageResource(iconRes)
            }
            else -> {
                circleColor = R.color.surface_container
                iconColor = R.color.on_surface_variant
                labelColor = R.color.on_surface_variant
                step.stepIcon.setImageResource(iconRes)
            }
        }
        step.stepIcon.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, circleColor))
        step.stepIcon.imageTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, iconColor))
        step.stepLabel.setTextColor(ContextCompat.getColor(this, labelColor))
        step.stepLabel.setTypeface(
            step.stepLabel.typeface,
            if (active) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
        )
    }

    companion object {
        const val EXTRA_ID = "extra_id_pesanan"
    }
}

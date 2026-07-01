package com.caterlink.app.ui.pesanan

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.caterlink.app.R
import com.caterlink.app.databinding.ItemPesananBinding
import com.caterlink.app.domain.model.PesananUiModel
import com.caterlink.app.domain.model.StatusPesanan
import com.caterlink.app.ui.StatusVisual
import com.caterlink.app.util.Formatters

class PesananAdapter(
    private val onClick: (PesananUiModel) -> Unit,
    private val onWhatsapp: (PesananUiModel) -> Unit,
    private val onAksi: (PesananUiModel) -> Unit,
    private val onToggleLunas: (PesananUiModel) -> Unit
) : ListAdapter<PesananUiModel, PesananAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemPesananBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PesananUiModel) {
            binding.model = item
            binding.executePendingBindings()

            val context = binding.root.context

            binding.chipStatus.text = StatusVisual.chipLabel(item.status)
            binding.chipStatus.setTextColor(
                ContextCompat.getColor(context, StatusVisual.chipTextColor(item.status))
            )
            binding.chipStatus.chipBackgroundColor =
                ColorStateList.valueOf(ContextCompat.getColor(context, StatusVisual.chipBgColor(item.status)))

            binding.chipBayar.text =
                context.getString(if (item.lunas) R.string.bayar_lunas else R.string.bayar_belum)
            binding.chipBayar.setTextColor(
                ContextCompat.getColor(context, if (item.lunas) R.color.paid else R.color.unpaid)
            )
            binding.chipBayar.chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, if (item.lunas) R.color.paid_bg else R.color.unpaid_bg)
            )

            binding.tvTotal.text = Formatters.rupiah(item.totalHarga)
            binding.tvMetode.text = "(${item.metodePembayaran})"

            binding.tvWaktuKirim.text =
                context.getString(R.string.waktu_pengiriman_format, item.waktuKirim)
            binding.tvWaktuKirim.setTextColor(
                ContextCompat.getColor(context, if (item.lunas) R.color.on_surface_variant else R.color.unpaid)
            )

            bindChipLunas(item)
            bindThumbnail(item)
            bindActionButton(item)

            binding.root.setOnClickListener { onClick(item) }
            binding.btnWhatsapp.setOnClickListener { onWhatsapp(item) }
            binding.btnAksi.setOnClickListener { onAksi(item) }
            binding.chipLunas.setOnClickListener {
                if (item.canMarkLunas) onToggleLunas(item)
            }
        }

        private fun bindChipLunas(item: PesananUiModel) {
            binding.chipLunas.isVisible = item.canMarkLunas
            if (!item.canMarkLunas) return

            val context = binding.root.context
            binding.chipLunas.text = context.getString(R.string.lunas)
            binding.chipLunas.setTextColor(ContextCompat.getColor(context, R.color.paid))
            binding.chipLunas.chipBackgroundColor =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.paid_bg))
            binding.chipLunas.chipStrokeColor =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.paid))
            binding.chipLunas.chipStrokeWidth = context.resources.displayMetrics.density
            binding.chipLunas.isChipIconVisible = false
        }

        private fun bindThumbnail(item: PesananUiModel) {
            Glide.with(binding.imgMenu)
                .load(item.gambarUrl)
                .placeholder(R.drawable.bg_menu_placeholder)
                .error(R.drawable.bg_menu_placeholder)
                .centerCrop()
                .into(binding.imgMenu)
        }

        private fun bindActionButton(item: PesananUiModel) {
            val context = binding.root.context
            val actionLabel = item.status.nextActionLabel
            binding.btnAksi.isVisible = actionLabel != null
            if (actionLabel != null) {
                binding.btnAksi.text = actionLabel
                val warna = when (item.status.next) {
                    StatusPesanan.KONFIRMASI -> R.color.primary
                    StatusPesanan.MASAK -> R.color.status_pending
                    StatusPesanan.KIRIM -> R.color.status_cooking
                    StatusPesanan.SELESAI -> R.color.primary
                    else -> R.color.primary
                }
                binding.btnAksi.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, warna))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPesananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<PesananUiModel>() {
            override fun areItemsTheSame(a: PesananUiModel, b: PesananUiModel) = a.id == b.id
            override fun areContentsTheSame(a: PesananUiModel, b: PesananUiModel) = a == b
        }
    }
}

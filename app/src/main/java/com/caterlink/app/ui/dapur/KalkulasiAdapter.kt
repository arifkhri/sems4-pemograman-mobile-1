package com.caterlink.app.ui.dapur

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.caterlink.app.databinding.ItemKalkulasiBinding
import com.caterlink.app.domain.model.EstimasiItem
import com.caterlink.app.util.Formatters

class KalkulasiAdapter :
    ListAdapter<EstimasiItem, KalkulasiAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemKalkulasiBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: EstimasiItem) {
            binding.tvNama.text = item.nama
            binding.tvRincian.text = Formatters.jumlahSatuan(item.totalJumlah, item.satuan)
            binding.tvBiaya.text = Formatters.rupiah(item.biaya)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKalkulasiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EstimasiItem>() {
            override fun areItemsTheSame(a: EstimasiItem, b: EstimasiItem) =
                a.nama == b.nama && a.satuan == b.satuan
            override fun areContentsTheSame(a: EstimasiItem, b: EstimasiItem) = a == b
        }
    }
}

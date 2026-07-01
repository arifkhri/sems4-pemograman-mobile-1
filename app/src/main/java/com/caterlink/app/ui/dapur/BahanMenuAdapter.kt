package com.caterlink.app.ui.dapur

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.caterlink.app.databinding.ItemBahanMenuBinding
import com.caterlink.app.domain.model.BahanUiModel
import com.caterlink.app.util.Formatters

class BahanMenuAdapter :
    ListAdapter<BahanUiModel, BahanMenuAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemBahanMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BahanUiModel) {
            binding.tvNamaBahan.text = item.nama
            binding.tvJumlah.text = Formatters.jumlahSatuan(item.jumlah, item.satuan)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBahanMenuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<BahanUiModel>() {
            override fun areItemsTheSame(a: BahanUiModel, b: BahanUiModel) =
                a.nama == b.nama && a.satuan == b.satuan
            override fun areContentsTheSame(a: BahanUiModel, b: BahanUiModel) = a == b
        }
    }
}

package com.caterlink.app.ui.keuangan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.caterlink.app.databinding.ItemMenuTerpopulerBinding
import com.caterlink.app.domain.model.MenuTerpopulerUi

class MenuTerpopulerAdapter :
    ListAdapter<MenuTerpopulerUi, MenuTerpopulerAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemMenuTerpopulerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MenuTerpopulerUi) {
            binding.tvNama.text = item.nama
            binding.tvKategori.text = binding.root.context.getString(
                com.caterlink.app.R.string.kategori_format,
                item.kategori
            )
            binding.tvJumlahPesanan.text = item.totalPorsi.toString()
            binding.imgIcon.setImageResource(item.iconRes)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMenuTerpopulerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MenuTerpopulerUi>() {
            override fun areItemsTheSame(a: MenuTerpopulerUi, b: MenuTerpopulerUi) = a.nama == b.nama
            override fun areContentsTheSame(a: MenuTerpopulerUi, b: MenuTerpopulerUi) = a == b
        }
    }
}

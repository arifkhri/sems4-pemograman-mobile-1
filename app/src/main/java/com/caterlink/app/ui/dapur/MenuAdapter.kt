package com.caterlink.app.ui.dapur

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.caterlink.app.R
import com.caterlink.app.databinding.ItemMenuBinding
import com.caterlink.app.domain.model.MenuUiModel
import com.caterlink.app.util.Formatters

class MenuAdapter(
    private val onClick: (MenuUiModel) -> Unit
) : ListAdapter<MenuUiModel, MenuAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MenuUiModel) {
            binding.model = item
            binding.executePendingBindings()
            binding.tvHarga.text = Formatters.rupiah(item.hargaPorsi)
            Glide.with(binding.imgMenu)
                .load(item.gambarUrl)
                .placeholder(R.drawable.bg_menu_placeholder)
                .error(R.drawable.bg_menu_placeholder)
                .centerCrop()
                .into(binding.imgMenu)
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MenuUiModel>() {
            override fun areItemsTheSame(a: MenuUiModel, b: MenuUiModel) = a.id == b.id
            override fun areContentsTheSame(a: MenuUiModel, b: MenuUiModel) = a == b
        }
    }
}

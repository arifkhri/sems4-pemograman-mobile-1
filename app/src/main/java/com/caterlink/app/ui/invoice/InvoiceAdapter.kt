package com.caterlink.app.ui.invoice

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.caterlink.app.databinding.ItemInvoiceBinding
import com.caterlink.app.domain.model.PesananUiModel
import com.caterlink.app.util.Formatters

class InvoiceAdapter(
    private val onClick: (PesananUiModel) -> Unit
) : ListAdapter<PesananUiModel, InvoiceAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemInvoiceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PesananUiModel) {
            binding.tvNomor.text = "INV/${item.noPesanan}"
            binding.tvPelanggan.text = item.namaPelanggan
            binding.tvTotal.text = Formatters.rupiah(item.totalHarga)
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInvoiceBinding.inflate(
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

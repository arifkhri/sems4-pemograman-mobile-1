package com.caterlink.app.ui.invoice

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.databinding.ActivityInvoiceBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class InvoiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInvoiceBinding
    private val adapter = InvoiceAdapter { pesanan ->
        Snackbar.make(
            binding.root,
            "Invoice INV/${pesanan.noPesanan} berhasil dibuat (PDF).",
            Snackbar.LENGTH_SHORT
        ).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.rvInvoice.layoutManager = LinearLayoutManager(this)
        binding.rvInvoice.adapter = adapter
        binding.btnUpgrade.setOnClickListener {
            Snackbar.make(binding.root, "Fitur upgrade segera hadir.", Snackbar.LENGTH_SHORT).show()
        }

        load()
    }

    private fun load() {
        val app = application as CaterLinkApplication
        lifecycleScope.launch {
            val premium = app.authRepository.currentUser()?.paket == "premium"
            if (!premium) {
                binding.lockedView.visibility = View.VISIBLE
                binding.contentView.visibility = View.GONE
                return@launch
            }
            binding.lockedView.visibility = View.GONE
            binding.contentView.visibility = View.VISIBLE
            val invoices = app.pesananRepository.getInvoices(app.sessionManager.idUser)
            adapter.submitList(invoices)
            binding.tvEmpty.visibility = if (invoices.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

package com.caterlink.app.ui.pesanan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.databinding.FragmentPesananBinding
import com.caterlink.app.util.WhatsAppHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PesananFragment : Fragment() {

    private var _binding: FragmentPesananBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PesananAdapter

    private val viewModel: PesananViewModel by viewModels {
        val app = requireActivity().application as CaterLinkApplication
        PesananViewModelFactory(app.pesananRepository, app.authRepository, app.sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFilter()
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }
        observe()
    }

    private fun setupRecyclerView() {
        adapter = PesananAdapter(
            onClick = { openDetail(it.id) },
            onWhatsapp = {
                WhatsAppHelper.openChat(
                    requireContext(),
                    it.noWaPelanggan,
                    "Halo ${it.namaPelanggan}, terkait pesanan ${it.noPesanan}."
                )
            },
            onAksi = { viewModel.advanceStatus(it) },
            onToggleLunas = { viewModel.toggleLunas(it) }
        )
        binding.rvPesanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPesanan.adapter = adapter
    }

    private fun setupFilter() {
        binding.chipFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                binding.chipPerluDiproses.id -> PesananFilter.PERLU_DIPROSES
                binding.chipSedangMasak.id -> PesananFilter.SEDANG_MASAK
                else -> PesananFilter.SEMUA
            }
            viewModel.setFilter(filter)
        }
    }

    private fun observe() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        adapter.submitList(state.pesanan)
                        binding.tvEmpty.visibility =
                            if (state.pesanan.isEmpty() && !state.isLoading) View.VISIBLE else View.GONE
                        binding.cardKuota.visibility =
                            if (state.tampilkanBannerKuota) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is PesananEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun openDetail(idPesanan: Long) {
        val intent = Intent(requireContext(), DetailPesananActivity::class.java)
        intent.putExtra(DetailPesananActivity.EXTRA_ID, idPesanan)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshKuota()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

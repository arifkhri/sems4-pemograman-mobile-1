package com.caterlink.app.ui.keuangan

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
import com.caterlink.app.R
import com.caterlink.app.databinding.FragmentKeuanganBinding
import com.caterlink.app.domain.model.LaporanUiModel
import com.caterlink.app.util.Formatters
import kotlinx.coroutines.launch

class KeuanganFragment : Fragment() {

    private var _binding: FragmentKeuanganBinding? = null
    private val binding get() = _binding!!

    private val adapter = MenuTerpopulerAdapter()

    private val viewModel: KeuanganViewModel by viewModels {
        val app = requireActivity().application as CaterLinkApplication
        KeuanganViewModel.Factory(app.keuanganRepository, app.authRepository, app.sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKeuanganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvPopuler.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPopuler.adapter = adapter

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    state.laporan?.let { render(it) }
                }
            }
        }

        viewModel.load()
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    private fun render(laporan: LaporanUiModel) {
        binding.tvTotalPendapatan.text = Formatters.rupiah(laporan.totalPendapatan)
        val sign = if (laporan.pertumbuhanPersen >= 0) "+" else ""
        binding.tvPertumbuhan.text =
            getString(R.string.pertumbuhan_format, sign, laporan.pertumbuhanPersen)
        binding.chartTren.setData(laporan.trenBulanan)
        adapter.submitList(laporan.menuTerpopuler)
        binding.tvEmpty.visibility =
            if (laporan.menuTerpopuler.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

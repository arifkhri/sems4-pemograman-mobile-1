package com.caterlink.app.ui.dapur

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.caterlink.app.CaterLinkApplication
import com.caterlink.app.R
import com.caterlink.app.databinding.BottomsheetKalkulasiBinding
import com.caterlink.app.domain.model.Wilayah
import com.caterlink.app.util.Formatters
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class KalkulasiBiayaBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomsheetKalkulasiBinding? = null
    private val binding get() = _binding!!

    private val adapter = KalkulasiAdapter()
    private var idMenu: Long = -1L
    private var wilayah: Wilayah = Wilayah.JAKARTA

    override fun getTheme(): Int = R.style.Theme_CaterLink_BottomSheet

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetKalkulasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        idMenu = arguments?.getLong(ARG_ID_MENU) ?: -1L
        val initialPorsi = arguments?.getInt(ARG_PORSI) ?: 1

        binding.rvRincian.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRincian.adapter = adapter

        binding.etPorsi.setText(initialPorsi.toString())

        val wilayahAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            Wilayah.labels
        )
        binding.dropdownWilayah.setAdapter(wilayahAdapter)
        binding.dropdownWilayah.setText(wilayah.label, false)
        binding.dropdownWilayah.setOnItemClickListener { _, _, position, _ ->
            wilayah = Wilayah.fromLabel(Wilayah.labels[position])
            hitung()
        }

        binding.etPorsi.addTextChangedListener { hitung() }

        hitung()
    }

    private fun hitung() {
        val porsi = binding.etPorsi.text?.toString()?.toIntOrNull() ?: 1
        val repo = (requireActivity().application as CaterLinkApplication).menuRepository
        lifecycleScope.launch {
            val estimasi = repo.hitungEstimasi(idMenu, porsi, wilayah) ?: return@launch
            adapter.submitList(estimasi.items)
            binding.tvTotal.text = Formatters.rupiah(estimasi.totalBiaya)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ID_MENU = "arg_id_menu"
        private const val ARG_PORSI = "arg_porsi"

        fun newInstance(idMenu: Long, porsi: Int): KalkulasiBiayaBottomSheet =
            KalkulasiBiayaBottomSheet().apply {
                arguments = Bundle().apply {
                    putLong(ARG_ID_MENU, idMenu)
                    putInt(ARG_PORSI, porsi)
                }
            }
    }
}

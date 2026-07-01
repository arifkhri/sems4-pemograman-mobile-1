package com.caterlink.app.ui.dapur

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
import com.caterlink.app.databinding.FragmentDapurBinding
import kotlinx.coroutines.launch

class DapurFragment : Fragment() {

    private var _binding: FragmentDapurBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MenuAdapter

    private val viewModel: DapurViewModel by viewModels {
        val app = requireActivity().application as CaterLinkApplication
        DapurViewModel.Factory(app.menuRepository, app.sessionManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDapurBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = MenuAdapter { openDetail(it.id) }
        binding.rvMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMenu.adapter = adapter

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(requireContext(), FormMenuActivity::class.java))
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.menu)
                    binding.tvEmpty.visibility =
                        if (state.menu.isEmpty() && !state.isLoading) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun openDetail(idMenu: Long) {
        val intent = Intent(requireContext(), DetailMenuActivity::class.java)
        intent.putExtra(DetailMenuActivity.EXTRA_ID, idMenu)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

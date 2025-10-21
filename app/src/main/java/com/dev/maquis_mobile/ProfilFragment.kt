package com.dev.maquis_mobile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.dev.maquis_mobile.databinding.FragmentProfilBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfilViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Observer les données du ViewModel et mettre à jour l'UI
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.nombreCommandes.collectLatest { nb ->
                binding.textCommandes.text = nb.toString()
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.recettes.collectLatest { total ->
                binding.textRecettes.text = String.format("%.0f FCFA", total)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.tablesOccupees.collectLatest { nb ->
                binding.textTablesOccupees.text = nb.toString()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
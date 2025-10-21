package com.dev.maquis_mobile.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.maquis_mobile.BoissonAdapter
import com.dev.maquis_mobile.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Utilisation du ViewModel avec injection Hilt
    private val homeViewModel: HomeViewModel by viewModels()
    private val numberFormat = NumberFormat.getNumberInstance(Locale.FRANCE)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeStatistiques()
        observeBoissons()
    }

    private fun setupRecyclerView() {
        val adapter = BoissonAdapter { boisson ->
            // Gérer le clic sur une boisson si nécessaire (ex: voir détails)
        }
        binding.recyclerViewProducts.adapter = adapter
        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeStatistiques() {
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.dashboardStats.collectLatest { stats ->
                // Mise à jour du revenu du jour avec animation
                binding.tvRevenuValue.text = "${numberFormat.format(stats.revenuDuJour)} FCFA"

                // Mise à jour des unités vendues
                binding.tvUnitsValue.text = "${stats.unitesVendues}"

                // Mise à jour des commandes du jour
                binding.tvCommandesValue.text = "${stats.nombreCommandes}"

                // Mise à jour du revenu total
                binding.tvRevenuTotalValue.text = "${numberFormat.format(stats.revenuTotal)} FCFA"

                // Mise à jour du stock total
                binding.tvStockTotalValue.text = "${stats.stockTotal}"

                // Mise à jour des produits en rupture avec couleur d'alerte
                binding.tvProduitsRuptureValue.text = "${stats.produitsEnRupture}"

                // Changer la couleur si des produits sont en rupture
                if (stats.produitsEnRupture > 0) {
                    binding.tvProduitsRuptureValue.setTextColor(
                        resources.getColor(android.R.color.holo_red_dark, null)
                    )
                } else {
                    binding.tvProduitsRuptureValue.setTextColor(
                        resources.getColor(android.R.color.holo_green_dark, null)
                    )
                }
            }
        }
    }

    private fun observeBoissons() {
        homeViewModel.toutesLesBoissons.observe(viewLifecycleOwner) { boissons ->
            boissons?.let {
                (binding.recyclerViewProducts.adapter as? BoissonAdapter)?.submitList(it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
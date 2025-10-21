package com.dev.maquis_mobile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dev.maquis_mobile.ServeuseBoissonsDisponiblesAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ServeuseCommandesFragment : Fragment() {
    private val sharedViewModel: ServeuseSharedViewModel by activityViewModels()
    private lateinit var adapter: ServeuseBoissonsDisponiblesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_serveuse_commandes, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewServeuseCommandes)
        adapter = ServeuseBoissonsDisponiblesAdapter(emptyList()) { boisson ->
            sharedViewModel.ajouterAuPanier(boisson)
            Toast.makeText(requireContext(), "Ajouté au panier: ${boisson.nom}", Toast.LENGTH_SHORT).show()
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observer la liste des boissons en base
        viewLifecycleOwner.lifecycleScope.launch {
            sharedViewModel.boissons.collectLatest { boissons ->
                adapter = ServeuseBoissonsDisponiblesAdapter(boissons) { boisson ->
                    sharedViewModel.ajouterAuPanier(boisson)
                    Toast.makeText(requireContext(), "Ajouté au panier: ${boisson.nom}", Toast.LENGTH_SHORT).show()
                }
                recyclerView.adapter = adapter
            }
        }
        return view
    }
}

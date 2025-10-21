package com.dev.maquis_mobile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ServeusePanierFragment : Fragment() {
    private val sharedViewModel: ServeuseSharedViewModel by activityViewModels()
    private lateinit var adapter: ServeusePanierAdapter
    private lateinit var tvNbArticles: TextView
    private lateinit var tvTotalPanier: TextView
    private lateinit var emptyPanierLayout: LinearLayout
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_serveuse_panier, container, false)

        // Initialiser les vues
        recyclerView = view.findViewById(R.id.recyclerViewServeusePanier)
        val btnValider = view.findViewById<MaterialButton>(R.id.btnValiderPanierServeuse)
        tvNbArticles = view.findViewById(R.id.tvNbArticles)
        tvTotalPanier = view.findViewById(R.id.tvTotalPanier)
        emptyPanierLayout = view.findViewById(R.id.emptyPanierLayout)

        // Configurer l'adapter avec les callbacks
        adapter = ServeusePanierAdapter(
            panierItems = emptyList(),
            onAugmenter = { item ->
                sharedViewModel.ajouterAuPanier(item.boisson)
            },
            onDiminuer = { item ->
                sharedViewModel.diminuerQuantite(item.boisson)
            },
            onSupprimer = { item ->
                sharedViewModel.supprimerDuPanier(item.boisson)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observer le panier partagé
        viewLifecycleOwner.lifecycleScope.launch {
            sharedViewModel.panier.collectLatest { panier ->
                adapter.updatePanier(panier)
                updateUI(panier)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            sharedViewModel.validationResult.collectLatest { result ->
                when (result) {
                    is ValidationResult.Success -> {
                        Toast.makeText(requireContext(), "✓ Commande validée avec succès!", Toast.LENGTH_LONG).show()
                        sharedViewModel.resetValidationResult()
                    }
                    is ValidationResult.StockInsuffisant -> {
                        afficherErreurStock(result.boissons)
                        sharedViewModel.resetValidationResult()
                    }
                    is ValidationResult.Error -> {
                        Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                        sharedViewModel.resetValidationResult()
                    }
                    null -> {}
                }
            }
        }
        btnValider.setOnClickListener {
            if (sharedViewModel.panier.value.isEmpty()) {
                Toast.makeText(requireContext(), "Aucun produit dans le panier", Toast.LENGTH_SHORT).show()
            } else {
                afficherRecapitulatif()
            }
        }

        return view
    }

    private fun afficherRecapitulatif() {
        val panier = sharedViewModel.panier.value
        val total = panier.sumOf { it.boisson.prix * it.quantite }
        val message = panier.joinToString("\n") {
            "${it.boisson.nom} x${it.quantite}  -  ${it.boisson.prix * it.quantite} FCFA"
        } + "\n\nTotal : $total FCFA"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Récapitulatif de la commande")
            .setMessage(message)
            .setPositiveButton("Valider") { _, _ ->
                sharedViewModel.validerCommande()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun afficherErreurStock(boissons: List<String>) {
        val message = "Stock insuffisant pour:\n\n${boissons.joinToString("\n")}"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("⚠️ Stock insuffisant")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun updateUI(panier: List<PanierItem>) {
        if (panier.isEmpty()) {
            emptyPanierLayout.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvNbArticles.text = "0 article"
            tvTotalPanier.text = "0 FCFA"
        } else {
            emptyPanierLayout.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE

            val nbArticles = panier.sumOf { it.quantite }
            tvNbArticles.text = if (nbArticles > 1) "$nbArticles articles" else "$nbArticles article"

            val total = panier.sumOf { it.boisson.prix * it.quantite }
            tvTotalPanier.text = "$total FCFA"
        }
    }
}

package com.dev.maquis_mobile

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.dev.maquis_mobile.databinding.ItemBoissonCommandeBinding
import com.dev.maquis_mobile.CommandeViewModel

class CommandeAdapter(private val viewModel: CommandeViewModel) : ListAdapter<Boisson, CommandeAdapter.BoissonViewHolder>(BoissonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val binding = ItemBoissonCommandeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoissonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        val boisson = getItem(position)
        holder.bind(boisson, viewModel)

        // Rendre l'item cliquable pour la modification
        holder.itemView.setOnClickListener {
            android.widget.Toast.makeText(holder.itemView.context, "Clic sur ${boisson.nom}", android.widget.Toast.LENGTH_SHORT).show()
            val context = holder.itemView.context
            val intent = Intent(context, AddEditBoissonActivity::class.java).apply {
                putExtra("boissonId", boisson.id)
            }
            context.startActivity(intent)
        }
    }

    class BoissonViewHolder(private val binding: ItemBoissonCommandeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(boisson: Boisson, viewModel: CommandeViewModel) {
            binding.tvBoissonNom.text = boisson.nom
            binding.tvBoissonPrix.text = "${boisson.prix} FCFA"

            // Charger l'image avec Coil
            binding.ivBoissonImage.load(boisson.imagePath) {
                placeholder(R.drawable.ic_placeholder_image) // Image en attendant le chargement
                error(R.drawable.ic_placeholder_image) // Image en cas d'erreur
            }

            // Logique pour les boutons + et -
            binding.btnPlus.setOnClickListener { viewModel.augmenterQuantite(boisson) }
            binding.btnMoins.setOnClickListener { viewModel.diminuerQuantite(boisson) }

            // Observer la quantité depuis le ViewModel
            viewModel.quantites.observeForever { quantites ->
                val quantite = quantites[boisson.id] ?: 0
                binding.tvQuantite.text = quantite.toString()
            }
        }
    }
}

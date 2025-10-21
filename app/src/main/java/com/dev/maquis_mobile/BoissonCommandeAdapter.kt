package com.dev.maquis_mobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dev.maquis_mobile.databinding.ItemBoissonCommandeBinding

class BoissonCommandeAdapter(
    private val onQuantiteChange: (Boisson, Int) -> Unit
) : ListAdapter<Pair<Boisson, Int>, BoissonCommandeAdapter.BoissonCommandeViewHolder>(BoissonCommandeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonCommandeViewHolder {
        val binding = ItemBoissonCommandeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoissonCommandeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoissonCommandeViewHolder, position: Int) {
        val (boisson, quantite) = getItem(position)
        holder.bind(boisson, quantite)
    }

    inner class BoissonCommandeViewHolder(private val binding: ItemBoissonCommandeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(boisson: Boisson, quantite: Int) {
            binding.tvBoissonNom.text = boisson.nom
            binding.tvBoissonPrix.text = "${boisson.prix} FCFA"
            binding.tvQuantite.text = quantite.toString()

            binding.btnPlus.setOnClickListener {
                val nouvelleQuantite = quantite + 1
                onQuantiteChange(boisson, nouvelleQuantite)
            }

            binding.btnMoins.setOnClickListener {
                if (quantite > 0) {
                    val nouvelleQuantite = quantite - 1
                    onQuantiteChange(boisson, nouvelleQuantite)
                }
            }
        }
    }
}

class BoissonCommandeDiffCallback : DiffUtil.ItemCallback<Pair<Boisson, Int>>() {
    override fun areItemsTheSame(oldItem: Pair<Boisson, Int>, newItem: Pair<Boisson, Int>): Boolean {
        return oldItem.first.id == newItem.first.id
    }

    override fun areContentsTheSame(oldItem: Pair<Boisson, Int>, newItem: Pair<Boisson, Int>): Boolean {
        return oldItem == newItem
    }
}
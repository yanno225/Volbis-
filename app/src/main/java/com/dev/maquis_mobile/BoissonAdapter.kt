package com.dev.maquis_mobile

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.ItemBoissonBinding

class BoissonAdapter(
    private val onItemClick: (Boisson) -> Unit
) : ListAdapter<Boisson, BoissonAdapter.BoissonViewHolder>(BoissonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val binding = ItemBoissonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoissonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        val boisson = getItem(position)
        holder.bind(boisson)
        holder.itemView.setOnClickListener {
            onItemClick(boisson)
        }
    }

    inner class BoissonViewHolder(private val binding: ItemBoissonBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(boisson: Boisson) {
            binding.tvBoissonNom.text = boisson.nom
            binding.tvBoissonFormat.text = "Format: ${boisson.format}"
            binding.tvBoissonStock.text = "Stock: ${boisson.quantite} unités"
            binding.tvBoissonPrix.text = boisson.prix.toString()

            // Chargement de l'image avec Glide
            if (!boisson.imagePath.isNullOrEmpty()) {
                Glide.with(binding.ivBoissonImage.context)
                    .load(Uri.parse(boisson.imagePath))
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .centerCrop()
                    .into(binding.ivBoissonImage)
            } else {
                // Afficher le fond gris avec icône pour signifier l'image manquante
                binding.ivBoissonImage.setImageResource(R.drawable.bg_image_missing)
            }
        }
    }
}

class BoissonDiffCallback : DiffUtil.ItemCallback<Boisson>() {
    override fun areItemsTheSame(oldItem: Boisson, newItem: Boisson): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Boisson, newItem: Boisson): Boolean {
        return oldItem == newItem
    }
}
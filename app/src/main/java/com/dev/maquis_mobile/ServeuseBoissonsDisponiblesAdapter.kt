package com.dev.maquis_mobile

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.ItemBoissonServeuseBinding

class ServeuseBoissonsDisponiblesAdapter(
    private val boissons: List<Boisson>,
    private val onAddToCart: (Boisson) -> Unit
) : RecyclerView.Adapter<ServeuseBoissonsDisponiblesAdapter.BoissonViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val binding = ItemBoissonServeuseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoissonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        holder.bind(boissons[position], onAddToCart)
    }

    override fun getItemCount(): Int = boissons.size

    class BoissonViewHolder(private val binding: ItemBoissonServeuseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(boisson: Boisson, onAddToCart: (Boisson) -> Unit) {
            binding.tvNomBoisson.text = boisson.nom
            binding.tvPrixBoisson.text = "${boisson.prix} FCFA"
            binding.tvQuantiteBoisson.text = ""

            // Chargement de l'image avec Glide
            if (!boisson.imagePath.isNullOrEmpty()) {
                Glide.with(binding.ivBoissonImage.context)
                    .load(Uri.parse(boisson.imagePath))
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .into(binding.ivBoissonImage)
            } else {
                binding.ivBoissonImage.setImageResource(R.drawable.bg_image_missing)
            }

            binding.btnAjouterPanier.setOnClickListener { onAddToCart(boisson) }
        }
    }
}

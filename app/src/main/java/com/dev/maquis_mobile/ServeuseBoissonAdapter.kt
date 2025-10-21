package com.dev.maquis_mobile

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.ItemBoissonServeuseBinding

class ServeuseBoissonAdapter(
    private val items: List<PanierItem>,
    private val onAddToCart: (Boisson) -> Unit
) : RecyclerView.Adapter<ServeuseBoissonAdapter.BoissonViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val binding = ItemBoissonServeuseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoissonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        holder.bind(items[position], onAddToCart)
    }

    override fun getItemCount(): Int = items.size

    class BoissonViewHolder(private val binding: ItemBoissonServeuseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PanierItem, onAddToCart: (Boisson) -> Unit) {
            binding.tvNomBoisson.text = item.boisson.nom
            binding.tvPrixBoisson.text = "${item.boisson.prix} FCFA"
            binding.tvQuantiteBoisson.text = "Stock: ${item.boisson.quantite}"

            // Chargement de l'image avec Glide
            if (!item.boisson.imagePath.isNullOrEmpty()) {
                Glide.with(binding.ivBoissonImage.context)
                    .load(Uri.parse(item.boisson.imagePath))
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .centerCrop()
                    .into(binding.ivBoissonImage)
            } else {
                binding.ivBoissonImage.setImageResource(R.drawable.bg_image_missing)
            }

            binding.btnAjouterPanier.setOnClickListener { onAddToCart(item.boisson) }
        }
    }
}

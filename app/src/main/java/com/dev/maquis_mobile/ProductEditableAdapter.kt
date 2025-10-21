package com.dev.maquis_mobile

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.ItemProductEditableBinding

class ProductEditableAdapter(
    private var produits: List<Boisson>,
    private val onEditClick: (Boisson) -> Unit,
    private val onImageEditClick: (Boisson) -> Unit
) : RecyclerView.Adapter<ProductEditableAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductEditableBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductEditableBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val produit = produits[position]
        holder.binding.apply {
            tvProductName.text = produit.nom
            tvProductPrice.text = holder.itemView.context.getString(R.string.price_format, produit.prix)
            tvProductQuantity.text = holder.itemView.context.getString(R.string.stock_format, produit.quantite)

            // Chargement de l'image avec fond pour image manquante
            if (!produit.imagePath.isNullOrEmpty()) {
                Glide.with(ivProductImage.context)
                    .load(Uri.parse(produit.imagePath))
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .into(ivProductImage)
            } else {
                // Afficher un fond gris avec icône pour signifier l'image manquante
                ivProductImage.setImageResource(R.drawable.bg_image_missing)
            }

            // Clic sur le bouton d'édition d'image
            ivEditImage.setOnClickListener { onImageEditClick(produit) }
            // Clic sur la carte pour éditer le produit
            root.setOnClickListener { onEditClick(produit) }
        }
    }

    override fun getItemCount(): Int = produits.size

    fun updateList(newList: List<Boisson>) {
        produits = newList
        notifyDataSetChanged()
    }
}

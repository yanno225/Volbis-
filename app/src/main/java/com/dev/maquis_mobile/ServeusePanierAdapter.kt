package com.dev.maquis_mobile

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton

class ServeusePanierAdapter(
    private var panierItems: List<PanierItem>,
    private val onAugmenter: (PanierItem) -> Unit,
    private val onDiminuer: (PanierItem) -> Unit,
    private val onSupprimer: (PanierItem) -> Unit
) : RecyclerView.Adapter<ServeusePanierAdapter.PanierViewHolder>() {

    class PanierViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivBoissonImagePanier: ImageView = itemView.findViewById(R.id.ivBoissonImagePanier)
        val tvNomProduit: TextView = itemView.findViewById(R.id.tvNomProduitPanier)
        val tvPrixProduit: TextView = itemView.findViewById(R.id.tvPrixProduitPanier)
        val tvQuantitePanier: TextView = itemView.findViewById(R.id.tvQuantitePanier)
        val tvQuantiteAffichage: TextView = itemView.findViewById(R.id.tvQuantiteAffichage)
        val btnDiminuer: MaterialButton = itemView.findViewById(R.id.btnDiminuer)
        val btnAugmenter: MaterialButton = itemView.findViewById(R.id.btnAugmenter)
        val btnSupprimer: MaterialButton = itemView.findViewById(R.id.btnSupprimerPanier)

        fun bind(
            item: PanierItem,
            onAugmenter: (PanierItem) -> Unit,
            onDiminuer: (PanierItem) -> Unit,
            onSupprimer: (PanierItem) -> Unit
        ) {
            tvNomProduit.text = item.boisson.nom
            tvPrixProduit.text = "${item.boisson.prix} FCFA"
            tvQuantitePanier.text = "Qté: ${item.quantite}"
            tvQuantiteAffichage.text = "${item.quantite}"

            // Chargement de l'image avec Glide
            if (!item.boisson.imagePath.isNullOrEmpty()) {
                Glide.with(ivBoissonImagePanier.context)
                    .load(Uri.parse(item.boisson.imagePath))
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .centerCrop()
                    .into(ivBoissonImagePanier)
            } else {
                ivBoissonImagePanier.setImageResource(R.drawable.bg_image_missing)
            }

            btnAugmenter.setOnClickListener {
                onAugmenter(item)
            }

            btnDiminuer.setOnClickListener {
                onDiminuer(item)
            }

            btnSupprimer.setOnClickListener {
                onSupprimer(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_panier, parent, false)
        return PanierViewHolder(view)
    }

    override fun onBindViewHolder(holder: PanierViewHolder, position: Int) {
        holder.bind(panierItems[position], onAugmenter, onDiminuer, onSupprimer)
    }

    override fun getItemCount() = panierItems.size

    fun updatePanier(newPanier: List<PanierItem>) {
        panierItems = newPanier
        notifyDataSetChanged()
    }
}

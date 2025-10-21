package com.dev.maquis_mobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VenteAdapter(private var ventes: List<Vente>) : RecyclerView.Adapter<VenteAdapter.VenteViewHolder>() {
    class VenteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNom: TextView = view.findViewById(R.id.tvVenteNom)
        val tvDate: TextView = view.findViewById(R.id.tvVenteDate)
        val tvTotal: TextView = view.findViewById(R.id.tvVenteTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VenteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_vente, parent, false)
        return VenteViewHolder(view)
    }

    override fun onBindViewHolder(holder: VenteViewHolder, position: Int) {
        val vente = ventes[position]
        holder.tvNom.text = vente.nomProduit
        holder.tvDate.text = vente.date
        holder.tvTotal.text = "${vente.prixTotal} FCFA"
    }

    override fun getItemCount() = ventes.size

    fun updateVentes(newVentes: List<Vente>) {
        ventes = newVentes
        notifyDataSetChanged()
    }
}

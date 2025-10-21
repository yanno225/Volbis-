package com.dev.maquis_mobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dev.maquis_mobile.databinding.ItemCommandeBinding

class CommandListAdapter(private val commandes: List<Commande>) : RecyclerView.Adapter<CommandListAdapter.CommandeViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommandeViewHolder {
        val binding = ItemCommandeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommandeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommandeViewHolder, position: Int) {
        holder.bind(commandes[position])
    }

    override fun getItemCount(): Int = commandes.size

    class CommandeViewHolder(private val binding: ItemCommandeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(commande: Commande) {
            binding.tvTableNum.text = commande.tableNum
            binding.tvCommandeDate.text = commande.date.toString()
            binding.tvCommandeTotal.text = "Total: ${commande.total} FCFA"
            binding.tvStatus.text = commande.status.name
        }
    }
}

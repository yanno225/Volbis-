package com.dev.maquis_mobile

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class StockActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etMarque: EditText
    private lateinit var etFormat: EditText
    private lateinit var etPrix: EditText
    private lateinit var tvBoissonNom: TextView
    private lateinit var tvBoissonInfos: TextView
    private lateinit var btnAjouter: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var boissonAdapter: BoissonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.stock)

        dbHelper = DatabaseHelper(this)
        initViews()
        setupRecyclerView()

        btnAjouter.setOnClickListener {
            ajouterBoisson()
        }
    }

    override fun onResume() {
        super.onResume()
        // Charger les boissons chaque fois que l'activité redevient active
        chargerBoissons()
    }

    private fun initViews() {
        etMarque = findViewById(R.id.etMarque)
        etFormat = findViewById(R.id.etFormat)
        etPrix = findViewById(R.id.etPrix)
        tvBoissonNom = findViewById(R.id.tvBoissonNom)
        tvBoissonInfos = findViewById(R.id.tvBoissonInfos)
        btnAjouter = findViewById(R.id.btnAjouter)
        recyclerView = findViewById(R.id.recyclerViewBoissons)
    }

    private fun setupRecyclerView() {
        boissonAdapter = BoissonAdapter { boisson ->
            afficherDetailsBoisson(boisson)
        }
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@StockActivity)
            adapter = boissonAdapter
        }
    }

    private fun chargerBoissons() {
        val boissons = dbHelper.getAllBoissons()
        boissonAdapter.submitList(boissons)

        // Afficher la dernière boisson ajoutée
        val derniereBoisson = dbHelper.getDerniereBoisson()
        afficherDetailsBoisson(derniereBoisson)
    }

    private fun ajouterBoisson() {
        val marque = etMarque.text.toString().trim()
        val format = etFormat.text.toString().trim()
        val prixText = etPrix.text.toString().trim()

        if (marque.isEmpty() || format.isEmpty() || prixText.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        val prix = prixText.toIntOrNull()
        if (prix == null || prix <= 0) {
            Toast.makeText(this, "Prix invalide", Toast.LENGTH_SHORT).show()
            return
        }

        val id = dbHelper.insertBoisson(marque, format, prix)
        if (id != -1L) {
            Toast.makeText(this, "Boisson ajoutée avec succès!", Toast.LENGTH_SHORT).show()
            etMarque.text.clear()
            etFormat.text.clear()
            etPrix.text.clear()
            chargerBoissons() // Recharger la liste après l'ajout
        } else {
            Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
        }
    }

    private fun afficherDetailsBoisson(boisson: Boisson?) {
        if (boisson != null) {
            tvBoissonNom.text = boisson.nom
            tvBoissonInfos.text = "Format: ${boisson.format} | Prix: ${boisson.prix} FCFA | Stock: ${boisson.quantite}"
        }
    }
}
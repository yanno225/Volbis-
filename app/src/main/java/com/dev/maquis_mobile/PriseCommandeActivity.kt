package com.dev.maquis_mobile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class PriseCommandeActivity : AppCompatActivity() {

    private lateinit var etTableNum: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnValider: Button
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prise_commande)

        // Initialiser les vues
        initViews()

        // Gérer le bouton retour de la toolbar
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar_prise_commande)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        // ... Le reste de votre logique pour la prise de commande ...
    }

    private fun initViews() {
        // Ces ID existent maintenant dans R.layout.activity_prise_commande
        etTableNum = findViewById(R.id.etTableNum)
        recyclerView = findViewById(R.id.recyclerViewBoissons)
        btnValider = findViewById(R.id.btnValiderCommande)
        tvTotal = findViewById(R.id.tvTotalCommande)
    }
}

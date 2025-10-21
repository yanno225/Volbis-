package com.dev.maquis_mobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ProductListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BoissonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        dbHelper = DatabaseHelper(this)

        recyclerView = findViewById(R.id.recyclerViewProducts)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val boissons = dbHelper.getAllBoissons()
        adapter = BoissonAdapter { boisson ->
            // Action au clic sur une boisson (par exemple, afficher un Toast ou ouvrir un détail)
            // Vous pouvez laisser vide si aucune action n'est souhaitée
        }
        adapter.submitList(boissons)
        recyclerView.adapter = adapter
    }
}
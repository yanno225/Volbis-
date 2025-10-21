package com.dev.maquis_mobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class HistoriqueActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La ligne enableEdgeToEdge() peut entrer en conflit avec la Toolbar.
        // Il est souvent préférable de la supprimer quand on gère sa propre Toolbar.
        // enableEdgeToEdge()
        setContentView(R.layout.activity_historique)

        // 2. RÉCUPÉRER LA TOOLBAR PAR SON ID
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar_historique)

        // 3. DÉFINIR L'ACTION DU BOUTON DE NAVIGATION (LA FLÈCHE)
        toolbar.setNavigationOnClickListener {
            // L'appel à finish() ferme l'activité actuelle et retourne à la précédente.
            finish()
        }

        // Le code pour gérer les insets (marges de la barre de statut)
        // n'est plus nécessaire car la Toolbar gère déjà cet espace.
        /*
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        */
    }
}
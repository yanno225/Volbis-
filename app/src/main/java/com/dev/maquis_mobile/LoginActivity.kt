package com.dev.maquis_mobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {
    companion object {
        private const val DEFAULT_USERNAME = "volbis"
        private const val DEFAULT_PASSWORD = "azerty"
        private const val SERVEUSE_USERNAME = "antoinette"
        private const val SERVEUSE_PASSWORD = "Antoinette00"
    }

    private lateinit var editTextName: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText
    private lateinit var buttonLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.page_connexion)

        editTextName = findViewById(R.id.editTextName)
        editTextPassword = findViewById(R.id.editTextPassword)
        buttonLogin = findViewById(R.id.buttonLogin)

        buttonLogin.setOnClickListener { login() }
    }

    private fun login() {
        val username = editTextName.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un nom et un mot de passe", Toast.LENGTH_SHORT).show()
            return
        }

        when {
            username == DEFAULT_USERNAME && password == DEFAULT_PASSWORD -> {
                Toast.makeText(this, "Connexion réussie (Gérant)", Toast.LENGTH_SHORT).show()
                // Rediriger vers l'écran PIN au lieu de MainActivity
                val intent = Intent(this, PinActivity::class.java)
                intent.putExtra("PIN_ATTENDU", "1234") // À rendre dynamique si besoin
                startActivity(intent)
                finish()
            }
            username == SERVEUSE_USERNAME && password == SERVEUSE_PASSWORD -> {
                Toast.makeText(this, "Connexion réussie (Serveuse)", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ServeuseActivity::class.java))
                finish()
            }
            else -> {
                Toast.makeText(this, "Nom d'utilisateur ou mot de passe incorrect", Toast.LENGTH_LONG).show()
            }
        }
    }
}

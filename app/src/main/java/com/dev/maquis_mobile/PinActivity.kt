package com.dev.maquis_mobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PinActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin)

        // Passer le PIN attendu à PinFragment
        val pinAttendu = intent.getStringExtra("PIN_ATTENDU") ?: "1234"
        if (savedInstanceState == null) {
            val fragment = PinFragment().apply {
                arguments = Bundle().apply { putString("PIN_ATTENDU", pinAttendu) }
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.pinFragmentContainer, fragment)
                .commit()
        }
    }
}

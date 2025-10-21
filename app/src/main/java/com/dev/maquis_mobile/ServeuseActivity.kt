package com.dev.maquis_mobile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ServeuseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_serveuse)

            val tabLayout = findViewById<TabLayout>(R.id.tabLayoutServeuse)
            val viewPager = findViewById<ViewPager2>(R.id.viewPagerServeuse)

            if (tabLayout == null || viewPager == null) {
                Log.e("ServeuseActivity", "Les vues tabLayout ou viewPager sont null")
                return
            }

            val adapter = ServeusePagerAdapter(this)
            viewPager.adapter = adapter

            TabLayoutMediator(tabLayout, viewPager) { tab, position ->
                tab.text = when (position) {
                    0 -> "Commandes"
                    1 -> "Panier"
                    else -> ""
                }
            }.attach()
        } catch (e: Exception) {
            Log.e("ServeuseActivity", "Erreur dans onCreate", e)
            e.printStackTrace()
        }
    }
}

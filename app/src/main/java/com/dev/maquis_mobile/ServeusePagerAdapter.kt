package com.dev.maquis_mobile

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ServeusePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2
    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> ServeuseCommandesFragment()
        1 -> ServeusePanierFragment()
        else -> throw IllegalArgumentException()
    }
}


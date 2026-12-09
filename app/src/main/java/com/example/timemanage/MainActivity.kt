package com.example.timemanage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.timemanage.databinding.ActivityMainBinding
import com.example.timemanage.StatsFragment
import com.example.timemanage_demo.FocusFragment


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentUsername: String = "同学"


    private lateinit var homeFragment: Fragment
    private lateinit var focusFragment: Fragment
    private lateinit var statsFragment: Fragment
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        homeFragment = HomeFragment().apply {
            arguments = Bundle().apply { putString("USER_NAME", currentUsername) }
        }
        focusFragment = FocusFragment()
        statsFragment = StatsFragment()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, homeFragment)
                .commit()
            currentFragment = homeFragment
        } else {
            currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        }


        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    switchFragment(homeFragment)
                    true
                }
                R.id.nav_focus -> {
                    switchFragment(focusFragment)
                    true
                }
                R.id.nav_stats -> {
                    switchFragment(statsFragment)
                    true
                }
                else -> false
            }
        }


    }

    private fun switchFragment(targetFragment: Fragment) {
        if (currentFragment == targetFragment) return

        val transaction = supportFragmentManager.beginTransaction()

        currentFragment?.let { transaction.hide(it) }

        if (!targetFragment.isAdded) {
            transaction.add(R.id.fragment_container, targetFragment)
        } else {
            transaction.show(targetFragment)
        }

        transaction.commit()
        currentFragment = targetFragment
    }
}
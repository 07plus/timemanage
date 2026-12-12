package com.example.timemanage

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.timemanage.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationBarView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentUsername: String = "同学"

    private lateinit var homeFragment: Fragment
    private lateinit var focusFragment: Fragment
    private lateinit var statsFragment: Fragment
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nameFromIntent: String? = getIntent().getStringExtra("USER_NAME")
        if (nameFromIntent != null && nameFromIntent.length > 0) {
            currentUsername = nameFromIntent
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater())
        setContentView(binding.getRoot())

        homeFragment = HomeFragment()
        val homeArguments = Bundle()
        homeArguments.putString("USER_NAME", currentUsername)
        homeFragment.setArguments(homeArguments)

        focusFragment = FocusFragment()
        statsFragment = StatsFragment()

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                .add(R.id.fragment_container, homeFragment)
                .commit()
            currentFragment = homeFragment
        } else {
            currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container)
        }

        binding.bottomNavigation.setOnItemSelectedListener(
            object : NavigationBarView.OnItemSelectedListener {
                override fun onNavigationItemSelected(item: MenuItem): Boolean {
                    val itemId = item.getItemId()
                    if (itemId == R.id.nav_home) {
                        switchFragment(homeFragment)
                        return true
                    }
                    if (itemId == R.id.nav_focus) {
                        switchFragment(focusFragment)
                        return true
                    }
                    if (itemId == R.id.nav_stats) {
                        switchFragment(statsFragment)
                        return true
                    }
                    return false
                }
            }
        )

        askNotificationPermission()
        val notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }
        val result = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
        if (result != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }

    private fun switchFragment(targetFragment: Fragment) {
        if (currentFragment == targetFragment) {
            return
        }

        val transaction = getSupportFragmentManager().beginTransaction()
        val previousFragment = currentFragment
        if (previousFragment != null) {
            transaction.hide(previousFragment)
        }

        if (!targetFragment.isAdded) {
            transaction.add(R.id.fragment_container, targetFragment)
        } else {
            transaction.show(targetFragment)
        }

        transaction.commit()
        currentFragment = targetFragment
    }
}

package com.example.studyhub

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.remote.dto.DeviceDto
import com.example.studyhub.data.sync.SyncManager
import com.example.studyhub.util.NetworkMonitor
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainAppActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var syncManager: SyncManager

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_app)

        fetchFcmToken()

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        bottomNav = findViewById(R.id.bottom_nav)

        setupBottomNavigation()
        setupSync()
    }

    // OFFLINE SYNC LOGIC
    private fun setupSync() {
        val db = DatabaseProvider.getDatabase(this)
        val api = RetrofitClient.apiService

        syncManager = SyncManager(
            taskDao = db.taskDao(),
            noteDao = db.noteDao(),
            subjectDao = db.subjectDao(),
            eventDao = db.calendarEventDao(),
            sessionDao = db.studySessionDao(),
            api = api
        )

        lifecycleScope.launch {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                syncManager.syncAll(userId)
            }
        }

        lifecycleScope.launch {
            NetworkMonitor(this@MainAppActivity).observe().collect { isOnline ->
                Log.d("MainAppActivity", "Network state changed: isOnline=$isOnline")
                if (isOnline) {
                    val userId = FirebaseAuth.getInstance().currentUser?.uid
                    if (userId != null) {
                        syncManager.syncAll(userId)
                    }
                }
            }
        }
    }

    // FCM TOKEN LOGIC
    private fun fetchFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_TOKEN", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d("FCM_TOKEN", "Active FCM Token: $token")

            sendTokenToBackend(token)
        }
    }

    private fun sendTokenToBackend(token: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            try {
                val androidId = android.provider.Settings.Secure.getString(
                    contentResolver,
                    android.provider.Settings.Secure.ANDROID_ID
                )

                val deviceDto = DeviceDto(
                    deviceId = androidId,
                    userId = userId,
                    pushToken = token,
                    platform = "Android"
                )

                val response = RetrofitClient.apiService.registerDevice(deviceDto)
                if (response.isSuccessful) {
                    Log.d("FCM_TOKEN", "Successfully registered device token with .NET backend")
                } else {
                    Log.e("FCM_TOKEN", "Failed to register device token: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("FCM_TOKEN", "Network error registering device token", e)
            }
        }
    }

    // NAVIGATION & THEME LOGIC
    private fun setupBottomNavigation() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.homeScreen, true)
            .setLaunchSingleTop(true)
            .build()

        bottomNav.setOnItemSelectedListener { item ->
            val currentDest = navController.currentDestination?.id

            if (currentDest == item.itemId) {
                return@setOnItemSelectedListener true
            }

            navController.navigate(item.itemId, null, navOptions)
            true
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val itemId = when (destination.id) {
                R.id.homeScreen -> R.id.homeScreen
                R.id.taskListScreen -> R.id.taskListScreen
                R.id.scheduleScreen -> R.id.scheduleScreen
                R.id.addScreen -> R.id.addScreen
                R.id.profileScreen -> R.id.profileScreen
                else -> null
            }
            itemId?.let { bottomNav.selectedItemId = it }
        }
    }

    private fun applySavedTheme() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = DatabaseProvider.getDatabase(this)
        val theme = runBlocking {
            try { db.settingsDao().get(userId)?.theme ?: "system" }
            catch (e: Exception) { "system" }
        }
        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}
package com.example.studyhub

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.UserRepository
import com.example.studyhub.databinding.ActivityMainBinding
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var credentialManager: CredentialManager
    private lateinit var auth: FirebaseAuth
    private lateinit var userRepository: UserRepository

    private val webClientId =
        "947159363142-6t151jq2hjnqsps77dqs1c1a20ffibn8.apps.googleusercontent.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        credentialManager = CredentialManager.create(this)
        auth = FirebaseAuth.getInstance()

        // Register default notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "default_notification_channel"
            val channelName = getString(R.string.channel_general_name)
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = getString(R.string.channel_general_description)
            }

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // Init repository
        val db = DatabaseProvider.getDatabase(this)
        userRepository = UserRepository(db.userDao(), RetrofitClient.apiService)

        // If already signed in, skip login
//        val existingUser = auth.currentUser
//        if (existingUser != null) {
//            lifecycleScope.launch {
//                val isComplete = userRepository.isProfileComplete(existingUser.uid)
//                navigateToNext(isComplete, existingUser.email ?: "", existingUser.uid)
//            }
//            return
//        }

        //check if user is already signed in and bio auth
        val existingUser = auth.currentUser

        if (existingUser != null) {
            val preferences = getSharedPreferences("studyhub_auth", MODE_PRIVATE)
            val biometricEnabled = preferences.getBoolean("biometric_enabled", false)

            if (biometricEnabled) {
                lifecycleScope.launch {
                    val isComplete = userRepository.isProfileComplete(existingUser.uid)

                    unlockWithBiometrics(
                        isComplete,
                        existingUser.email ?: "",
                        existingUser.uid
                    )
                }
            } else {
                lifecycleScope.launch {
                    val isComplete = userRepository.isProfileComplete(existingUser.uid)
                    navigateToNext(
                        isComplete,
                        existingUser.email ?: "",
                        existingUser.uid
                    )
                }
            }

            return
        }


        // Google Sign-In
        binding.btnGoogleLogin.setOnClickListener {
            signInWithGoogle()
        }

        // Sign Up link
        binding.tvSignUpLink.setOnClickListener {
            signInWithGoogle()
        }

        // Biometric
        binding.btnBiometric.setOnClickListener {
            Toast.makeText(
                this,
                getString(R.string.biometric_after_first_sign_in),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun signInWithGoogle() {
        val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@MainActivity,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    firebaseLogin(googleCredential.idToken)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.invalid_google_credential),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: GetCredentialException) {
                android.util.Log.e("GoogleSignIn", "Credential error", e)
                val message = when {
                    e.message?.contains("[16]") == true ->
                        getString(R.string.sign_in_failed_sha1)
                    else -> getString(R.string.google_sign_in_failed, e.message)
                }
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun firebaseLogin(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (!task.isSuccessful) {
                    Toast.makeText(
                        this,
                        getString(R.string.firebase_auth_failed, task.exception?.message),
                        Toast.LENGTH_LONG
                    ).show()
                    return@addOnCompleteListener
                }

                val user = auth.currentUser ?: return@addOnCompleteListener

                lifecycleScope.launch {
                    saveUserAndNavigate(
                        userId = user.uid,
                        email = user.email ?: "",
                        displayName = user.displayName ?: "",
                        photoUrl = user.photoUrl?.toString()
                    )
                }
            }
    }

    private suspend fun saveUserAndNavigate(
        userId: String,
        email: String,
        displayName: String,
        photoUrl: String?
    ) {
        userRepository.saveLocalUser(
            userId = userId,
            email = email,
            fullName = displayName,
            profileImageUrl = photoUrl,
            ssoProvider = "google.com",
            ssoProviderId = userId
        )

        userRepository.trySyncUser(userId)

        val isComplete = userRepository.isProfileComplete(userId)
        navigateToNext(isComplete, email, userId)

        Toast.makeText(
            this,
            getString(R.string.signed_in_as, email),
            Toast.LENGTH_LONG
        ).show()
    }

    private fun navigateToNext(isProfileComplete: Boolean, email: String, userId: String) {
        val intent = if (isProfileComplete) {
            Intent(this, MainAppActivity::class.java)
        } else {
            Intent(this, RegisterActivity::class.java).apply {
                putExtra("email", email)
                putExtra("userId", userId)
            }
        }
        startActivity(intent)
        finish()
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

    private fun unlockWithBiometrics(
        isProfileComplete: Boolean,
        email: String,
        userId: String
    ) {
        BiometricHelper.authenticate(
            activity = this,
            onSuccess = {
                navigateToNext(isProfileComplete, email, userId)
            },
            onFailure = { message ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        )
    }

}
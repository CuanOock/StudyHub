package com.example.studyhub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.SettingsEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.SettingsRepository
import com.example.studyhub.data.repository.UserRepository
import com.example.studyhub.util.AppLanguage
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SettingsScreen : Fragment(R.layout.activity_settings_screen) {

    private val TAG = "SettingsScreen"
    private lateinit var userRepository: UserRepository
    private lateinit var settingsRepository: SettingsRepository
    private var currentUserId: String? = null
    private var currentSettings: SettingsEntity? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseProvider.getDatabase(requireContext())
        val api = RetrofitClient.apiService
        userRepository = UserRepository(db.userDao(), api)
        settingsRepository = SettingsRepository(db.settingsDao(), api)

        currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        bindAccountCard(view)
        bindBiometricSwitch(view)
        bindLanguage(view)
        bindAbout(view)
    }

    private fun bindLanguage(view: View) {
        val rowLanguage = view.findViewById<View>(R.id.rowLanguage)
        val tvLanguageValue = view.findViewById<TextView>(R.id.tvLanguageValue)

        tvLanguageValue.text = AppLanguage.displayName(AppLanguage.currentCode())
        rowLanguage.setOnClickListener { showLanguagePicker() }
    }

    private fun showLanguagePicker() {
        val options = AppLanguage.options
        val selected = options.indexOfFirst { it.code == AppLanguage.currentCode() }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.choose_language)
            .setSingleChoiceItems(options.map { it.name }.toTypedArray(), selected) { dialog, which ->
                dialog.dismiss()
                changeLanguage(options[which].code)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun changeLanguage(code: String) {
        val userId = currentUserId
        if (userId != null) {
            val repository = settingsRepository
            AppLanguage.backgroundScope.launch {
                try {
                    repository.ensureExists(userId)
                    val settings = repository.observe(userId).first() ?: SettingsEntity(userId = userId)
                    repository.save(settings.copy(language = code))
                } catch (e: Exception) {
                    Log.e(TAG, "Saving language failed", e)
                }
            }
        }
        AppLanguage.apply(code)
    }

    private fun bindAccountCard(view: View) {
        val tvProfileName = view.findViewById<TextView>(R.id.tvProfileName)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tvProfileEmail)
        val tvStudentId = view.findViewById<TextView>(R.id.tvStudentId)
        val rowSignOut = view.findViewById<View>(R.id.rowSignOut)

        val userId = currentUserId
        if (userId == null) {
            tvProfileName.text = getString(R.string.guest)
            tvProfileEmail.text = "—"
            tvStudentId.text = "—"
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try { userRepository.refreshUser(userId) } catch (_: Exception) {}

            val user = userRepository.observeUser(userId).first()
            tvProfileName.text = user?.fullName?.takeIf { it.isNotBlank() } ?: getString(R.string.student)
            tvProfileEmail.text = user?.email ?: "—"
            tvStudentId.text = user?.studentId?.takeIf { it.isNotBlank() } ?: getString(R.string.not_set)
        }

        rowSignOut.setOnClickListener { confirmSignOut() }
    }

    private fun bindAbout(view: View) {
        val tvAppVersion = view.findViewById<TextView>(R.id.tvAppVersion)
        val rowPrivacy = view.findViewById<View>(R.id.rowPrivacy)

        tvAppVersion.text = "1.0"

        rowPrivacy.setOnClickListener {
            android.widget.Toast.makeText(
                requireContext(),
                getString(R.string.privacy_policy_coming_soon),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun confirmSignOut() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.sign_out_question)
            .setMessage(R.string.sign_out_message)
            .setPositiveButton(R.string.sign_out) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    // Wipe all cached data so the next user starts fresh
                    withContext(Dispatchers.IO) {
                        val db = DatabaseProvider.getDatabase(requireContext())
                        db.clearAllTables()
                    }

                    // Sign out from Firebase
                    FirebaseAuth.getInstance().signOut()

                    // Navigate to login and clear back stack
                    val intent = Intent(requireContext(), MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }


    private fun bindBiometricSwitch(view: View) {
        val biometricSwitch =
            view.findViewById<MaterialSwitch>(R.id.switchBiometric)

        val preferences = requireContext()
            .getSharedPreferences("studyhub_auth", android.content.Context.MODE_PRIVATE)

        biometricSwitch.isChecked =
            preferences.getBoolean("biometric_enabled", false)

        biometricSwitch.setOnCheckedChangeListener { button, isChecked ->
            if (isChecked) {
                if (!BiometricHelper.canAuthenticate(requireActivity())) {
                    button.isChecked = false
                    android.widget.Toast.makeText(
                        requireContext(),
                        "Set up supported biometrics on your device first.",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    return@setOnCheckedChangeListener
                }

                button.isChecked = false

                BiometricHelper.authenticate(
                    activity = requireActivity(),
                    onSuccess = {
                        preferences.edit()
                            .putBoolean("biometric_enabled", true)
                            .apply()

                        button.isChecked = true
                    },
                    onFailure = { message ->
                        preferences.edit()
                            .putBoolean("biometric_enabled", false)
                            .apply()

                        android.widget.Toast.makeText(
                            requireContext(),
                            message,
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            } else {
                preferences.edit()
                    .putBoolean("biometric_enabled", false)
                    .apply()
            }
        }
    }

}
package com.example.studyhub

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileScreen : Fragment(R.layout.activity_profile_screen) {

    private lateinit var userRepository: UserRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseProvider.getDatabase(requireContext())
        userRepository = UserRepository(db.userDao(), RetrofitClient.apiService)

        val btnSettings = view.findViewById<ImageView>(R.id.btnSettings)
        val txtName = view.findViewById<TextView>(R.id.txtName)
        val txtStudentId = view.findViewById<TextView>(R.id.txtStudentId)


        // Settings button — navigate to the settings screen
        btnSettings.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_profile_to_settings)
            } catch (e: Exception) {
                // Fallback if action isn't defined yet
                Toast.makeText(requireContext(), getString(R.string.settings_coming_soon), Toast.LENGTH_SHORT).show()
            }
        }

        // Load user info
        loadUser(txtName, txtStudentId)
    }

    private fun loadUser(txtName: TextView, txtStudentId: TextView) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            txtName.text = getString(R.string.guest)
            txtStudentId.text = getString(R.string.student_id_value, "—")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Refresh from API first
            try { userRepository.refreshUser(userId) } catch (_: Exception) {}

            // Then read from Room
            val user = userRepository.observeUser(userId).first()

            txtName.text = user?.fullName?.takeIf { it.isNotBlank() } ?: getString(R.string.student)
            txtStudentId.text = if (!user?.studentId.isNullOrBlank()) {
                getString(R.string.student_id_value, user.studentId)
            } else {
                getString(R.string.student_id_not_set)
            }
        }
    }
}
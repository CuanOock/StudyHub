package com.example.studyhub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.UserRepository
import com.example.studyhub.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private val TAG = "RegisterActivity"
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = DatabaseProvider.getDatabase(this)
        userRepository = UserRepository(db.userDao(), RetrofitClient.apiService)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            Toast.makeText(this, getString(R.string.not_signed_in_log_in_again), Toast.LENGTH_LONG).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Pre-fill from Firebase
        binding.edtFullName.setText(firebaseUser.displayName ?: "")
        binding.edtEmail.setText(firebaseUser.email ?: "")
        binding.txtGoogleAccount.text = getString(R.string.google_account_value, firebaseUser.email ?: getString(R.string.unknown))

        // Pre-fill student ID if user already has one
        lifecycleScope.launch {
            val existingUser = userRepository.getUser(firebaseUser.uid)
            if (!existingUser?.studentId.isNullOrBlank()) {
                binding.edtStudentId.setText(existingUser.studentId)
            }
        }

        binding.txtLoginLink.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnCompleteRegistration.setOnClickListener {
            submit(firebaseUser.uid, firebaseUser.email ?: "")
        }
    }

    private fun submit(userId: String, email: String) {
        val fullName = binding.edtFullName.text?.toString()?.trim() ?: ""
        val studentId = binding.edtStudentId.text?.toString()?.trim() ?: ""

        if (fullName.isEmpty()) {
            binding.edtFullName.error = getString(R.string.error_full_name_required)
            binding.edtFullName.requestFocus()
            return
        }
        if (studentId.isEmpty()) {
            binding.edtStudentId.error = getString(R.string.error_student_id_required)
            binding.edtStudentId.requestFocus()
            return
        }

        binding.btnCompleteRegistration.isEnabled = false
        binding.btnCompleteRegistration.text = getString(R.string.saving)

        lifecycleScope.launch {
            try {
                // Save Firebase user to Room
                userRepository.saveLocalUser(
                    userId = userId,
                    email = email,
                    fullName = fullName,
                    profileImageUrl = FirebaseAuth.getInstance().currentUser?.photoUrl?.toString(),
                    ssoProvider = "google.com",
                    ssoProviderId = userId
                )

                // Save student ID
                userRepository.updateStudentId(userId, studentId)

                // 3. VERIFY the write actually happened
                val verify = userRepository.getUser(userId)
                Log.d(TAG, "Verification: studentId in Room = '${verify?.studentId}'")

                if (verify?.studentId.isNullOrBlank()) {
                    binding.btnCompleteRegistration.isEnabled = true
                    binding.btnCompleteRegistration.text = getString(R.string.complete_registration)
                    Toast.makeText(
                        this@RegisterActivity,
                        getString(R.string.student_id_not_saved),
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                // Try to sync with API
                userRepository.trySyncUser(userId)

                //  Navigate
                Toast.makeText(
                    this@RegisterActivity,
                    getString(R.string.registration_complete),
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(Intent(this@RegisterActivity, MainAppActivity::class.java))
                finish()

            } catch (e: Exception) {
                Log.e(TAG, "Submit failed", e)
                binding.btnCompleteRegistration.isEnabled = true
                binding.btnCompleteRegistration.text = getString(R.string.complete_registration)
                Toast.makeText(
                    this@RegisterActivity,
                    getString(R.string.error_generic, e.message),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
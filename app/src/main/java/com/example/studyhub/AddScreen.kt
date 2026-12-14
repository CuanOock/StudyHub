package com.example.studyhub

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.data.local.entity.SubjectEntity
import com.example.studyhub.data.local.entity.TaskEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.CalendarEventRepository
import com.example.studyhub.data.repository.SubjectRepository
import com.example.studyhub.data.repository.TaskRepository
import com.example.studyhub.databinding.ActivityAddScreenBinding
import com.example.studyhub.databinding.DialogAddSubjectBinding
import com.example.studyhub.util.eventTypeLabel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class AddScreen : Fragment(R.layout.activity_add_screen) {

    private val TAG = "AddScreen"
    private var _binding: ActivityAddScreenBinding? = null
    private val binding get() = _binding!!

    private lateinit var taskRepository: TaskRepository
    private lateinit var subjectRepository: SubjectRepository
    private lateinit var eventRepository: CalendarEventRepository

    private var subjects: List<SubjectEntity> = emptyList()
    private var selectedSubjectId: String? = null
    private var selectedType: String = "Assignment"
    private var dueDateIso: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = ActivityAddScreenBinding.bind(view)

        val db = DatabaseProvider.getDatabase(requireContext())
        val api = RetrofitClient.apiService
        taskRepository = TaskRepository(db.taskDao(), api)
        subjectRepository = SubjectRepository(db.subjectDao(), api)
        eventRepository = CalendarEventRepository(db.calendarEventDao(), api)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
        binding.btnSave.setOnClickListener { save() }

        binding.btnAddSubject.setOnClickListener { showAddSubjectDialog() }

        setupTypeDropdown()
        loadSubjects()
        setupDatePicker()
    }

    private fun setupTypeDropdown() {
        val types = listOf("Assignment", "Exam", "Task")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types.map { eventTypeLabel(requireContext(), it) })
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        binding.spinnerType.adapter = adapter

        binding.spinnerType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedType = types[pos]
                binding.tvFormTitle.text = when (selectedType) {
                    "Assignment" -> getString(R.string.add_assignment)
                    "Exam" -> getString(R.string.add_exam)
                    "Task" -> getString(R.string.add_task)
                    else -> getString(R.string.add_item)
                }
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    private fun loadSubjects() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            subjectRepository.refreshSubjects(userId)
            subjects = subjectRepository.observeSubjects(userId).first()

            // Update subject dropdown
            val names = if (subjects.isEmpty()) {
                listOf(getString(R.string.no_subjects_available))
            } else {
                subjects.map { "${it.subjectName} (${it.subjectCode})" }
            }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            binding.spinnerSubject.adapter = adapter

            binding.spinnerSubject.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    selectedSubjectId = subjects.getOrNull(pos)?.subjectId
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
            selectedSubjectId = subjects.firstOrNull()?.subjectId

            // Update the inline list of subjects
            renderSubjectList()
        }
    }

    private fun renderSubjectList() {
        val container = binding.subjectListContainer
        container.removeAllViews()

        if (subjects.isEmpty()) {
            val tv = TextView(requireContext()).apply {
                text = getString(R.string.no_subjects_yet)
                setTextColor(0xFF888888.toInt())
                textSize = 13f
                setPadding(0, 8, 0, 8)
            }
            container.addView(tv)
            return
        }

        subjects.forEach { subject ->
            val row = TextView(requireContext()).apply {
                text = "• ${subject.subjectName} (${subject.subjectCode})"
                setTextColor(0xFF000000.toInt())
                textSize = 14f
                setPadding(0, 6, 0, 6)
            }
            container.addView(row)
        }
    }

    private fun showAddSubjectDialog() {
        val dialogBinding = DialogAddSubjectBinding.inflate(LayoutInflater.from(requireContext()))

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnDialogCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnDialogAdd.setOnClickListener {
            val name = dialogBinding.edtSubjectName.text?.toString()?.trim().orEmpty()
            val code = dialogBinding.edtSubjectCode.text?.toString()?.trim().orEmpty()

            if (name.isEmpty()) {
                dialogBinding.edtSubjectName.error = getString(R.string.error_name_required)
                return@setOnClickListener
            }
            if (code.isEmpty()) {
                dialogBinding.edtSubjectCode.error = getString(R.string.error_code_required)
                return@setOnClickListener
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                Toast.makeText(requireContext(), getString(R.string.not_signed_in), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialogBinding.btnDialogAdd.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val subject = SubjectEntity(
                        subjectId = UUID.randomUUID().toString(),
                        userId = userId,
                        subjectCode = code.uppercase(),
                        subjectName = name,
                        isSynced = false,
                        lastUpdated = System.currentTimeMillis()
                    )
                    val result = subjectRepository.createSubject(subject)
                    result.onSuccess {
                        Log.d(TAG, "Subject saved: ${it.subjectId}")
                        Toast.makeText(requireContext(), getString(R.string.subject_added), Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        // Reload list + dropdown
                        loadSubjects()
                    }.onFailure {
                        Log.e(TAG, "Subject save failed", it)
                        Toast.makeText(requireContext(), getString(R.string.error_failed, it.message), Toast.LENGTH_LONG).show()
                        dialogBinding.btnDialogAdd.isEnabled = true
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Subject save crashed", e)
                    dialogBinding.btnDialogAdd.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.error_generic, e.message), Toast.LENGTH_LONG).show()
                }
            }
        }

        dialog.show()
    }

    private fun setupDatePicker() {
        binding.edtDueDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, y)
                        set(Calendar.MONTH, m)
                        set(Calendar.DAY_OF_MONTH, d)
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                    }
                    dueDateIso = cal.toInstant().toString()
                    binding.edtDueDate.setText(
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
                    )
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun save() {
        val title = binding.edtTitle.text?.toString()?.trim().orEmpty()
        val description = binding.edtDescription.text?.toString()?.trim().orEmpty()
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            Toast.makeText(requireContext(), getString(R.string.not_signed_in), Toast.LENGTH_SHORT).show()
            return
        }
        if (title.isEmpty()) {
            binding.edtTitle.error = getString(R.string.error_title_required)
            return
        }
        if (dueDateIso == null) {
            Toast.makeText(requireContext(), getString(R.string.pick_due_date), Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSave.isEnabled = false
        val nowIso = Instant.now().toString()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (selectedType) {
                    "Task" -> {
                        val task = TaskEntity(
                            taskId = UUID.randomUUID().toString(),
                            userId = userId,
                            title = title,
                            notes = description.ifBlank { null },
                            dueDate = dueDateIso,
                            priority = "Normal",
                            category = "Academic",
                            completed = false,
                            subjectId = selectedSubjectId,
                            isSynced = false,
                            lastUpdated = System.currentTimeMillis()
                        )
                        taskRepository.createTask(task)
                            .onSuccess {
                                Toast.makeText(requireContext(), getString(R.string.task_added), Toast.LENGTH_SHORT).show()
                                findNavController().navigateUp()
                            }
                            .onFailure {
                                binding.btnSave.isEnabled = true
                                Toast.makeText(requireContext(), getString(R.string.error_failed, it.message), Toast.LENGTH_LONG).show()
                            }
                    }
                    else -> {
                        val event = CalendarEventEntity(
                            eventId = UUID.randomUUID().toString(),
                            userId = userId,
                            subjectId = selectedSubjectId,
                            type = selectedType,
                            title = title,
                            description = description.ifBlank { null },
                            date = dueDateIso!!,
                            status = "Pending",
                            createdAt = nowIso,
                            updatedAt = nowIso,
                            isSynced = false,
                            lastUpdated = System.currentTimeMillis()
                        )
                        eventRepository.createEvent(event)
                            .onSuccess {
                                Toast.makeText(requireContext(), getString(if (selectedType == "Exam") R.string.exam_added else R.string.assignment_added), Toast.LENGTH_SHORT).show()
                                findNavController().navigateUp()
                            }
                            .onFailure {
                                binding.btnSave.isEnabled = true
                                Toast.makeText(requireContext(), getString(R.string.error_failed, it.message), Toast.LENGTH_LONG).show()
                            }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Save crashed", e)
                binding.btnSave.isEnabled = true
                Toast.makeText(requireContext(), getString(R.string.error_generic, e.message), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
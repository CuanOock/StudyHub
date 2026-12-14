package com.example.studyhub.ui.notes

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyhub.R
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.local.entity.NoteEntity
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.NoteRepository
import com.example.studyhub.databinding.ActivityMyNotesScreenBinding
import com.example.studyhub.databinding.DialogAddNoteBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID

class MyNotesScreen : Fragment(R.layout.activity_my_notes_screen) {

    private val TAG = "MyNotesScreen"
    private var _binding: ActivityMyNotesScreenBinding? = null
    private val binding get() = _binding!!



    private lateinit var noteRepository: NoteRepository
    private lateinit var adapter: NoteAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = ActivityMyNotesScreenBinding.bind(view)

        val db = DatabaseProvider.getDatabase(requireContext())
        noteRepository = NoteRepository(db.noteDao(), RetrofitClient.apiService)

        adapter = NoteAdapter(
            onNoteClick = { note -> showNoteDialog(existing = note) },
            onNoteLongClick = { note -> confirmDelete(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.fabAddNote.setOnClickListener { showNoteDialog(existing = null) }

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            Log.w("MyNotesScreen", "No signed-in user")
            return
        }

        observeNotes(userId)

        // Refresh from API
        viewLifecycleOwner.lifecycleScope.launch {
            try { noteRepository.refreshNotes(userId) } catch (_: Exception) {}
        }
    }

    private fun observeNotes(userId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            noteRepository.observeNotes(userId).collectLatest { notes ->
                adapter.submitList(notes)
                binding.emptyState.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerView.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
                binding.tvNoteCount.text = resources.getQuantityString(R.plurals.note_count, notes.size, notes.size)
            }
        }
    }

    private fun showNoteDialog(existing: NoteEntity?) {
        val dialogBinding = DialogAddNoteBinding.inflate(LayoutInflater.from(requireContext()))

        dialogBinding.tvDialogTitle.text = getString(if (existing == null) R.string.add_note else R.string.edit_note)
        if (existing != null) {
            dialogBinding.edtNoteTitle.setText(existing.title)
            dialogBinding.edtNoteContent.setText(existing.content)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnDialogCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnDialogSave.setOnClickListener {
            val title = dialogBinding.edtNoteTitle.text?.toString()?.trim().orEmpty()
            val content = dialogBinding.edtNoteContent.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                dialogBinding.edtNoteTitle.error = getString(R.string.error_title_required)
                return@setOnClickListener
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                Toast.makeText(requireContext(), getString(R.string.not_signed_in), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialogBinding.btnDialogSave.isEnabled = false
            val nowIso = Instant.now().toString()

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    if (existing == null) {
                        val note = NoteEntity(
                            noteId = UUID.randomUUID().toString(),
                            userId = userId,
                            title = title,
                            content = content,
                            createdAt = nowIso,
                            updatedAt = nowIso,
                            isSynced = false,
                            lastUpdated = System.currentTimeMillis()
                        )
                        noteRepository.createNote(note)
                            .onSuccess {
                                Toast.makeText(requireContext(), getString(R.string.note_added), Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                            }
                            .onFailure {
                                dialogBinding.btnDialogSave.isEnabled = true
                                Toast.makeText(requireContext(), getString(R.string.error_failed, it.message), Toast.LENGTH_LONG).show()
                            }
                    } else {
                        val updated = existing.copy(
                            title = title,
                            content = content,
                            updatedAt = nowIso,
                            isSynced = false
                        )
                        noteRepository.updateNote(updated)
                            .onSuccess {
                                Toast.makeText(requireContext(), getString(R.string.note_updated), Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                            }
                            .onFailure {
                                dialogBinding.btnDialogSave.isEnabled = true
                                Toast.makeText(requireContext(), getString(R.string.error_failed, it.message), Toast.LENGTH_LONG).show()
                            }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Save note failed", e)
                    dialogBinding.btnDialogSave.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.error_generic, e.message), Toast.LENGTH_LONG).show()
                }
            }
        }

        dialog.show()
    }

    private fun confirmDelete(note: NoteEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_note_question)
            .setMessage(getString(R.string.delete_note_message, note.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    noteRepository.deleteNote(note)
                        .onSuccess {
                            Toast.makeText(requireContext(), getString(R.string.note_deleted), Toast.LENGTH_SHORT).show()
                        }
                        .onFailure {
                            Toast.makeText(requireContext(), getString(R.string.delete_failed, it.message), Toast.LENGTH_LONG).show()
                        }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
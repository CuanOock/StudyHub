package com.example.studyhub.ui.tasks

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyhub.R
import com.example.studyhub.data.local.DatabaseProvider
import com.example.studyhub.data.remote.api.RetrofitClient
import com.example.studyhub.data.repository.TaskRepository
import com.example.studyhub.databinding.FragmentTaskListBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TaskListFragment : Fragment(R.layout.fragment_task_list) {

    private val TAG = "TaskListFragment"
    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskListViewModel by viewModels {
        val db = DatabaseProvider.getDatabase(requireContext())
        val repo = TaskRepository(db.taskDao(), RetrofitClient.apiService)
        TaskListViewModelFactory(
            taskRepository = repo,
            userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""    // ← add this
        )
    }

    private lateinit var adapter: TaskAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTaskListBinding.bind(view)

        setupRecyclerView()
        setupChips()
        observeTasks()
        observeRefreshing()

        // Initial refresh from API
        viewModel.refresh()
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onToggleComplete = { viewModel.toggleCompleted(it) },
            onTaskClick = {
                // TODO: navigate to task detail
                Toast.makeText(requireContext(), it.title, Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun setupChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipPending -> TaskFilter.PENDING
                R.id.chipCompleted -> TaskFilter.COMPLETED
                else -> TaskFilter.ALL
            }
            viewModel.setFilter(filter)
        }
    }

    private fun observeTasks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.tasks.collectLatest { tasks ->
                adapter.submitList(tasks)

                // Empty state
                binding.emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerView.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE

                // Progress summary
                val completed = tasks.count { it.completed }
                binding.tvProgressSummary.text = getString(R.string.tasks_completed_summary, completed, tasks.size)
            }
        }
    }

    private fun observeRefreshing() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isRefreshing.collect { isRefreshing ->
                binding.swipeRefresh.isRefreshing = isRefreshing
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
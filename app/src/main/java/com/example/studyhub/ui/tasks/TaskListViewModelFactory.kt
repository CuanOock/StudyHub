package com.example.studyhub.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studyhub.data.repository.TaskRepository

class TaskListViewModelFactory(
    private val taskRepository: TaskRepository,
    private val userId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskListViewModel::class.java)) {
            return TaskListViewModel(taskRepository, userId) as T    // ← pass userId
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
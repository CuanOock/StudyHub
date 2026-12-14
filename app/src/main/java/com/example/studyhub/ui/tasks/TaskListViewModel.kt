package com.example.studyhub.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyhub.data.local.entity.TaskEntity
import com.example.studyhub.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter { ALL, PENDING, COMPLETED }

class TaskListViewModel(
    private val taskRepository: TaskRepository,
    private val userId: String
) : ViewModel() {

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val tasks: StateFlow<List<TaskEntity>> = combine(
        taskRepository.observeTasks(userId),
        _filter
    ) { list, filter ->
        when (filter) {
            TaskFilter.ALL -> list
            TaskFilter.PENDING -> list.filter { !it.completed }
            TaskFilter.COMPLETED -> list.filter { it.completed }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setFilter(f: TaskFilter) {
        _filter.value = f
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                taskRepository.refreshTasks(userId)   // ← pass userId
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun toggleCompleted(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.updateTask(task.copy(completed = !task.completed))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.deleteTask(task.taskId)
        }
    }
}
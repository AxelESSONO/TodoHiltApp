package com.neac.todohiltapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neac.todohiltapp.data.local.entity.Task
import com.neac.todohiltapp.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            _uiState.flatMapLatest { state ->
                when (state.filter) {
                    FilterType.ALL    -> repository.getAllTasks()
                    FilterType.ACTIVE -> repository.getTasksByStatus(done = false)
                    FilterType.DONE   -> repository.getTasksByStatus(done = true)
                }
            }.collect { tasks ->
                _uiState.update { it.copy(tasks = tasks, isLoading = false) }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(newTaskTitle = value) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(newTaskDescription = value) }
    }

    fun addTask() {
        val state = _uiState.value
        if (state.newTaskTitle.isBlank()) return
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = state.newTaskTitle.trim(),
                    description = state.newTaskDescription.trim()
                )
            )
            _uiState.update { it.copy(newTaskTitle = "", newTaskDescription = "") }
        }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isDone = !task.isDone))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun setFilter(filter: FilterType) {
        _uiState.update { it.copy(filter = filter, isLoading = true) }
    }

    fun deleteCompleted() {
        viewModelScope.launch { repository.deleteCompletedTasks() }
    }
}

package com.neac.todohiltapp.ui

import com.neac.todohiltapp.data.local.entity.Task

enum class FilterType { ALL, ACTIVE, DONE }

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val filter: FilterType = FilterType.ALL,
    val newTaskTitle: String = "",
    val newTaskDescription: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

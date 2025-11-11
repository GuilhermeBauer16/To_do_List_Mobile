package com.example.todolist.ui.viewmodel.addTask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.model.Task
import com.example.todolist.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class TaskUiState(
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null


)

class AddTaskViewModel(private val repository: TaskRepository) : ViewModel() {


    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun onChangeTitle(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle)

    }

    fun onChangeDescription(newTitle: String) {
        _uiState.value = _uiState.value.copy(description = newTitle)

    }


    fun saveTask() {
        viewModelScope.launch {
            val title = _uiState.value.title
            val description = _uiState.value.description

            if (title.isBlank()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Title is required")
                return@launch

            }

            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            val task = Task(title = title, description = description, isDone = false)
            repository.insert(task)
            android.util.Log.d("AddTaskViewModel", "Task salva: $task.")
            _uiState.value = _uiState.value.copy(
                isSaving = false,
                successMessage = "Task saved successfully",
                title = "",
                description = ""
            )


        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }


}
package com.example.todolist.ui.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.todolist.data.database.AppDatabase
import com.example.todolist.data.repository.TaskRepository
import com.example.todolist.databinding.ActivityAddTaskBinding
import com.example.todolist.ui.AddTaskViewModelFactory
import com.example.todolist.ui.viewmodel.addTask.AddTaskViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding


    private val viewModel: AddTaskViewModel by viewModels {
        val dao = AppDatabase.Companion.getDatabase(application).taskDao()
        val repository = TaskRepository(dao)
        AddTaskViewModelFactory(repository)

    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupListeners()
        observeUiState()


    }

    private fun setupListeners() = with(binding) {

        title.addTextChangedListener {
            viewModel.onChangeTitle(it.toString())
        }
        description.addTextChangedListener {
            viewModel.onChangeDescription(it.toString())
        }
        binding.buttonAddTask.setOnClickListener {
            viewModel.saveTask()
        }


    }

    private fun observeUiState() {

        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->

                if (state.errorMessage != null) {

                    Toast.makeText(this@AddTaskActivity, state.errorMessage, Toast.LENGTH_SHORT)
                        .show()
                    viewModel.clearMessages()
                }

                if (state.successMessage != null) {
                    Toast.makeText(this@AddTaskActivity, state.successMessage, Toast.LENGTH_SHORT)
                        .show()
                    viewModel.clearMessages()
                    finish()
                }

            }
        }


    }
}
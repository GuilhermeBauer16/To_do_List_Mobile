package com.example.todolist.ui.view

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.todolist.R
import com.example.todolist.ui.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: TaskViewModel by viewModels()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        enableEdgeToEdge()

        val editTextTask = findViewById<EditText>(R.id.editTextTask)
        val buttonAdd = findViewById<Button>(R.id.buttonAddTask)
        val listViewTasks = findViewById<ListView>(R.id.listViewTasks)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        listViewTasks.adapter = adapter

        viewModel.allTasks.observe(this, Observer { tasks ->
            adapter.clear()
            adapter.addAll(tasks.map { task ->
                if (task.isDone) {
                    "✅ ${task.title}"
                } else {
                    "❌ ${task.title}"
                }
            })
        })

        buttonAdd.setOnClickListener {
            val title = editTextTask.text.toString()
            if (title.isNotBlank()) {
                viewModel.addTask(title)
                editTextTask.text.clear()

            } else {
                Toast.makeText(this, "Digite uma tarefa!", Toast.LENGTH_SHORT).show()
            }
        }

        listViewTasks.setOnItemClickListener { _, _, position, _ ->
            val task = viewModel.allTasks.value?.get(position)
            if (task != null) {
                viewModel.toggleTask(task)
            }


        }
    }
}

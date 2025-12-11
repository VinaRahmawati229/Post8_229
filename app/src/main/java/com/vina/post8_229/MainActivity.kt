package com.vina.post8_229

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import com.vina.post8_229.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var tasksRef: DatabaseReference
    private lateinit var binding: ActivityMainBinding
    // private lateinit var adapter: TaskAdapter // Dihapus/dikomentari agar tidak bentrok dengan inisialisasi di fetchData

    private lateinit var rvTasks: RecyclerView

    // taskList dipertahankan sebagai list kosong
    // private val taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvTasks = binding.rvTasks
        rvTasks.layoutManager = LinearLayoutManager(this)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        fetchData()
        setupAddButton()

    }

    // Fungsi untuk menampilkan dialog edit
    private fun showEditTaskDialog(task: Task) {
        // Memanggil AddTaskDialog dengan parameter taskToEdit (mode Edit)
        AddTaskDialog(this, tasksRef, taskToEdit = task).show()
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Task>()

                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    val id = data.key
                    task?.let { list.add(it.copy(id = id)) }
                }

                list.sortBy { it.completed }

                // ** LOGIKA TAMPILAN KOSONG BARU **
                if (list.isEmpty()) {
                    binding.rvTasks.visibility = View.GONE
                    binding.layoutEmptyTasks.visibility = View.VISIBLE
                } else {
                    binding.rvTasks.visibility = View.VISIBLE
                    binding.layoutEmptyTasks.visibility = View.GONE
                }
                // **********************************

                // Inisialisasi TaskAdapter dengan callback edit
                rvTasks.adapter = TaskAdapter(list, tasksRef) { task ->
                    showEditTaskDialog(task)
                }
            }


            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTasks.setOnClickListener {
            // Panggil AddTaskDialog (mode Tambah)
            AddTaskDialog(this, tasksRef).show()
        }
    }
}
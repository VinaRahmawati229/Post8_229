package com.vina.post8_229

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.vina.post8_229.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val tasksRef: DatabaseReference,
    // Parameter baru: callback saat item di klik (untuk edit)
    private val onTaskEdit: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            val context = binding.root.context

            // --- 1. Lepas listener dulu ---
            binding.checkComplete.setOnCheckedChangeListener(null)

            // --- 2. Set data ke UI ---
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvDeadline.text = task.deadline
            binding.checkComplete.isChecked = task.completed

            // UI jika completed
            if (task.completed) {
                binding.tvTitle.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.5f
            } else {
                binding.tvTitle.paintFlags = 0
                binding.root.alpha = 1f
            }

            // --- 3. Listener Klik Item (Untuk Edit Tugas) ---
            binding.root.setOnClickListener {
                onTaskEdit(task)
            }

            // --- 4. Pasang listener Checkbox lagi ---
            binding.checkComplete.setOnCheckedChangeListener { _, isChecked ->
                task.id?.let {
                    tasksRef.child(it).child("completed").setValue(isChecked)
                }
            }

            // --- 5. DELETE BUTTON (dengan notifikasi Toast) ---
            binding.btnDelete.setOnClickListener {
                task.id?.let {
                    tasksRef.child(it).removeValue()
                        .addOnSuccessListener {
                            // NOTIFIKASI TUGAS DIHAPUS
                            Toast.makeText(context, "Tugas dihapus!", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, "Gagal menghapus: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size
}
package com.vina.post8_229

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.vina.post8_229.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val taskToEdit: Task? = null // Parameter baru untuk mode Edit
) {

    private val isEditMode: Boolean = taskToEdit != null

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // ** INISIALISASI DATA UNTUK MODE EDIT **
        if (isEditMode) {
            dialogBinding.editTextTitleTask.setText(taskToEdit?.title)
            dialogBinding.editTextDescription.setText(taskToEdit?.description)
            dialogBinding.editTextDeadline.setText(taskToEdit?.deadline)
        }

        // DATE PICKER INPUT (Pembatasan Tanggal Minimum Hari Ini)
        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            // Atur tanggal awal DatePickerDialog berdasarkan deadline yang sudah ada (jika mode edit)
            if (isEditMode && taskToEdit?.deadline != null) {
                try {
                    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val deadlineDate = format.parse(taskToEdit.deadline)
                    if (deadlineDate != null) {
                        calendar.time = deadlineDate
                    }
                } catch (e: Exception) {
                    // Biarkan tanggal inisialisasi tetap hari ini jika gagal parsing
                }
            }


            val datePicker = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)

                    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextDeadline.setText(format.format(cal.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // Terapkan Pembatasan Tanggal Minimum (Hari Ini)
            datePicker.datePicker.minDate = Calendar.getInstance().timeInMillis

            datePicker.show()
        }

        // Tentukan judul dan tombol berdasarkan mode
        val dialogTitle = if (isEditMode) "Edit Tugas" else "Tambah Tugas"
        val positiveButtonText = if (isEditMode) "Simpan" else "Tambah"

        MaterialAlertDialogBuilder(context)
            .setTitle(dialogTitle)
            .setView(dialogBinding.root)
            .setPositiveButton(positiveButtonText) { dialog, _ ->

                val title = dialogBinding.editTextTitleTask.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()
                val deadline = dialogBinding.editTextDeadline.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Data Tidak Boleh Kosong", Toast.LENGTH_SHORT).show()
                } else {
                    if (isEditMode) {
                        updateDataToFirebase(title, description, deadline)
                    } else {
                        saveDataToFirebase(title, description, deadline)
                    }
                }
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun saveDataToFirebase(title: String, description: String, deadline: String) {
        val id = tasksRef.push().key

        val task = Task(
            id = id,
            title = title,
            description = description,
            deadline = deadline,
            completed = false
        )

        id?.let {
            tasksRef.child(it).setValue(task)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas ditambahkan!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Fungsi baru untuk UPDATE data
    private fun updateDataToFirebase(title: String, description: String, deadline: String) {
        val taskId = taskToEdit?.id ?: return // Pastikan ID ada

        val updates = HashMap<String, Any?>()
        updates["title"] = title
        updates["description"] = description
        updates["deadline"] = deadline

        tasksRef.child(taskId).updateChildren(updates)
            .addOnSuccessListener {
                // NOTIFIKASI TUGAS DIPERBARUI
                Toast.makeText(context, "Tugas diperbarui!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
    }
}
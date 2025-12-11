package com.vina.post8_229

data class Task(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val deadline: String? = null,
    val completed: Boolean = false // untuk checklist
)
package com.example.universityapp.model

data class User(
    val id: Int,
    val email: String,
    val name: String,
    val role: String, // "student" | "teacher" | "news_editor"
    val group: String? = null,
    val password: String = "password",
    val managedGroups: List<String> = emptyList()
)

package com.example.universityapp.model

data class AuthSession(
    val user: User,
    val accessToken: String
)

package com.example.universityapp.data.repository

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthRepositoryTest {

    private val repository = AuthRepository()

    @Test
    fun `student login accepts regular student account`() {
        val user = repository.login(
            email = "alice@student.edu",
            password = "password",
            roleFromSelection = "student"
        )

        assertNotNull(user)
    }

    @Test
    fun `student login accepts news editor special account`() {
        val user = repository.login(
            email = "news@univ.edu",
            password = "news123",
            roleFromSelection = "student"
        )

        assertNotNull(user)
    }

    @Test
    fun `teacher login rejects news editor special account`() {
        val user = repository.login(
            email = "news@univ.edu",
            password = "news123",
            roleFromSelection = "teacher"
        )

        assertNull(user)
    }
}

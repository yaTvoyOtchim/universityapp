package com.example.universityapp.data.repository

import com.example.universityapp.model.User
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {

    private val repository = AuthRepository()

    @Test
    fun `student login accepts regular student account`() = runTest {
        val session = repository.login(
            email = "alice@student.edu",
            password = "password",
            roleFromSelection = "student"
        )

        assertNotNull(session)
        assertEquals(User.ROLE_STUDENT, session?.user?.baseRole)
    }

    @Test
    fun `student login accepts news editor special account`() = runTest {
        val session = repository.login(
            email = "news@univ.edu",
            password = "news123",
            roleFromSelection = "student"
        )

        assertNotNull(session)
        assertEquals(User.ROLE_STUDENT, session?.user?.baseRole)
        assertTrue(session?.user?.canManageNews() == true)
    }

    @Test
    fun `teacher login rejects news editor special account`() = runTest {
        val session = repository.login(
            email = "news@univ.edu",
            password = "news123",
            roleFromSelection = "teacher"
        )

        assertNull(session)
    }
}

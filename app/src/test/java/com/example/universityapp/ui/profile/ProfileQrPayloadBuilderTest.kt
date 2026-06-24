package com.example.universityapp.ui.profile

import com.example.universityapp.model.User
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileQrPayloadBuilderTest {

    @Test
    fun `student qr payload contains core identity fields and omits password`() {
        val user = User(
            id = 1,
            email = "alice@student.edu",
            name = "Alice Ivanova",
            baseRole = User.ROLE_STUDENT,
            group = "CS-101",
            password = "secret"
        )

        val payload = ProfileQrPayloadBuilder.build(user, issuedAt = "2026-04-20T09:00:00Z")

        assertTrue(payload.contains("type=university_profile"))
        assertTrue(payload.contains("version=1"))
        assertTrue(payload.contains("userId=1"))
        assertTrue(payload.contains("issuedAt=2026-04-20T09:00:00Z"))
        assertTrue(payload.contains("group=CS-101"))
        assertFalse(payload.contains("secret"))
    }

    @Test
    fun `teacher qr payload contains managed groups and sorted permissions`() {
        val user = User(
            id = 5,
            email = "teacher@univ.edu",
            name = "Teacher",
            baseRole = User.ROLE_TEACHER,
            managedGroups = listOf("CS-101", "CS-102"),
            permissions = setOf("manage_news", "export_reports")
        )

        val payload = ProfileQrPayloadBuilder.build(user, issuedAt = "2026-04-20T09:00:00Z")

        assertTrue(payload.contains("managedGroups=CS-101,CS-102"))
        assertTrue(payload.contains("permissions=export_reports,manage_news"))
    }
}

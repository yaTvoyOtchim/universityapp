package com.example.universityapp.data.repository

import com.example.universityapp.model.User

class AuthRepository {

    fun login(email: String, password: String, roleFromSelection: String?): User? {
        return UniversityStore.users.firstOrNull {
            it.email.equals(email, ignoreCase = true) &&
                it.password == password &&
                matchesSelectedRole(it.role, roleFromSelection)
        }
    }

    private fun matchesSelectedRole(actualRole: String, selectedRole: String?): Boolean {
        if (selectedRole == null) return true

        return when (selectedRole) {
            "student" -> actualRole == "student" || actualRole == "news_editor"
            else -> actualRole == selectedRole
        }
    }

    fun getUserById(userId: Int): User? = UniversityStore.users.firstOrNull { it.id == userId }

    fun getStudentsByGroup(group: String): List<User> {
        return UniversityStore.users.filter { it.role == "student" && it.group == group }
    }

    fun getManagedGroupsForTeacher(userId: Int): List<String> {
        return getUserById(userId)?.managedGroups.orEmpty()
    }
}

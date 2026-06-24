package com.example.universityapp.model

data class User(
    val id: Int,
    val email: String,
    val name: String,
    val baseRole: String,
    val group: String? = null,
    val password: String = "password",
    val managedGroups: List<String> = emptyList(),
    val permissions: Set<String> = emptySet()
) {
    fun isStudent(): Boolean = baseRole == ROLE_STUDENT

    fun isTeacher(): Boolean = baseRole == ROLE_TEACHER

    fun hasPermission(permission: String): Boolean = permission in permissions

    fun canManageNews(): Boolean = hasPermission(PERMISSION_MANAGE_NEWS)

    companion object {
        const val ROLE_STUDENT = "student"
        const val ROLE_TEACHER = "teacher"

        const val PERMISSION_MANAGE_NEWS = "manage_news"
    }
}

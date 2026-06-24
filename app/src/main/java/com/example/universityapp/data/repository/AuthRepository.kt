package com.example.universityapp.data.repository

import com.example.universityapp.data.source.DataSourceProvider
import com.example.universityapp.data.source.UsersDataSource
import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.User

class AuthRepository(
    private val usersDataSource: UsersDataSource = DataSourceProvider.usersDataSource
) {

    suspend fun login(email: String, password: String, roleFromSelection: String?): AuthSession? {
        return usersDataSource.login(email, password, roleFromSelection)
    }

    suspend fun getCurrentUser(): User? = usersDataSource.getCurrentUser()

    suspend fun getUserById(userId: Int): User? = usersDataSource.getUserById(userId)

    suspend fun getStudentsByGroup(group: String): List<User> {
        return usersDataSource.getStudentsByGroup(group)
    }

    suspend fun getManagedGroupsForTeacher(userId: Int): List<String> {
        return getUserById(userId)?.managedGroups.orEmpty()
    }
}

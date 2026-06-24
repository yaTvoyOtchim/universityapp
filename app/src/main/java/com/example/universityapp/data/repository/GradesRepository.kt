package com.example.universityapp.data.repository

import com.example.universityapp.data.source.GradesDataSource
import com.example.universityapp.data.source.DataSourceProvider
import com.example.universityapp.model.Grade

class GradesRepository(
    private val gradesDataSource: GradesDataSource = DataSourceProvider.gradesDataSource
) {

    suspend fun getGradesForUser(userId: Int): List<Grade> = gradesDataSource.getGradesForUser(userId)

    suspend fun addGrade(userId: Int, grade: Grade) {
        gradesDataSource.addGrade(userId, grade)
    }

    suspend fun updateGrade(userId: Int, grade: Grade) {
        gradesDataSource.updateGrade(userId, grade)
    }

    suspend fun deleteGrade(userId: Int, gradeId: Int) {
        gradesDataSource.deleteGrade(userId, gradeId)
    }
}

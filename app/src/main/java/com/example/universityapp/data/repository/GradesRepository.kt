package com.example.universityapp.data.repository

import com.example.universityapp.model.Grade

class GradesRepository {

    fun getGradesForUser(userId: Int): List<Grade> = UniversityStore.gradesByStudentId[userId]?.toList() ?: emptyList()

    fun addGrade(userId: Int, grade: Grade) {
        val list = UniversityStore.gradesByStudentId.getOrPut(userId) { mutableListOf() }
        list.add(grade)
    }

    fun updateGrade(userId: Int, grade: Grade) {
        val list = UniversityStore.gradesByStudentId[userId] ?: return
        val index = list.indexOfFirst { it.id == grade.id }
        if (index != -1) {
            list[index] = grade
        }
    }

    fun deleteGrade(userId: Int, gradeId: Int) {
        UniversityStore.gradesByStudentId[userId]?.removeAll { it.id == gradeId }
    }
}

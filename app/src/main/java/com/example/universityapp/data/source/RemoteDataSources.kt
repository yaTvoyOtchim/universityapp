package com.example.universityapp.data.source

import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceRecord
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.Grade
import com.example.universityapp.model.News
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.User
import com.example.universityapp.network.AttendanceMarkRequestDto
import com.example.universityapp.network.ApiService
import com.example.universityapp.network.LoginRequestDto
import com.example.universityapp.network.StartAttendanceSessionRequestDto
import com.example.universityapp.network.toDto
import com.example.universityapp.network.toModel
import com.example.universityapp.network.toSession
import retrofit2.HttpException

class RemoteUsersDataSource(
    private val apiService: ApiService
) : UsersDataSource {

    override suspend fun login(email: String, password: String, roleFromSelection: String?): AuthSession? {
        return try {
            apiService.login(LoginRequestDto(email, password, roleFromSelection)).toSession()
        } catch (exception: HttpException) {
            if (exception.code() in listOf(401, 403, 404)) {
                null
            } else {
                throw exception
            }
        }
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            apiService.getCurrentUser().toModel()
        } catch (exception: HttpException) {
            if (exception.code() in listOf(401, 403, 404)) {
                null
            } else {
                throw exception
            }
        }
    }

    override suspend fun getUserById(userId: Int): User? {
        return try {
            apiService.getUserById(userId).toModel()
        } catch (exception: HttpException) {
            if (exception.code() == 404) null else throw exception
        }
    }

    override suspend fun getStudentsByGroup(group: String): List<User> {
        return apiService.getStudentsByGroup(group).map { it.toModel() }
    }
}

class RemoteNewsDataSource(
    private val apiService: ApiService
) : NewsDataSource {

    override suspend fun getNews(): List<News> = apiService.getNews().map { it.toModel() }

    override suspend fun addNews(news: News) {
        apiService.createNews(news.toDto())
    }

    override suspend fun updateNews(news: News) {
        apiService.updateNews(news.id, news.toDto())
    }

    override suspend fun deleteNews(newsId: Int) {
        apiService.deleteNews(newsId)
    }
}

class RemoteScheduleDataSource(
    private val apiService: ApiService
) : ScheduleDataSource {

    override suspend fun getForGroup(group: String): List<Schedule> {
        return apiService.getSchedules(group).map { it.toModel() }
    }

    override suspend fun getForGroups(groups: List<String>): List<Schedule> {
        val result = mutableListOf<Schedule>()
        for (group in groups) {
            result += getForGroup(group)
        }
        return result
    }

    override suspend fun getAll(): List<Schedule> {
        return apiService.getSchedules().map { it.toModel() }
    }

    override suspend fun addSchedule(schedule: Schedule) {
        apiService.createSchedule(schedule.toDto())
    }

    override suspend fun updateSchedule(schedule: Schedule) {
        apiService.updateSchedule(schedule.id, schedule.toDto())
    }

    override suspend fun deleteSchedule(scheduleId: Int) {
        apiService.deleteSchedule(scheduleId)
    }
}

class RemoteGradesDataSource(
    private val apiService: ApiService
) : GradesDataSource {

    override suspend fun getGradesForUser(userId: Int): List<Grade> {
        return apiService.getGrades(userId).map { it.toModel() }
    }

    override suspend fun addGrade(userId: Int, grade: Grade) {
        apiService.createGrade(userId, grade.toDto())
    }

    override suspend fun updateGrade(userId: Int, grade: Grade) {
        apiService.updateGrade(grade.id, userId, grade.toDto())
    }

    override suspend fun deleteGrade(userId: Int, gradeId: Int) {
        apiService.deleteGrade(gradeId, userId)
    }
}

class RemoteAttendanceDataSource(
    private val apiService: ApiService
) : AttendanceDataSource {

    override suspend fun getOrCreateSession(schedule: Schedule, teacherId: Int): AttendanceSession {
        return apiService.startAttendanceSession(
            StartAttendanceSessionRequestDto(
                scheduleId = schedule.id,
                teacherId = teacherId
            )
        ).toModel()
    }

    override suspend fun getSession(sessionId: Int): AttendanceSession? {
        return try {
            apiService.getAttendanceSession(sessionId).toModel()
        } catch (exception: HttpException) {
            if (exception.code() == 404) null else throw exception
        }
    }

    override suspend fun getRecordsForSession(sessionId: Int): List<AttendanceRecord> {
        return apiService.getAttendanceRecords(sessionId).map { it.toModel() }
    }

    override suspend fun markAttendance(
        sessionId: Int,
        studentId: Int,
        status: AttendanceStatus,
        source: AttendanceSource,
        comment: String?
    ): AttendanceRecord {
        return apiService.markAttendance(
            sessionId = sessionId,
            request = AttendanceMarkRequestDto(
                studentId = studentId,
                status = status.name,
                source = source.name,
                comment = comment
            )
        ).toModel()
    }

    override suspend fun closeSession(sessionId: Int): AttendanceSession? {
        return try {
            apiService.closeAttendanceSession(sessionId).toModel()
        } catch (exception: HttpException) {
            if (exception.code() == 404) null else throw exception
        }
    }

    override suspend fun getAttendanceHistoryForStudent(studentId: Int): List<AttendanceHistoryItem> {
        return apiService.getAttendanceHistory(studentId).map { it.toModel() }
    }

    override suspend fun getAttendanceSummaryForStudent(studentId: Int): AttendanceSummary {
        return apiService.getAttendanceSummary(studentId).toModel()
    }
}

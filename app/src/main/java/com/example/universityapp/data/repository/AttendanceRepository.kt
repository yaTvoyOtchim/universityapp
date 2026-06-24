package com.example.universityapp.data.repository

import com.example.universityapp.data.source.AttendanceDataSource
import com.example.universityapp.data.source.DataSourceProvider
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceRecord
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.GroupAttendanceSummary
import com.example.universityapp.model.StudentAttendanceInsight
import com.example.universityapp.model.User

interface AttendanceRepository {
    suspend fun startOrResumeSession(scheduleId: Int, teacherId: Int): AttendanceSession?
    suspend fun getSession(sessionId: Int): AttendanceSession?
    suspend fun getRecordsForSession(sessionId: Int): List<AttendanceRecord>
    suspend fun getStudentsForSession(session: AttendanceSession): List<User>
    suspend fun markAttendance(
        sessionId: Int,
        studentId: Int,
        status: AttendanceStatus,
        source: AttendanceSource = AttendanceSource.MANUAL
    ): AttendanceRecord

    suspend fun closeSession(sessionId: Int): AttendanceSession?
    suspend fun getAttendanceHistoryForStudent(studentId: Int): List<AttendanceHistoryItem>
    suspend fun getAttendanceSummaryForStudent(studentId: Int): AttendanceSummary
    suspend fun getAttendanceInsightsForGroup(group: String): List<StudentAttendanceInsight>
    suspend fun getGroupAttendanceSummary(group: String): GroupAttendanceSummary
}

class DefaultAttendanceRepository(
    private val attendanceDataSource: AttendanceDataSource = DataSourceProvider.attendanceDataSource,
    private val scheduleRepository: ScheduleRepository = ScheduleRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : AttendanceRepository {

    override suspend fun startOrResumeSession(scheduleId: Int, teacherId: Int): AttendanceSession? {
        val schedule = scheduleRepository.getAll().firstOrNull { it.id == scheduleId } ?: return null
        val teacher = authRepository.getUserById(teacherId) ?: return null
        if (!teacher.isTeacher() || schedule.group !in teacher.managedGroups) return null

        return attendanceDataSource.getOrCreateSession(schedule, teacherId)
    }

    override suspend fun getSession(sessionId: Int): AttendanceSession? = attendanceDataSource.getSession(sessionId)

    override suspend fun getRecordsForSession(sessionId: Int): List<AttendanceRecord> {
        return attendanceDataSource.getRecordsForSession(sessionId)
    }

    override suspend fun getStudentsForSession(session: AttendanceSession): List<User> {
        return authRepository.getStudentsByGroup(session.group)
    }

    override suspend fun markAttendance(
        sessionId: Int,
        studentId: Int,
        status: AttendanceStatus,
        source: AttendanceSource
    ): AttendanceRecord {
        val session = attendanceDataSource.getSession(sessionId)
            ?: throw IllegalArgumentException("Attendance session does not exist")
        if (session.state == AttendanceSessionState.CLOSED) {
            throw IllegalStateException("Attendance session is already closed")
        }

        val student = authRepository.getUserById(studentId)
            ?: throw IllegalArgumentException("Student does not exist")
        if (!student.isStudent() || student.group != session.group) {
            throw IllegalArgumentException("Student is not a member of this attendance group")
        }

        return attendanceDataSource.markAttendance(
            sessionId = sessionId,
            studentId = studentId,
            status = status,
            source = source
        )
    }

    override suspend fun closeSession(sessionId: Int): AttendanceSession? {
        return attendanceDataSource.closeSession(sessionId)
    }

    override suspend fun getAttendanceHistoryForStudent(studentId: Int): List<AttendanceHistoryItem> {
        return attendanceDataSource.getAttendanceHistoryForStudent(studentId)
    }

    override suspend fun getAttendanceSummaryForStudent(studentId: Int): AttendanceSummary {
        return attendanceDataSource.getAttendanceSummaryForStudent(studentId)
    }

    override suspend fun getAttendanceInsightsForGroup(group: String): List<StudentAttendanceInsight> {
        return authRepository.getStudentsByGroup(group)
            .sortedBy { it.name }
            .map { student ->
                StudentAttendanceInsight(
                    studentId = student.id,
                    studentName = student.name,
                    group = student.group.orEmpty(),
                    attendanceSummary = attendanceDataSource.getAttendanceSummaryForStudent(student.id)
                )
            }
    }

    override suspend fun getGroupAttendanceSummary(group: String): GroupAttendanceSummary {
        val insights = getAttendanceInsightsForGroup(group)
        val totalStudents = insights.size
        val averageAttendancePercent = if (totalStudents == 0) {
            0
        } else {
            insights.sumOf { it.attendanceSummary.attendancePercent } / totalStudents
        }

        return GroupAttendanceSummary(
            group = group,
            totalStudents = totalStudents,
            averageAttendancePercent = averageAttendancePercent,
            highRiskCount = insights.count { it.attendanceSummary.hasAttendanceData && it.attendanceSummary.riskLevel == AttendanceRiskLevel.HIGH },
            mediumRiskCount = insights.count { it.attendanceSummary.hasAttendanceData && it.attendanceSummary.riskLevel == AttendanceRiskLevel.MEDIUM },
            lowRiskCount = insights.count { it.attendanceSummary.hasAttendanceData && it.attendanceSummary.riskLevel == AttendanceRiskLevel.LOW }
        )
    }
}

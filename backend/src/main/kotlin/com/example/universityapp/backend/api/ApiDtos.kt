package com.example.universityapp.backend.api

data class LoginRequestDto(
    val email: String,
    val password: String,
    val role: String?
)

data class AuthResponseDto(
    val accessToken: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val email: String,
    val name: String,
    val baseRole: String,
    val group: String? = null,
    val password: String? = null,
    val managedGroups: List<String> = emptyList(),
    val permissions: List<String> = emptyList()
)

data class NewsDto(
    val id: Int,
    val title: String,
    val content: String,
    val date: String
)

data class ScheduleDto(
    val id: Int,
    val subject: String,
    val time: String,
    val teacher: String,
    val room: String,
    val group: String
)

data class GradeDto(
    val id: Int,
    val subject: String,
    val score: String
)

data class AttendanceSessionDto(
    val id: Int,
    val scheduleId: Int,
    val subject: String,
    val group: String,
    val teacherId: Int,
    val lessonDate: String,
    val startedAt: String,
    val closedAt: String? = null,
    val state: String
)

data class AttendanceRecordDto(
    val id: Int,
    val sessionId: Int,
    val studentId: Int,
    val status: String,
    val source: String,
    val markedAt: String,
    val comment: String? = null
)

data class AttendanceMarkRequestDto(
    val studentId: Int,
    val status: String,
    val source: String = "MANUAL",
    val comment: String? = null
)

data class StartAttendanceSessionRequestDto(
    val scheduleId: Int,
    val teacherId: Int
)

data class AttendanceHistoryItemDto(
    val sessionId: Int,
    val scheduleId: Int,
    val subject: String,
    val group: String,
    val lessonDate: String,
    val status: String,
    val source: String
)

data class AttendanceSummaryDto(
    val totalSessions: Int,
    val presentCount: Int,
    val lateCount: Int,
    val absentCount: Int,
    val excusedCount: Int,
    val attendancePercent: Int,
    val riskLevel: String
)

data class HealthResponse(
    val status: String
)

data class ErrorResponse(
    val message: String
)

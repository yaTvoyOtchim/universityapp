package com.example.universityapp.model

enum class AttendanceStatus {
    PRESENT,
    LATE,
    ABSENT,
    EXCUSED
}

enum class AttendanceSource {
    MANUAL,
    QR
}

enum class AttendanceSessionState {
    OPEN,
    CLOSED
}

enum class AttendanceRiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

data class AttendanceSession(
    val id: Int,
    val scheduleId: Int,
    val subject: String,
    val group: String,
    val teacherId: Int,
    val lessonDate: String,
    val startedAt: String,
    val closedAt: String? = null,
    val state: AttendanceSessionState = AttendanceSessionState.OPEN
)

data class AttendanceRecord(
    val id: Int,
    val sessionId: Int,
    val studentId: Int,
    val status: AttendanceStatus,
    val source: AttendanceSource = AttendanceSource.MANUAL,
    val markedAt: String,
    val comment: String? = null
)

data class AttendanceHistoryItem(
    val sessionId: Int,
    val scheduleId: Int,
    val subject: String,
    val group: String,
    val lessonDate: String,
    val status: AttendanceStatus,
    val source: AttendanceSource
)

data class AttendanceSummary(
    val totalSessions: Int,
    val presentCount: Int,
    val lateCount: Int,
    val absentCount: Int,
    val excusedCount: Int,
    val attendancePercent: Int,
    val riskLevel: AttendanceRiskLevel
) {
    val hasAttendanceData: Boolean
        get() = totalSessions > 0
}

data class StudentAttendanceInsight(
    val studentId: Int,
    val studentName: String,
    val group: String,
    val attendanceSummary: AttendanceSummary
)

data class GroupAttendanceSummary(
    val group: String,
    val totalStudents: Int,
    val averageAttendancePercent: Int,
    val highRiskCount: Int,
    val mediumRiskCount: Int,
    val lowRiskCount: Int
)

data class QrIdentityPayload(
    val userId: Int,
    val group: String? = null,
    val issuedAt: String,
    val signature: String? = null,
    val type: String = "university_attendance",
    val version: Int = 1
)

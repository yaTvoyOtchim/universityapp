package com.example.universityapp.network

import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceRecord
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.Grade
import com.example.universityapp.model.GroupAttendanceSummary
import com.example.universityapp.model.News
import com.example.universityapp.model.QrIdentityPayload
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.StudentAttendanceInsight
import com.example.universityapp.model.User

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
    val source: String = AttendanceSource.MANUAL.name,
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

data class StudentAttendanceInsightDto(
    val studentId: Int,
    val studentName: String,
    val group: String,
    val attendanceSummary: AttendanceSummaryDto
)

data class GroupAttendanceSummaryDto(
    val group: String,
    val totalStudents: Int,
    val averageAttendancePercent: Int,
    val highRiskCount: Int,
    val mediumRiskCount: Int,
    val lowRiskCount: Int
)

data class QrIdentityPayloadDto(
    val userId: Int,
    val group: String? = null,
    val issuedAt: String,
    val signature: String? = null,
    val type: String = "university_attendance",
    val version: Int = 1
)

fun UserDto.toModel(): User = User(
    id = id,
    email = email,
    name = name,
    baseRole = baseRole,
    group = group,
    password = password.orEmpty(),
    managedGroups = managedGroups,
    permissions = permissions.toSet()
)

fun AuthResponseDto.toSession(): AuthSession = AuthSession(
    user = user.toModel(),
    accessToken = accessToken
)

fun User.toDto(): UserDto = UserDto(
    id = id,
    email = email,
    name = name,
    baseRole = baseRole,
    group = group,
    password = password.ifEmpty { null },
    managedGroups = managedGroups,
    permissions = permissions.toList()
)

fun NewsDto.toModel(): News = News(
    id = id,
    title = title,
    content = content,
    date = date
)

fun News.toDto(): NewsDto = NewsDto(
    id = id,
    title = title,
    content = content,
    date = date
)

fun ScheduleDto.toModel(): Schedule = Schedule(
    id = id,
    subject = subject,
    time = time,
    teacher = teacher,
    room = room,
    group = group
)

fun Schedule.toDto(): ScheduleDto = ScheduleDto(
    id = id,
    subject = subject,
    time = time,
    teacher = teacher,
    room = room,
    group = group
)

fun GradeDto.toModel(): Grade = Grade(
    id = id,
    subject = subject,
    score = score
)

fun Grade.toDto(): GradeDto = GradeDto(
    id = id,
    subject = subject,
    score = score
)

fun AttendanceSessionDto.toModel(): AttendanceSession = AttendanceSession(
    id = id,
    scheduleId = scheduleId,
    subject = subject,
    group = group,
    teacherId = teacherId,
    lessonDate = lessonDate,
    startedAt = startedAt,
    closedAt = closedAt,
    state = AttendanceSessionState.valueOf(state)
)

fun AttendanceSession.toDto(): AttendanceSessionDto = AttendanceSessionDto(
    id = id,
    scheduleId = scheduleId,
    subject = subject,
    group = group,
    teacherId = teacherId,
    lessonDate = lessonDate,
    startedAt = startedAt,
    closedAt = closedAt,
    state = state.name
)

fun AttendanceRecordDto.toModel(): AttendanceRecord = AttendanceRecord(
    id = id,
    sessionId = sessionId,
    studentId = studentId,
    status = AttendanceStatus.valueOf(status),
    source = AttendanceSource.valueOf(source),
    markedAt = markedAt,
    comment = comment
)

fun AttendanceRecord.toDto(): AttendanceRecordDto = AttendanceRecordDto(
    id = id,
    sessionId = sessionId,
    studentId = studentId,
    status = status.name,
    source = source.name,
    markedAt = markedAt,
    comment = comment
)

fun AttendanceHistoryItemDto.toModel(): AttendanceHistoryItem = AttendanceHistoryItem(
    sessionId = sessionId,
    scheduleId = scheduleId,
    subject = subject,
    group = group,
    lessonDate = lessonDate,
    status = AttendanceStatus.valueOf(status),
    source = AttendanceSource.valueOf(source)
)

fun AttendanceHistoryItem.toDto(): AttendanceHistoryItemDto = AttendanceHistoryItemDto(
    sessionId = sessionId,
    scheduleId = scheduleId,
    subject = subject,
    group = group,
    lessonDate = lessonDate,
    status = status.name,
    source = source.name
)

fun AttendanceSummaryDto.toModel(): AttendanceSummary = AttendanceSummary(
    totalSessions = totalSessions,
    presentCount = presentCount,
    lateCount = lateCount,
    absentCount = absentCount,
    excusedCount = excusedCount,
    attendancePercent = attendancePercent,
    riskLevel = AttendanceRiskLevel.valueOf(riskLevel)
)

fun AttendanceSummary.toDto(): AttendanceSummaryDto = AttendanceSummaryDto(
    totalSessions = totalSessions,
    presentCount = presentCount,
    lateCount = lateCount,
    absentCount = absentCount,
    excusedCount = excusedCount,
    attendancePercent = attendancePercent,
    riskLevel = riskLevel.name
)

fun StudentAttendanceInsightDto.toModel(): StudentAttendanceInsight = StudentAttendanceInsight(
    studentId = studentId,
    studentName = studentName,
    group = group,
    attendanceSummary = attendanceSummary.toModel()
)

fun StudentAttendanceInsight.toDto(): StudentAttendanceInsightDto = StudentAttendanceInsightDto(
    studentId = studentId,
    studentName = studentName,
    group = group,
    attendanceSummary = attendanceSummary.toDto()
)

fun GroupAttendanceSummaryDto.toModel(): GroupAttendanceSummary = GroupAttendanceSummary(
    group = group,
    totalStudents = totalStudents,
    averageAttendancePercent = averageAttendancePercent,
    highRiskCount = highRiskCount,
    mediumRiskCount = mediumRiskCount,
    lowRiskCount = lowRiskCount
)

fun GroupAttendanceSummary.toDto(): GroupAttendanceSummaryDto = GroupAttendanceSummaryDto(
    group = group,
    totalStudents = totalStudents,
    averageAttendancePercent = averageAttendancePercent,
    highRiskCount = highRiskCount,
    mediumRiskCount = mediumRiskCount,
    lowRiskCount = lowRiskCount
)

fun QrIdentityPayloadDto.toModel(): QrIdentityPayload = QrIdentityPayload(
    userId = userId,
    group = group,
    issuedAt = issuedAt,
    signature = signature,
    type = type,
    version = version
)

fun QrIdentityPayload.toDto(): QrIdentityPayloadDto = QrIdentityPayloadDto(
    userId = userId,
    group = group,
    issuedAt = issuedAt,
    signature = signature,
    type = type,
    version = version
)

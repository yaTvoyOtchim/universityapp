package com.example.universityapp.data.source

import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceRecord
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.Schedule
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Collections

interface AttendanceDataSource {
    suspend fun getOrCreateSession(schedule: Schedule, teacherId: Int): AttendanceSession
    suspend fun getSession(sessionId: Int): AttendanceSession?
    suspend fun getRecordsForSession(sessionId: Int): List<AttendanceRecord>
    suspend fun markAttendance(
        sessionId: Int,
        studentId: Int,
        status: AttendanceStatus,
        source: AttendanceSource = AttendanceSource.MANUAL,
        comment: String? = null
    ): AttendanceRecord

    suspend fun closeSession(sessionId: Int): AttendanceSession?
    suspend fun getAttendanceHistoryForStudent(studentId: Int): List<AttendanceHistoryItem>
    suspend fun getAttendanceSummaryForStudent(studentId: Int): AttendanceSummary
}

class InMemoryAttendanceDataSource : AttendanceDataSource {

    private val sessions: MutableList<AttendanceSession> = Collections.synchronizedList(
        mutableListOf(
            AttendanceSession(
                id = 1, scheduleId = 1, subject = "Математика", group = "CS-101",
                teacherId = 5, lessonDate = "2026-04-01",
                startedAt = "2026-04-01T09:00:00", closedAt = "2026-04-01T10:30:00",
                state = AttendanceSessionState.CLOSED
            ),
            AttendanceSession(
                id = 2, scheduleId = 3, subject = "Программирование", group = "CS-101",
                teacherId = 5, lessonDate = "2026-04-03",
                startedAt = "2026-04-03T13:00:00", closedAt = "2026-04-03T14:30:00",
                state = AttendanceSessionState.CLOSED
            ),
            AttendanceSession(
                id = 3, scheduleId = 6, subject = "Дискретная математика", group = "CS-201",
                teacherId = 6, lessonDate = "2026-04-02",
                startedAt = "2026-04-02T11:00:00", closedAt = "2026-04-02T12:30:00",
                state = AttendanceSessionState.CLOSED
            )
        )
    )

    private val records: MutableList<AttendanceRecord> = Collections.synchronizedList(
        mutableListOf(
            AttendanceRecord(1, 1, 1, AttendanceStatus.PRESENT, AttendanceSource.MANUAL, "2026-04-01T09:03:00"),
            AttendanceRecord(2, 1, 2, AttendanceStatus.LATE,    AttendanceSource.MANUAL, "2026-04-01T09:12:00"),
            AttendanceRecord(3, 2, 1, AttendanceStatus.ABSENT,  AttendanceSource.MANUAL, "2026-04-03T13:30:00"),
            AttendanceRecord(4, 2, 2, AttendanceStatus.PRESENT, AttendanceSource.MANUAL, "2026-04-03T13:05:00"),
            AttendanceRecord(5, 3, 4, AttendanceStatus.PRESENT, AttendanceSource.MANUAL, "2026-04-02T11:02:00")
        )
    )

    @Volatile private var nextSessionId = 4
    @Volatile private var nextRecordId  = 6

    override suspend fun getOrCreateSession(schedule: Schedule, teacherId: Int): AttendanceSession {
        val lessonDate = LocalDate.now().toString()
        synchronized(sessions) {
            val existing = sessions.firstOrNull {
                it.scheduleId == schedule.id &&
                    it.teacherId == teacherId &&
                    it.lessonDate == lessonDate &&
                    it.state == AttendanceSessionState.OPEN
            }
            if (existing != null) return existing

            return AttendanceSession(
                id = nextSessionId++,
                scheduleId = schedule.id,
                subject = schedule.subject,
                group = schedule.group,
                teacherId = teacherId,
                lessonDate = lessonDate,
                startedAt = LocalDateTime.now().toString()
            ).also(sessions::add)
        }
    }

    override suspend fun getSession(sessionId: Int): AttendanceSession? =
        synchronized(sessions) { sessions.firstOrNull { it.id == sessionId } }

    override suspend fun getRecordsForSession(sessionId: Int): List<AttendanceRecord> =
        synchronized(records) {
            records.filter { it.sessionId == sessionId }.sortedBy { it.studentId }
        }

    override suspend fun markAttendance(
        sessionId: Int,
        studentId: Int,
        status: AttendanceStatus,
        source: AttendanceSource,
        comment: String?
    ): AttendanceRecord {
        synchronized(records) {
            val existingIndex = records.indexOfFirst {
                it.sessionId == sessionId && it.studentId == studentId
            }
            val updatedRecord = AttendanceRecord(
                id = records.getOrNull(existingIndex)?.id ?: nextRecordId++,
                sessionId = sessionId,
                studentId = studentId,
                status = status,
                source = source,
                markedAt = LocalDateTime.now().toString(),
                comment = comment
            )
            if (existingIndex >= 0) {
                records[existingIndex] = updatedRecord
            } else {
                records.add(updatedRecord)
            }
            return updatedRecord
        }
    }

    override suspend fun closeSession(sessionId: Int): AttendanceSession? {
        synchronized(sessions) {
            val index = sessions.indexOfFirst { it.id == sessionId }
            if (index < 0) return null
            if (sessions[index].state == AttendanceSessionState.CLOSED) return sessions[index]

            val closedSession = sessions[index].copy(
                state = AttendanceSessionState.CLOSED,
                closedAt = LocalDateTime.now().toString()
            )
            sessions[index] = closedSession
            return closedSession
        }
    }

    override suspend fun getAttendanceHistoryForStudent(studentId: Int): List<AttendanceHistoryItem> {
        val sessionSnapshot = synchronized(sessions) { sessions.toList() }
        val recordSnapshot  = synchronized(records)  { records.toList() }

        return recordSnapshot
            .filter { it.studentId == studentId }
            .mapNotNull { record ->
                val session = sessionSnapshot.firstOrNull { it.id == record.sessionId }
                    ?: return@mapNotNull null
                AttendanceHistoryItem(
                    sessionId   = session.id,
                    scheduleId  = session.scheduleId,
                    subject     = session.subject,
                    group       = session.group,
                    lessonDate  = session.lessonDate,
                    status      = record.status,
                    source      = record.source
                )
            }
            .sortedByDescending { it.lessonDate }
    }

    override suspend fun getAttendanceSummaryForStudent(studentId: Int): AttendanceSummary {
        val history = getAttendanceHistoryForStudent(studentId)
        val total        = history.size
        val presentCount = history.count { it.status == AttendanceStatus.PRESENT }
        val lateCount    = history.count { it.status == AttendanceStatus.LATE }
        val absentCount  = history.count { it.status == AttendanceStatus.ABSENT }
        val excusedCount = history.count { it.status == AttendanceStatus.EXCUSED }
        val counted      = total - excusedCount
        val attendancePct = if (counted == 0) 0
            else ((presentCount * 100) + (lateCount * 50)) / counted

        return AttendanceSummary(
            totalSessions     = total,
            presentCount      = presentCount,
            lateCount         = lateCount,
            absentCount       = absentCount,
            excusedCount      = excusedCount,
            attendancePercent = attendancePct,
            riskLevel = if (counted == 0) AttendanceRiskLevel.LOW
                        else calculateRiskLevel(attendancePct)
        )
    }

    private fun calculateRiskLevel(pct: Int): AttendanceRiskLevel = when {
        pct < 70 -> AttendanceRiskLevel.HIGH
        pct < 85 -> AttendanceRiskLevel.MEDIUM
        else     -> AttendanceRiskLevel.LOW
    }
}

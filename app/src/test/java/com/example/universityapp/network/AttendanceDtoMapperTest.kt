package com.example.universityapp.network

import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.QrIdentityPayload
import org.junit.Assert.assertEquals
import org.junit.Test

class AttendanceDtoMapperTest {

    @Test
    fun `attendance session dto round trip preserves backend fields`() {
        val session = AttendanceSession(
            id = 10,
            scheduleId = 3,
            subject = "Programming",
            group = "CS-101",
            teacherId = 5,
            lessonDate = "2026-04-20",
            startedAt = "2026-04-20T09:00:00",
            closedAt = "2026-04-20T10:30:00",
            state = AttendanceSessionState.CLOSED
        )

        val restored = session.toDto().toModel()

        assertEquals(session, restored)
    }

    @Test
    fun `attendance summary dto round trip preserves risk level`() {
        val summary = AttendanceSummary(
            totalSessions = 4,
            presentCount = 2,
            lateCount = 1,
            absentCount = 1,
            excusedCount = 0,
            attendancePercent = 62,
            riskLevel = AttendanceRiskLevel.HIGH
        )

        val restored = summary.toDto().toModel()

        assertEquals(summary, restored)
    }

    @Test
    fun `mark request dto uses enum names expected by backend`() {
        val request = AttendanceMarkRequestDto(
            studentId = 1,
            status = AttendanceStatus.LATE.name,
            source = AttendanceSource.QR.name
        )

        assertEquals("LATE", request.status)
        assertEquals("QR", request.source)
    }

    @Test
    fun `qr payload dto round trip preserves issued at and signature`() {
        val payload = QrIdentityPayload(
            userId = 1,
            group = "CS-101",
            issuedAt = "2026-04-20T09:00:00Z",
            signature = "signed"
        )

        val restored = payload.toDto().toModel()

        assertEquals(payload, restored)
    }
}

package com.example.universityapp.data.repository

import com.example.universityapp.data.source.InMemoryAttendanceDataSource
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.AttendanceStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceRepositoryTest {

    @Test
    fun `startOrResumeSession reuses open session for the same schedule and teacher`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val firstSession = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)
        val secondSession = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)

        assertNotNull(firstSession)
        assertEquals(firstSession?.id, secondSession?.id)
    }

    @Test
    fun `attendance summary for seeded student is calculated correctly`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val summary = repository.getAttendanceSummaryForStudent(studentId = 1)

        assertEquals(2, summary.totalSessions)
        assertEquals(1, summary.presentCount)
        assertEquals(0, summary.lateCount)
        assertEquals(1, summary.absentCount)
        assertEquals(50, summary.attendancePercent)
        assertEquals(AttendanceRiskLevel.HIGH, summary.riskLevel)
    }

    @Test
    fun `late attendance counts as half presence for percent and risk`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val summary = repository.getAttendanceSummaryForStudent(studentId = 2)

        assertEquals(2, summary.totalSessions)
        assertEquals(1, summary.presentCount)
        assertEquals(1, summary.lateCount)
        assertEquals(75, summary.attendancePercent)
        assertEquals(AttendanceRiskLevel.MEDIUM, summary.riskLevel)
        assertTrue(summary.hasAttendanceData)
    }

    @Test
    fun `excused attendance is tracked but does not reduce percent`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )
        val session = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)!!

        repository.markAttendance(session.id, studentId = 1, status = AttendanceStatus.EXCUSED)

        val summary = repository.getAttendanceSummaryForStudent(studentId = 1)

        assertEquals(3, summary.totalSessions)
        assertEquals(1, summary.excusedCount)
        assertEquals(50, summary.attendancePercent)
        assertEquals(AttendanceRiskLevel.HIGH, summary.riskLevel)
    }

    @Test
    fun `student with no attendance history has no data and low risk`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val summary = repository.getAttendanceSummaryForStudent(studentId = 3)

        assertEquals(0, summary.totalSessions)
        assertEquals(0, summary.attendancePercent)
        assertEquals(AttendanceRiskLevel.LOW, summary.riskLevel)
        assertFalse(summary.hasAttendanceData)
    }

    @Test
    fun `markAttendance updates existing student record instead of duplicating it`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val session = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)!!
        repository.markAttendance(session.id, studentId = 1, status = AttendanceStatus.PRESENT)
        repository.markAttendance(session.id, studentId = 1, status = AttendanceStatus.LATE)

        val records = repository.getRecordsForSession(session.id).filter { it.studentId == 1 }

        assertEquals(1, records.size)
        assertEquals(AttendanceStatus.LATE, records.first().status)
    }

    @Test
    fun `markAttendance rejects students outside session group`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )
        val session = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)!!

        val exception = runCatching {
            repository.markAttendance(session.id, studentId = 4, status = AttendanceStatus.PRESENT)
        }.exceptionOrNull()

        assertTrue(exception is IllegalArgumentException)
    }

    @Test
    fun `closeSession closes open session and stays idempotent`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )
        val session = repository.startOrResumeSession(scheduleId = 1, teacherId = 5)!!

        val closedSession = repository.closeSession(session.id)
        val secondClose = repository.closeSession(session.id)

        assertEquals(AttendanceSessionState.CLOSED, closedSession?.state)
        assertEquals(closedSession?.closedAt, secondClose?.closedAt)
    }

    @Test
    fun `teacher cannot start attendance session for unmanaged group`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val session = repository.startOrResumeSession(scheduleId = 1, teacherId = 6)

        assertNull(session)
    }

    @Test
    fun `group attendance summary aggregates student risks and average percent`() = runTest {
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )

        val summary = repository.getGroupAttendanceSummary("CS-101")

        assertEquals("CS-101", summary.group)
        assertEquals(2, summary.totalStudents)
        assertEquals(62, summary.averageAttendancePercent)
        assertEquals(1, summary.highRiskCount)
        assertEquals(1, summary.mediumRiskCount)
        assertEquals(0, summary.lowRiskCount)
    }
}

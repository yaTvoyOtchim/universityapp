package com.example.universityapp.backend.repository

import com.example.universityapp.backend.api.AttendanceHistoryItemDto
import com.example.universityapp.backend.api.AttendanceMarkRequestDto
import com.example.universityapp.backend.api.AttendanceRecordDto
import com.example.universityapp.backend.api.AttendanceSessionDto
import com.example.universityapp.backend.api.AttendanceSummaryDto
import com.example.universityapp.backend.api.GradeDto
import com.example.universityapp.backend.api.LoginRequestDto
import com.example.universityapp.backend.api.NewsDto
import com.example.universityapp.backend.api.ScheduleDto
import com.example.universityapp.backend.api.UserDto
import com.example.universityapp.backend.db.DatabaseFactory
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Statement
import java.sql.Types
import java.time.LocalDate
import java.time.LocalDateTime

sealed interface LoginResult {
    data class Success(val user: UserDto) : LoginResult
    data object InvalidCredentials : LoginResult
    data object RoleMismatch : LoginResult
}

class UniversityRepository {

    suspend fun authenticate(request: LoginRequestDto): LoginResult = DatabaseFactory.dbQuery { connection ->
        val userRow = findUserRowByEmail(connection, request.email) ?: return@dbQuery LoginResult.InvalidCredentials
        if (userRow.password != request.password) {
            return@dbQuery LoginResult.InvalidCredentials
        }
        if (request.role != null && request.role != userRow.baseRole) {
            return@dbQuery LoginResult.RoleMismatch
        }

        LoginResult.Success(loadUser(connection, userRow))
    }

    suspend fun getUserById(userId: Int): UserDto? = DatabaseFactory.dbQuery { connection ->
        val userRow = findUserRowById(connection, userId) ?: return@dbQuery null
        loadUser(connection, userRow)
    }

    suspend fun getStudentsByGroup(group: String): List<UserDto> = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            SELECT id, email, name, base_role, group_code, password
            FROM users
            WHERE base_role = 'student' AND group_code = ?
            ORDER BY id
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, group)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(loadUser(connection, resultSet.toUserRow()))
                    }
                }
            }
        }
    }

    suspend fun getNews(): List<NewsDto> = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            SELECT id, title, content, news_date
            FROM news
            ORDER BY news_date DESC, id DESC
            """.trimIndent()
        ).use { statement ->
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(
                            NewsDto(
                                id = resultSet.getInt("id"),
                                title = resultSet.getString("title"),
                                content = resultSet.getString("content"),
                                date = resultSet.getString("news_date")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun createNews(news: NewsDto): NewsDto = DatabaseFactory.dbQuery { connection ->
        val created = news.copy(id = nextId(connection, "news"))
        connection.prepareStatement(
            """
            INSERT INTO news (id, title, content, news_date)
            VALUES (?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, created.id)
            statement.setString(2, created.title)
            statement.setString(3, created.content)
            statement.setString(4, created.date)
            statement.executeUpdate()
        }
        created
    }

    suspend fun updateNews(newsId: Int, news: NewsDto): NewsDto? = DatabaseFactory.dbQuery { connection ->
        val updated = news.copy(id = newsId)
        connection.prepareStatement(
            """
            UPDATE news
            SET title = ?, content = ?, news_date = ?
            WHERE id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, updated.title)
            statement.setString(2, updated.content)
            statement.setString(3, updated.date)
            statement.setInt(4, newsId)
            if (statement.executeUpdate() == 0) {
                null
            } else {
                updated
            }
        }
    }

    suspend fun deleteNews(newsId: Int): Boolean = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement("DELETE FROM news WHERE id = ?").use { statement ->
            statement.setInt(1, newsId)
            statement.executeUpdate() > 0
        }
    }

    suspend fun getSchedules(group: String?): List<ScheduleDto> = DatabaseFactory.dbQuery { connection ->
        val sql = if (group.isNullOrBlank()) {
            """
            SELECT id, subject, lesson_time, teacher_name, room, group_code
            FROM schedules
            ORDER BY group_code, lesson_time, id
            """.trimIndent()
        } else {
            """
            SELECT id, subject, lesson_time, teacher_name, room, group_code
            FROM schedules
            WHERE group_code = ?
            ORDER BY lesson_time, id
            """.trimIndent()
        }

        connection.prepareStatement(sql).use { statement ->
            if (!group.isNullOrBlank()) {
                statement.setString(1, group)
            }
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(resultSet.toScheduleDto())
                    }
                }
            }
        }
    }

    suspend fun createSchedule(schedule: ScheduleDto): ScheduleDto = DatabaseFactory.dbQuery { connection ->
        val created = schedule.copy(id = nextId(connection, "schedules"))
        connection.prepareStatement(
            """
            INSERT INTO schedules (id, subject, lesson_time, teacher_name, room, group_code)
            VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            fillScheduleForInsert(statement, created)
            statement.executeUpdate()
        }
        created
    }

    suspend fun updateSchedule(scheduleId: Int, schedule: ScheduleDto): ScheduleDto? = DatabaseFactory.dbQuery { connection ->
        val updated = schedule.copy(id = scheduleId)
        connection.prepareStatement(
            """
            UPDATE schedules
            SET subject = ?, lesson_time = ?, teacher_name = ?, room = ?, group_code = ?
            WHERE id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, updated.subject)
            statement.setString(2, updated.time)
            statement.setString(3, updated.teacher)
            statement.setString(4, updated.room)
            statement.setString(5, updated.group)
            statement.setInt(6, scheduleId)
            if (statement.executeUpdate() == 0) {
                null
            } else {
                updated
            }
        }
    }

    suspend fun deleteSchedule(scheduleId: Int): Boolean = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement("DELETE FROM schedules WHERE id = ?").use { statement ->
            statement.setInt(1, scheduleId)
            statement.executeUpdate() > 0
        }
    }

    suspend fun getGrades(studentId: Int): List<GradeDto> = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            SELECT id, subject, score
            FROM grades
            WHERE student_id = ?
            ORDER BY id
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, studentId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(
                            GradeDto(
                                id = resultSet.getInt("id"),
                                subject = resultSet.getString("subject"),
                                score = resultSet.getString("score")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun createGrade(studentId: Int, grade: GradeDto): GradeDto = DatabaseFactory.dbQuery { connection ->
        val created = grade.copy(id = nextId(connection, "grades"))
        connection.prepareStatement(
            """
            INSERT INTO grades (id, student_id, subject, score)
            VALUES (?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, created.id)
            statement.setInt(2, studentId)
            statement.setString(3, created.subject)
            statement.setString(4, created.score)
            statement.executeUpdate()
        }
        created
    }

    suspend fun updateGrade(studentId: Int, gradeId: Int, grade: GradeDto): GradeDto? = DatabaseFactory.dbQuery { connection ->
        val updated = grade.copy(id = gradeId)
        connection.prepareStatement(
            """
            UPDATE grades
            SET subject = ?, score = ?
            WHERE id = ? AND student_id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, updated.subject)
            statement.setString(2, updated.score)
            statement.setInt(3, gradeId)
            statement.setInt(4, studentId)
            if (statement.executeUpdate() == 0) {
                null
            } else {
                updated
            }
        }
    }

    suspend fun deleteGrade(studentId: Int, gradeId: Int): Boolean = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            DELETE FROM grades
            WHERE id = ? AND student_id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, gradeId)
            statement.setInt(2, studentId)
            statement.executeUpdate() > 0
        }
    }

    suspend fun startOrResumeAttendanceSession(scheduleId: Int, teacherId: Int): AttendanceSessionDto? =
        DatabaseFactory.dbQuery { connection ->
            val schedule = getScheduleById(connection, scheduleId) ?: return@dbQuery null
            val lessonDate = LocalDate.now().toString()
            val existing = connection.prepareStatement(
                """
                SELECT id, schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state
                FROM attendance_sessions
                WHERE schedule_id = ? AND teacher_id = ? AND lesson_date = ? AND state = 'OPEN'
                LIMIT 1
                """.trimIndent()
            ).use { statement ->
                statement.setInt(1, scheduleId)
                statement.setInt(2, teacherId)
                statement.setString(3, lessonDate)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) resultSet.toAttendanceSessionDto() else null
                }
            }
            if (existing != null) return@dbQuery existing

            val created = AttendanceSessionDto(
                id = nextId(connection, "attendance_sessions"),
                scheduleId = schedule.id,
                subject = schedule.subject,
                group = schedule.group,
                teacherId = teacherId,
                lessonDate = lessonDate,
                startedAt = LocalDateTime.now().toString(),
                state = "OPEN"
            )
            insertAttendanceSession(connection, created)
            created
        }

    suspend fun getAttendanceSession(sessionId: Int): AttendanceSessionDto? = DatabaseFactory.dbQuery { connection ->
        getAttendanceSession(connection, sessionId)
    }

    suspend fun getAttendanceRecords(sessionId: Int): List<AttendanceRecordDto> = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            SELECT id, session_id, student_id, status, source, marked_at, comment
            FROM attendance_records
            WHERE session_id = ?
            ORDER BY student_id
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, sessionId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(resultSet.toAttendanceRecordDto())
                    }
                }
            }
        }
    }

    suspend fun markAttendance(sessionId: Int, request: AttendanceMarkRequestDto): AttendanceRecordDto? =
        DatabaseFactory.dbQuery { connection ->
            val session = getAttendanceSession(connection, sessionId) ?: return@dbQuery null
            if (session.state == "CLOSED") return@dbQuery null

            val existingId = connection.prepareStatement(
                """
                SELECT id
                FROM attendance_records
                WHERE session_id = ? AND student_id = ?
                LIMIT 1
                """.trimIndent()
            ).use { statement ->
                statement.setInt(1, sessionId)
                statement.setInt(2, request.studentId)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) resultSet.getInt("id") else null
                }
            }

            val record = AttendanceRecordDto(
                id = existingId ?: nextId(connection, "attendance_records"),
                sessionId = sessionId,
                studentId = request.studentId,
                status = request.status,
                source = request.source,
                markedAt = LocalDateTime.now().toString(),
                comment = request.comment?.takeIf { it.isNotBlank() }
            )

            if (existingId == null) {
                connection.prepareStatement(
                    """
                    INSERT INTO attendance_records (id, session_id, student_id, status, source, marked_at, comment)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use { statement ->
                    fillAttendanceRecord(statement, record)
                    statement.executeUpdate()
                }
            } else {
                connection.prepareStatement(
                    """
                    UPDATE attendance_records
                    SET status = ?, source = ?, marked_at = ?, comment = ?
                    WHERE id = ?
                    """.trimIndent()
                ).use { statement ->
                    statement.setString(1, record.status)
                    statement.setString(2, record.source)
                    statement.setString(3, record.markedAt)
                    if (record.comment == null) {
                        statement.setNull(4, Types.VARCHAR)
                    } else {
                        statement.setString(4, record.comment)
                    }
                    statement.setInt(5, record.id)
                    statement.executeUpdate()
                }
            }

            record
        }

    suspend fun closeAttendanceSession(sessionId: Int): AttendanceSessionDto? = DatabaseFactory.dbQuery { connection ->
        val session = getAttendanceSession(connection, sessionId) ?: return@dbQuery null
        if (session.state == "CLOSED") return@dbQuery session

        val closedAt = LocalDateTime.now().toString()
        connection.prepareStatement(
            """
            UPDATE attendance_sessions
            SET state = 'CLOSED', closed_at = ?
            WHERE id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, closedAt)
            statement.setInt(2, sessionId)
            statement.executeUpdate()
        }

        session.copy(state = "CLOSED", closedAt = closedAt)
    }

    suspend fun getAttendanceHistory(studentId: Int): List<AttendanceHistoryItemDto> = DatabaseFactory.dbQuery { connection ->
        connection.prepareStatement(
            """
            SELECT s.id AS session_id, s.schedule_id, s.subject, s.group_code, s.lesson_date, r.status, r.source
            FROM attendance_records r
            JOIN attendance_sessions s ON s.id = r.session_id
            WHERE r.student_id = ?
            ORDER BY s.lesson_date DESC, s.id DESC
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, studentId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(
                            AttendanceHistoryItemDto(
                                sessionId = resultSet.getInt("session_id"),
                                scheduleId = resultSet.getInt("schedule_id"),
                                subject = resultSet.getString("subject"),
                                group = resultSet.getString("group_code"),
                                lessonDate = resultSet.getString("lesson_date"),
                                status = resultSet.getString("status"),
                                source = resultSet.getString("source")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun getAttendanceSummary(studentId: Int): AttendanceSummaryDto = DatabaseFactory.dbQuery { connection ->
        val history = getAttendanceHistory(connection, studentId)
        val totalSessions = history.size
        val presentCount = history.count { it.status == "PRESENT" }
        val lateCount = history.count { it.status == "LATE" }
        val absentCount = history.count { it.status == "ABSENT" }
        val excusedCount = history.count { it.status == "EXCUSED" }
        val countedSessions = totalSessions - excusedCount
        val attendancePercent = if (countedSessions == 0) {
            0
        } else {
            ((presentCount * 100) + (lateCount * 50)) / countedSessions
        }

        AttendanceSummaryDto(
            totalSessions = totalSessions,
            presentCount = presentCount,
            lateCount = lateCount,
            absentCount = absentCount,
            excusedCount = excusedCount,
            attendancePercent = attendancePercent,
            riskLevel = calculateAttendanceRisk(attendancePercent, countedSessions)
        )
    }

    private fun findUserRowByEmail(connection: Connection, email: String): UserRow? {
        return connection.prepareStatement(
            """
            SELECT id, email, name, base_role, group_code, password
            FROM users
            WHERE LOWER(email) = LOWER(?)
            LIMIT 1
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, email)
            statement.executeQuery().use { resultSet ->
                if (resultSet.next()) resultSet.toUserRow() else null
            }
        }
    }

    private fun findUserRowById(connection: Connection, userId: Int): UserRow? {
        return connection.prepareStatement(
            """
            SELECT id, email, name, base_role, group_code, password
            FROM users
            WHERE id = ?
            LIMIT 1
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, userId)
            statement.executeQuery().use { resultSet ->
                if (resultSet.next()) resultSet.toUserRow() else null
            }
        }
    }

    private fun loadUser(connection: Connection, userRow: UserRow): UserDto {
        return UserDto(
            id = userRow.id,
            email = userRow.email,
            name = userRow.name,
            baseRole = userRow.baseRole,
            group = userRow.group,
            password = null,
            managedGroups = loadManagedGroups(connection, userRow.id),
            permissions = loadPermissions(connection, userRow.id)
        )
    }

    suspend fun getScheduleById(scheduleId: Int): ScheduleDto? = DatabaseFactory.dbQuery { connection ->
        getScheduleById(connection, scheduleId)
    }

    private fun getScheduleById(connection: Connection, scheduleId: Int): ScheduleDto? {
        return connection.prepareStatement(
            """
            SELECT id, subject, lesson_time, teacher_name, room, group_code
            FROM schedules
            WHERE id = ?
            LIMIT 1
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, scheduleId)
            statement.executeQuery().use { resultSet ->
                if (resultSet.next()) resultSet.toScheduleDto() else null
            }
        }
    }

    private fun getAttendanceSession(connection: Connection, sessionId: Int): AttendanceSessionDto? {
        connection.prepareStatement(
            """
            SELECT id, schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state
            FROM attendance_sessions
            WHERE id = ?
            LIMIT 1
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, sessionId)
            statement.executeQuery().use { resultSet ->
                return if (resultSet.next()) resultSet.toAttendanceSessionDto() else null
            }
        }
    }

    private fun getAttendanceHistory(connection: Connection, studentId: Int): List<AttendanceHistoryItemDto> {
        return connection.prepareStatement(
            """
            SELECT s.id AS session_id, s.schedule_id, s.subject, s.group_code, s.lesson_date, r.status, r.source
            FROM attendance_records r
            JOIN attendance_sessions s ON s.id = r.session_id
            WHERE r.student_id = ?
            ORDER BY s.lesson_date DESC, s.id DESC
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, studentId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(
                            AttendanceHistoryItemDto(
                                sessionId = resultSet.getInt("session_id"),
                                scheduleId = resultSet.getInt("schedule_id"),
                                subject = resultSet.getString("subject"),
                                group = resultSet.getString("group_code"),
                                lessonDate = resultSet.getString("lesson_date"),
                                status = resultSet.getString("status"),
                                source = resultSet.getString("source")
                            )
                        )
                    }
                }
            }
        }
    }

    private fun insertAttendanceSession(connection: Connection, session: AttendanceSessionDto) {
        connection.prepareStatement(
            """
            INSERT INTO attendance_sessions (
                id, schedule_id, subject, group_code, teacher_id, lesson_date, started_at, closed_at, state
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, session.id)
            statement.setInt(2, session.scheduleId)
            statement.setString(3, session.subject)
            statement.setString(4, session.group)
            statement.setInt(5, session.teacherId)
            statement.setString(6, session.lessonDate)
            statement.setString(7, session.startedAt)
            if (session.closedAt == null) {
                statement.setNull(8, Types.VARCHAR)
            } else {
                statement.setString(8, session.closedAt)
            }
            statement.setString(9, session.state)
            statement.executeUpdate()
        }
    }

    private fun fillAttendanceRecord(statement: PreparedStatement, record: AttendanceRecordDto) {
        statement.setInt(1, record.id)
        statement.setInt(2, record.sessionId)
        statement.setInt(3, record.studentId)
        statement.setString(4, record.status)
        statement.setString(5, record.source)
        statement.setString(6, record.markedAt)
        if (record.comment == null) {
            statement.setNull(7, Types.VARCHAR)
        } else {
            statement.setString(7, record.comment)
        }
    }

    private fun calculateAttendanceRisk(attendancePercent: Int, totalSessions: Int): String {
        if (totalSessions == 0) return "LOW"
        return when {
            attendancePercent < 70 -> "HIGH"
            attendancePercent < 85 -> "MEDIUM"
            else -> "LOW"
        }
    }

    private fun loadManagedGroups(connection: Connection, userId: Int): List<String> {
        return connection.prepareStatement(
            """
            SELECT group_code
            FROM managed_groups
            WHERE user_id = ?
            ORDER BY group_code
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, userId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(resultSet.getString("group_code"))
                    }
                }
            }
        }
    }

    private fun loadPermissions(connection: Connection, userId: Int): List<String> {
        return connection.prepareStatement(
            """
            SELECT permission
            FROM user_permissions
            WHERE user_id = ?
            ORDER BY permission
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, userId)
            statement.executeQuery().use { resultSet ->
                buildList {
                    while (resultSet.next()) {
                        add(resultSet.getString("permission"))
                    }
                }
            }
        }
    }

    private fun fillScheduleForInsert(statement: PreparedStatement, schedule: ScheduleDto) {
        statement.setInt(1, schedule.id)
        statement.setString(2, schedule.subject)
        statement.setString(3, schedule.time)
        statement.setString(4, schedule.teacher)
        statement.setString(5, schedule.room)
        statement.setString(6, schedule.group)
    }

    private fun nextId(connection: Connection, tableName: String): Int {
        return connection.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM $tableName").use { statement ->
            statement.executeQuery().use { resultSet ->
                resultSet.next()
                resultSet.getInt(1)
            }
        }
    }
}

private data class UserRow(
    val id: Int,
    val email: String,
    val name: String,
    val baseRole: String,
    val group: String?,
    val password: String
)

private fun ResultSet.toUserRow(): UserRow = UserRow(
    id = getInt("id"),
    email = getString("email"),
    name = getString("name"),
    baseRole = getString("base_role"),
    group = getString("group_code"),
    password = getString("password")
)

private fun ResultSet.toScheduleDto(): ScheduleDto = ScheduleDto(
    id = getInt("id"),
    subject = getString("subject"),
    time = getString("lesson_time"),
    teacher = getString("teacher_name"),
    room = getString("room"),
    group = getString("group_code")
)

private fun ResultSet.toAttendanceSessionDto(): AttendanceSessionDto = AttendanceSessionDto(
    id = getInt("id"),
    scheduleId = getInt("schedule_id"),
    subject = getString("subject"),
    group = getString("group_code"),
    teacherId = getInt("teacher_id"),
    lessonDate = getString("lesson_date"),
    startedAt = getString("started_at"),
    closedAt = getString("closed_at"),
    state = getString("state")
)

private fun ResultSet.toAttendanceRecordDto(): AttendanceRecordDto = AttendanceRecordDto(
    id = getInt("id"),
    sessionId = getInt("session_id"),
    studentId = getInt("student_id"),
    status = getString("status"),
    source = getString("source"),
    markedAt = getString("marked_at"),
    comment = getString("comment")
)

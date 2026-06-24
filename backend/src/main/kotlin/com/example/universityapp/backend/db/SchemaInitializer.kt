package com.example.universityapp.backend.db

import com.example.universityapp.backend.api.GradeDto
import com.example.universityapp.backend.api.NewsDto
import com.example.universityapp.backend.api.ScheduleDto
import com.example.universityapp.backend.api.UserDto
import com.zaxxer.hikari.HikariDataSource
import java.sql.Connection
import java.sql.Types

object SchemaInitializer {

    fun initialize(dataSource: HikariDataSource) {
        dataSource.connection.use { connection ->
            connection.autoCommit = false
            createTables(connection)
            seedData(connection)
            connection.commit()
        }
    }

    private fun createTables(connection: Connection) {
        connection.createStatement().use { statement ->
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS users (
                    id INT PRIMARY KEY,
                    email VARCHAR(255) NOT NULL UNIQUE,
                    name VARCHAR(255) NOT NULL,
                    base_role VARCHAR(32) NOT NULL,
                    group_code VARCHAR(64),
                    password VARCHAR(255) NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS user_permissions (
                    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    permission VARCHAR(128) NOT NULL,
                    PRIMARY KEY (user_id, permission)
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS managed_groups (
                    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    group_code VARCHAR(64) NOT NULL,
                    PRIMARY KEY (user_id, group_code)
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS news (
                    id INT PRIMARY KEY,
                    title VARCHAR(255) NOT NULL,
                    content TEXT NOT NULL,
                    news_date VARCHAR(32) NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS schedules (
                    id INT PRIMARY KEY,
                    subject VARCHAR(255) NOT NULL,
                    lesson_time VARCHAR(64) NOT NULL,
                    teacher_name VARCHAR(255) NOT NULL,
                    room VARCHAR(64) NOT NULL,
                    group_code VARCHAR(64) NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS grades (
                    id INT PRIMARY KEY,
                    student_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    subject VARCHAR(255) NOT NULL,
                    score VARCHAR(32) NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS attendance_sessions (
                    id INT PRIMARY KEY,
                    schedule_id INT NOT NULL REFERENCES schedules(id) ON DELETE CASCADE,
                    subject VARCHAR(255) NOT NULL,
                    group_code VARCHAR(64) NOT NULL,
                    teacher_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    lesson_date VARCHAR(32) NOT NULL,
                    started_at VARCHAR(64) NOT NULL,
                    closed_at VARCHAR(64),
                    state VARCHAR(32) NOT NULL
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS attendance_records (
                    id INT PRIMARY KEY,
                    session_id INT NOT NULL REFERENCES attendance_sessions(id) ON DELETE CASCADE,
                    student_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                    status VARCHAR(32) NOT NULL,
                    source VARCHAR(32) NOT NULL,
                    marked_at VARCHAR(64) NOT NULL,
                    comment TEXT,
                    UNIQUE (session_id, student_id)
                )
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE INDEX IF NOT EXISTS idx_users_group_code
                ON users(group_code)
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE INDEX IF NOT EXISTS idx_schedules_group_code
                ON schedules(group_code)
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE INDEX IF NOT EXISTS idx_grades_student_id
                ON grades(student_id)
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE INDEX IF NOT EXISTS idx_attendance_sessions_group_date
                ON attendance_sessions(group_code, lesson_date)
                """.trimIndent()
            )
            statement.executeUpdate(
                """
                CREATE INDEX IF NOT EXISTS idx_attendance_records_student_id
                ON attendance_records(student_id)
                """.trimIndent()
            )
        }
    }

    private fun seedData(connection: Connection) {
        if (tableHasData(connection, "users")) return

        SeedData.users.forEach { insertUser(connection, it) }
        SeedData.news.forEach { insertNews(connection, it) }
        SeedData.schedules.forEach { insertSchedule(connection, it) }
        SeedData.grades.forEach { insertGrade(connection, it.studentId, it.grade) }
        SeedData.attendanceSessions.forEach { insertAttendanceSession(connection, it) }
        SeedData.attendanceRecords.forEach { insertAttendanceRecord(connection, it) }
    }

    private fun tableHasData(connection: Connection, tableName: String): Boolean {
        connection.prepareStatement("SELECT EXISTS (SELECT 1 FROM $tableName LIMIT 1)").use { statement ->
            statement.executeQuery().use { resultSet ->
                resultSet.next()
                return resultSet.getBoolean(1)
            }
        }
    }

    private fun insertUser(connection: Connection, user: UserDto) {
        connection.prepareStatement(
            """
            INSERT INTO users (id, email, name, base_role, group_code, password)
            VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, user.id)
            statement.setString(2, user.email)
            statement.setString(3, user.name)
            statement.setString(4, user.baseRole)
            if (user.group == null) {
                statement.setNull(5, Types.VARCHAR)
            } else {
                statement.setString(5, user.group)
            }
            statement.setString(6, user.password ?: "password")
            statement.executeUpdate()
        }

        user.permissions.forEach { permission ->
            connection.prepareStatement(
                """
                INSERT INTO user_permissions (user_id, permission)
                VALUES (?, ?)
                """.trimIndent()
            ).use { statement ->
                statement.setInt(1, user.id)
                statement.setString(2, permission)
                statement.executeUpdate()
            }
        }

        user.managedGroups.forEach { group ->
            connection.prepareStatement(
                """
                INSERT INTO managed_groups (user_id, group_code)
                VALUES (?, ?)
                """.trimIndent()
            ).use { statement ->
                statement.setInt(1, user.id)
                statement.setString(2, group)
                statement.executeUpdate()
            }
        }
    }

    private fun insertNews(connection: Connection, news: NewsDto) {
        connection.prepareStatement(
            """
            INSERT INTO news (id, title, content, news_date)
            VALUES (?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, news.id)
            statement.setString(2, news.title)
            statement.setString(3, news.content)
            statement.setString(4, news.date)
            statement.executeUpdate()
        }
    }

    private fun insertSchedule(connection: Connection, schedule: ScheduleDto) {
        connection.prepareStatement(
            """
            INSERT INTO schedules (id, subject, lesson_time, teacher_name, room, group_code)
            VALUES (?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, schedule.id)
            statement.setString(2, schedule.subject)
            statement.setString(3, schedule.time)
            statement.setString(4, schedule.teacher)
            statement.setString(5, schedule.room)
            statement.setString(6, schedule.group)
            statement.executeUpdate()
        }
    }

    private fun insertGrade(connection: Connection, studentId: Int, grade: GradeDto) {
        connection.prepareStatement(
            """
            INSERT INTO grades (id, student_id, subject, score)
            VALUES (?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
            statement.setInt(1, grade.id)
            statement.setInt(2, studentId)
            statement.setString(3, grade.subject)
            statement.setString(4, grade.score)
            statement.executeUpdate()
        }
    }

    private fun insertAttendanceSession(connection: Connection, session: com.example.universityapp.backend.api.AttendanceSessionDto) {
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

    private fun insertAttendanceRecord(connection: Connection, record: com.example.universityapp.backend.api.AttendanceRecordDto) {
        connection.prepareStatement(
            """
            INSERT INTO attendance_records (id, session_id, student_id, status, source, marked_at, comment)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { statement ->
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
            statement.executeUpdate()
        }
    }
}

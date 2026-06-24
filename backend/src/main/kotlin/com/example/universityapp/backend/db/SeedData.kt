package com.example.universityapp.backend.db

import com.example.universityapp.backend.api.AttendanceRecordDto
import com.example.universityapp.backend.api.AttendanceSessionDto
import com.example.universityapp.backend.api.GradeDto
import com.example.universityapp.backend.api.NewsDto
import com.example.universityapp.backend.api.ScheduleDto
import com.example.universityapp.backend.api.UserDto

data class GradeSeed(
    val studentId: Int,
    val grade: GradeDto
)

object SeedData {

    val users = listOf(
        UserDto(1, "alice@student.edu", "Алиса Иванова", "student", "CS-101", "password"),
        UserDto(2, "petr@student.edu", "Петр Сидоров", "student", "CS-101", "password"),
        UserDto(3, "maria@student.edu", "Мария Смирнова", "student", "CS-102", "password"),
        UserDto(4, "ivan@student.edu", "Иван Кузнецов", "student", "CS-201", "password"),
        UserDto(
            id = 5,
            email = "bob@teacher.edu",
            name = "Петров Борис Алексеевич",
            baseRole = "teacher",
            password = "password",
            managedGroups = listOf("CS-101", "CS-102")
        ),
        UserDto(
            id = 6,
            email = "elena@teacher.edu",
            name = "Соколова Елена Викторовна",
            baseRole = "teacher",
            password = "password",
            managedGroups = listOf("CS-201")
        ),
        UserDto(
            id = 7,
            email = "news@univ.edu",
            name = "Редактор новостей",
            baseRole = "student",
            password = "news123",
            permissions = listOf("manage_news")
        )
    )

    val news = listOf(
        NewsDto(
            id = 1,
            title = "Начало семестра",
            content = "Семестр начинается 1 сентября. Проверьте расписание и список дисциплин.",
            date = "2026-09-01"
        ),
        NewsDto(
            id = 2,
            title = "Научная конференция",
            content = "Конференция молодых исследователей пройдет 10 октября в главном корпусе.",
            date = "2026-10-10"
        ),
        NewsDto(
            id = 3,
            title = "Олимпиада по программированию",
            content = "Регистрация на университетскую олимпиаду открыта до конца ноября.",
            date = "2026-11-15"
        )
    )

    val schedules = listOf(
        ScheduleDto(1, "Математика", "09:00-10:30", "Петров Б.А.", "101", "CS-101"),
        ScheduleDto(2, "Физика", "10:40-12:10", "Петров Б.А.", "202", "CS-101"),
        ScheduleDto(3, "Программирование", "13:00-14:30", "Петров Б.А.", "303", "CS-101"),
        ScheduleDto(4, "Алгоритмы", "09:00-10:30", "Петров Б.А.", "305", "CS-102"),
        ScheduleDto(5, "Базы данных", "10:40-12:10", "Петров Б.А.", "306", "CS-102"),
        ScheduleDto(6, "Дискретная математика", "11:00-12:30", "Соколова Е.В.", "207", "CS-201"),
        ScheduleDto(7, "Компьютерные сети", "13:00-14:30", "Соколова Е.В.", "215", "CS-201")
    )

    val grades = listOf(
        GradeSeed(1, GradeDto(1, "Математика", "5")),
        GradeSeed(1, GradeDto(2, "Программирование", "4")),
        GradeSeed(1, GradeDto(3, "Физика", "5")),
        GradeSeed(2, GradeDto(4, "Математика", "4")),
        GradeSeed(2, GradeDto(5, "Программирование", "5")),
        GradeSeed(2, GradeDto(6, "Физика", "4")),
        GradeSeed(3, GradeDto(7, "Алгоритмы", "5")),
        GradeSeed(3, GradeDto(8, "Базы данных", "5")),
        GradeSeed(3, GradeDto(9, "Английский язык", "4")),
        GradeSeed(4, GradeDto(10, "Дискретная математика", "5")),
        GradeSeed(4, GradeDto(11, "Компьютерные сети", "4")),
        GradeSeed(4, GradeDto(12, "Операционные системы", "5"))
    )

    val attendanceSessions = listOf(
        AttendanceSessionDto(
            id = 1,
            scheduleId = 1,
            subject = "Математика",
            group = "CS-101",
            teacherId = 5,
            lessonDate = "2026-04-01",
            startedAt = "2026-04-01T09:00:00",
            closedAt = "2026-04-01T10:30:00",
            state = "CLOSED"
        ),
        AttendanceSessionDto(
            id = 2,
            scheduleId = 3,
            subject = "Программирование",
            group = "CS-101",
            teacherId = 5,
            lessonDate = "2026-04-03",
            startedAt = "2026-04-03T13:00:00",
            closedAt = "2026-04-03T14:30:00",
            state = "CLOSED"
        ),
        AttendanceSessionDto(
            id = 3,
            scheduleId = 6,
            subject = "Дискретная математика",
            group = "CS-201",
            teacherId = 6,
            lessonDate = "2026-04-02",
            startedAt = "2026-04-02T11:00:00",
            closedAt = "2026-04-02T12:30:00",
            state = "CLOSED"
        )
    )

    val attendanceRecords = listOf(
        AttendanceRecordDto(1, 1, 1, "PRESENT", "MANUAL", "2026-04-01T09:03:00"),
        AttendanceRecordDto(2, 1, 2, "LATE", "MANUAL", "2026-04-01T09:12:00"),
        AttendanceRecordDto(3, 2, 1, "ABSENT", "MANUAL", "2026-04-03T13:30:00"),
        AttendanceRecordDto(4, 2, 2, "PRESENT", "MANUAL", "2026-04-03T13:05:00"),
        AttendanceRecordDto(5, 3, 4, "PRESENT", "MANUAL", "2026-04-02T11:02:00")
    )
}

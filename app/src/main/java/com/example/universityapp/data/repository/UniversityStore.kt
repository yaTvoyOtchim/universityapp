package com.example.universityapp.data.repository

import com.example.universityapp.model.Grade
import com.example.universityapp.model.News
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.User

object UniversityStore {

    val users = mutableListOf(
        User(1, "alice@student.edu", "Алиса Иванова", "student", "CS-101", "password"),
        User(2, "petr@student.edu", "Пётр Сидоров", "student", "CS-101", "password"),
        User(3, "maria@student.edu", "Мария Смирнова", "student", "CS-102", "password"),
        User(4, "ivan@student.edu", "Иван Кузнецов", "student", "CS-201", "password"),
        User(5, "bob@teacher.edu", "Петров Борис Алексеевич", "teacher", password = "password", managedGroups = listOf("CS-101", "CS-102")),
        User(6, "elena@teacher.edu", "Соколова Елена Викторовна", "teacher", password = "password", managedGroups = listOf("CS-201")),
        User(7, "news@univ.edu", "Редактор новостей", "news_editor", password = "news123")
    )

    val news = mutableListOf(
        News(1, "Начало семестра", "Семестр начинается 1 сентября. Проверьте расписание и список дисциплин.", "2026-09-01"),
        News(2, "Научная конференция", "Конференция молодых исследователей пройдет 10 октября в главном корпусе.", "2026-10-10"),
        News(3, "Олимпиада по программированию", "Регистрация на университетскую олимпиаду открыта до конца ноября.", "2026-11-15")
    )

    val schedules = mutableListOf(
        Schedule(1, "Математика", "09:00-10:30", "Петров Б.А.", "101", "CS-101"),
        Schedule(2, "Физика", "10:40-12:10", "Петров Б.А.", "202", "CS-101"),
        Schedule(3, "Программирование", "13:00-14:30", "Петров Б.А.", "303", "CS-101"),
        Schedule(4, "Алгоритмы", "09:00-10:30", "Петров Б.А.", "305", "CS-102"),
        Schedule(5, "Базы данных", "10:40-12:10", "Петров Б.А.", "306", "CS-102"),
        Schedule(6, "Дискретная математика", "11:00-12:30", "Соколова Е.В.", "207", "CS-201"),
        Schedule(7, "Компьютерные сети", "13:00-14:30", "Соколова Е.В.", "215", "CS-201")
    )

    val gradesByStudentId = mutableMapOf(
        1 to mutableListOf(
            Grade(1, "Математика", "5"),
            Grade(2, "Программирование", "4"),
            Grade(3, "Физика", "5")
        ),
        2 to mutableListOf(
            Grade(4, "Математика", "4"),
            Grade(5, "Программирование", "5"),
            Grade(6, "Физика", "4")
        ),
        3 to mutableListOf(
            Grade(7, "Алгоритмы", "5"),
            Grade(8, "Базы данных", "5"),
            Grade(9, "Английский язык", "4")
        ),
        4 to mutableListOf(
            Grade(10, "Дискретная математика", "5"),
            Grade(11, "Компьютерные сети", "4"),
            Grade(12, "Операционные системы", "5")
        )
    )
}

package com.example.universityapp.data.source

import com.example.universityapp.data.session.AuthTokenStore
import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.Grade
import com.example.universityapp.model.News
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.User
import java.util.Collections

interface UsersDataSource {
    suspend fun login(email: String, password: String, roleFromSelection: String?): AuthSession?
    suspend fun getCurrentUser(): User?
    suspend fun getUserById(userId: Int): User?
    suspend fun getStudentsByGroup(group: String): List<User>
}

interface NewsDataSource {
    suspend fun getNews(): List<News>
    suspend fun addNews(news: News)
    suspend fun updateNews(news: News)
    suspend fun deleteNews(newsId: Int)
}

interface ScheduleDataSource {
    suspend fun getForGroup(group: String): List<Schedule>
    suspend fun getForGroups(groups: List<String>): List<Schedule>
    suspend fun getAll(): List<Schedule>
    suspend fun addSchedule(schedule: Schedule)
    suspend fun updateSchedule(schedule: Schedule)
    suspend fun deleteSchedule(scheduleId: Int)
}

interface GradesDataSource {
    suspend fun getGradesForUser(userId: Int): List<Grade>
    suspend fun addGrade(userId: Int, grade: Grade)
    suspend fun updateGrade(userId: Int, grade: Grade)
    suspend fun deleteGrade(userId: Int, gradeId: Int)
}

object InMemoryUsersDataSource : UsersDataSource {

    private val users: MutableList<User> = Collections.synchronizedList(
        mutableListOf(
            User(1, "alice@student.edu", "Алиса Иванова", User.ROLE_STUDENT, "CS-101", "password"),
            User(2, "petr@student.edu", "Петр Сидоров", User.ROLE_STUDENT, "CS-101", "password"),
            User(3, "maria@student.edu", "Мария Смирнова", User.ROLE_STUDENT, "CS-102", "password"),
            User(4, "ivan@student.edu", "Иван Кузнецов", User.ROLE_STUDENT, "CS-201", "password"),
            User(
                id = 5,
                email = "bob@teacher.edu",
                name = "Петров Борис Алексеевич",
                baseRole = User.ROLE_TEACHER,
                password = "password",
                managedGroups = listOf("CS-101", "CS-102")
            ),
            User(
                id = 6,
                email = "elena@teacher.edu",
                name = "Соколова Елена Викторовна",
                baseRole = User.ROLE_TEACHER,
                password = "password",
                managedGroups = listOf("CS-201")
            ),
            User(
                id = 7,
                email = "news@univ.edu",
                name = "Редактор новостей",
                baseRole = User.ROLE_STUDENT,
                password = "news123",
                permissions = setOf(User.PERMISSION_MANAGE_NEWS)
            )
        )
    )

    override suspend fun login(email: String, password: String, roleFromSelection: String?): AuthSession? {
        val user = synchronized(users) {
            users.firstOrNull {
                it.email.equals(email, ignoreCase = true) &&
                    it.password == password &&
                    matchesSelectedRole(it.baseRole, roleFromSelection)
            }
        }

        return user?.let {
            AuthSession(
                user = it,
                accessToken = "local-token-${it.id}"
            )
        }
    }

    override suspend fun getCurrentUser(): User? {
        val token = AuthTokenStore.accessToken.value ?: return null
        val userId = token.removePrefix("local-token-").toIntOrNull() ?: return null
        return getUserById(userId)
    }

    override suspend fun getUserById(userId: Int): User? =
        synchronized(users) { users.firstOrNull { it.id == userId } }

    override suspend fun getStudentsByGroup(group: String): List<User> =
        synchronized(users) { users.filter { it.isStudent() && it.group == group } }

    private fun matchesSelectedRole(actualBaseRole: String, selectedRole: String?): Boolean {
        if (selectedRole == null) return true
        return actualBaseRole == selectedRole
    }
}

object InMemoryNewsDataSource : NewsDataSource {

    private val news: MutableList<News> = Collections.synchronizedList(
        mutableListOf(
            News(
                id = 1,
                title = "Начало семестра",
                content = "Семестр начинается 1 сентября. Проверьте расписание и список дисциплин.",
                date = "2026-09-01"
            ),
            News(
                id = 2,
                title = "Научная конференция",
                content = "Конференция молодых исследователей пройдет 10 октября в главном корпусе.",
                date = "2026-10-10"
            ),
            News(
                id = 3,
                title = "Олимпиада по программированию",
                content = "Регистрация на университетскую олимпиаду открыта до конца ноября.",
                date = "2026-11-15"
            )
        )
    )

    override suspend fun getNews(): List<News> = synchronized(news) { news.toList() }

    override suspend fun addNews(news: News) = synchronized(this.news) {
        this.news.add(0, news)
    }

    override suspend fun updateNews(news: News) = synchronized(this.news) {
        val index = this.news.indexOfFirst { it.id == news.id }
        if (index >= 0) this.news[index] = news
    }

    override suspend fun deleteNews(newsId: Int) {
        synchronized(news) {
        news.removeAll { it.id == newsId }
        }
    }
}

object InMemoryScheduleDataSource : ScheduleDataSource {

    private val schedules: MutableList<Schedule> = Collections.synchronizedList(
        mutableListOf(
            Schedule(1, "Математика",           "09:00-10:30", "Петров Б.А.",       "101", "CS-101"),
            Schedule(2, "Физика",               "10:40-12:10", "Петров Б.А.",       "202", "CS-101"),
            Schedule(3, "Программирование",     "13:00-14:30", "Петров Б.А.",       "303", "CS-101"),
            Schedule(4, "Алгоритмы",            "09:00-10:30", "Петров Б.А.",       "305", "CS-102"),
            Schedule(5, "Базы данных",          "10:40-12:10", "Петров Б.А.",       "306", "CS-102"),
            Schedule(6, "Дискретная математика","11:00-12:30", "Соколова Е.В.",     "207", "CS-201"),
            Schedule(7, "Компьютерные сети",    "13:00-14:30", "Соколова Е.В.",     "215", "CS-201")
        )
    )

    override suspend fun getForGroup(group: String): List<Schedule> =
        synchronized(schedules) { schedules.filter { it.group == group } }

    override suspend fun getForGroups(groups: List<String>): List<Schedule> =
        synchronized(schedules) { schedules.filter { it.group in groups } }

    override suspend fun getAll(): List<Schedule> =
        synchronized(schedules) { schedules.toList() }

    override suspend fun addSchedule(schedule: Schedule) = synchronized(schedules) {
        schedules.add(0, schedule)
    }

    override suspend fun updateSchedule(schedule: Schedule) = synchronized(schedules) {
        val index = schedules.indexOfFirst { it.id == schedule.id }
        if (index >= 0) schedules[index] = schedule
    }

    override suspend fun deleteSchedule(scheduleId: Int) {
        synchronized(schedules) {
        schedules.removeAll { it.id == scheduleId }
        }
    }
}

object InMemoryGradesDataSource : GradesDataSource {

    private val gradesByStudentId: MutableMap<Int, MutableList<Grade>> =
        Collections.synchronizedMap(
            mutableMapOf(
                1 to mutableListOf(
                    Grade(1, "Математика",       "5"),
                    Grade(2, "Программирование", "4"),
                    Grade(3, "Физика",           "5")
                ),
                2 to mutableListOf(
                    Grade(4, "Математика",       "4"),
                    Grade(5, "Программирование", "5"),
                    Grade(6, "Физика",           "4")
                ),
                3 to mutableListOf(
                    Grade(7,  "Алгоритмы",         "5"),
                    Grade(8,  "Базы данных",        "5"),
                    Grade(9,  "Английский язык",    "4")
                ),
                4 to mutableListOf(
                    Grade(10, "Дискретная математика", "5"),
                    Grade(11, "Компьютерные сети",     "4"),
                    Grade(12, "Операционные системы",  "5")
                )
            )
        )

    override suspend fun getGradesForUser(userId: Int): List<Grade> =
        synchronized(gradesByStudentId) {
            gradesByStudentId[userId]?.toList().orEmpty()
        }

    override suspend fun addGrade(userId: Int, grade: Grade) {
        synchronized(gradesByStudentId) {
            gradesByStudentId.getOrPut(userId) { mutableListOf() }.add(grade)
        }
    }

    override suspend fun updateGrade(userId: Int, grade: Grade) {
        synchronized(gradesByStudentId) {
            val list = gradesByStudentId[userId] ?: return
            val index = list.indexOfFirst { it.id == grade.id }
            if (index >= 0) list[index] = grade
        }
    }

    override suspend fun deleteGrade(userId: Int, gradeId: Int) {
        synchronized(gradesByStudentId) {
            gradesByStudentId[userId]?.removeAll { it.id == gradeId }
        }
    }
}

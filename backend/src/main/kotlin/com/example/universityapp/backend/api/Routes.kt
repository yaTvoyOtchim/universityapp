package com.example.universityapp.backend.api

import com.example.universityapp.backend.auth.JwtService
import com.example.universityapp.backend.repository.LoginResult
import com.example.universityapp.backend.repository.UniversityRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.registerApiRoutes(
    repository: UniversityRepository,
    jwtService: JwtService
) {
    route("/api") {
        get("/health") {
            call.respond(HealthResponse(status = "ok"))
        }

        route("/auth") {
            post("/login") {
                val request = call.receive<LoginRequestDto>().validated()
                when (val result = repository.authenticate(request)) {
                    is LoginResult.Success -> {
                        val accessToken = jwtService.generateAccessToken(result.user)
                        call.respond(
                            AuthResponseDto(
                                accessToken = accessToken,
                                user = result.user
                            )
                        )
                    }

                    LoginResult.InvalidCredentials -> throw ApiException(
                        HttpStatusCode.Unauthorized,
                        "Invalid email or password."
                    )

                    LoginResult.RoleMismatch -> throw ApiException(
                        HttpStatusCode.Forbidden,
                        "Selected role does not match the account."
                    )
                }
            }
        }

        authenticate("auth-jwt") {
            route("/auth") {
                get("/me") {
                    call.respond(call.requireCurrentUser(repository))
                }
            }

            get("/users/{id}") {
                val requester = call.requireCurrentUser(repository)
                val userId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "User id is required.")
                val targetUser = repository.getUserById(userId)
                    ?: throw ApiException(HttpStatusCode.NotFound, "User not found.")

                val canAccess = requester.id == targetUser.id ||
                    (requester.isTeacher() && targetUser.group != null && targetUser.group in requester.managedGroups)

                if (!canAccess) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not have access to this user.")
                }

                call.respond(targetUser)
            }

            get("/students") {
                val teacher = call.requireTeacher(repository)
                val group = call.request.queryParameters["group"].requiredQuery("group")
                if (group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                call.respond(repository.getStudentsByGroup(group))
            }

            get("/news") {
                call.respond(repository.getNews())
            }

            post("/news") {
                call.requireNewsManager(repository)
                val request = call.receive<NewsDto>().validated()
                val created = repository.createNews(request)
                call.respond(HttpStatusCode.Created, created)
            }

            put("/news/{id}") {
                call.requireNewsManager(repository)
                val newsId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "News id is required.")
                val request = call.receive<NewsDto>().validated()
                val updated = repository.updateNews(newsId, request)
                    ?: throw ApiException(HttpStatusCode.NotFound, "News item not found.")
                call.respond(updated)
            }

            delete("/news/{id}") {
                call.requireNewsManager(repository)
                val newsId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "News id is required.")
                if (!repository.deleteNews(newsId)) {
                    throw ApiException(HttpStatusCode.NotFound, "News item not found.")
                }
                call.response.status(HttpStatusCode.NoContent)
            }

            get("/schedules") {
                val requester = call.requireCurrentUser(repository)
                val requestedGroup = call.request.queryParameters["group"]?.takeIf { it.isNotBlank() }

                val schedules = if (requester.isTeacher()) {
                    when {
                        requestedGroup == null -> repository.getSchedules(null)
                            .filter { it.group in requester.managedGroups }

                        requestedGroup in requester.managedGroups -> repository.getSchedules(requestedGroup)

                        else -> throw ApiException(
                            HttpStatusCode.Forbidden,
                            "You do not have access to this group schedule."
                        )
                    }
                } else {
                    val studentGroup = requester.group
                        ?: throw ApiException(HttpStatusCode.Forbidden, "Student group is not assigned.")
                    if (requestedGroup != null && requestedGroup != studentGroup) {
                        throw ApiException(
                            HttpStatusCode.Forbidden,
                            "You can only view your own group schedule."
                        )
                    }
                    repository.getSchedules(studentGroup)
                }

                call.respond(schedules)
            }

            post("/schedules") {
                val teacher = call.requireTeacher(repository)
                val request = call.receive<ScheduleDto>().validated()
                if (request.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                val created = repository.createSchedule(request)
                call.respond(HttpStatusCode.Created, created)
            }

            put("/schedules/{id}") {
                val teacher = call.requireTeacher(repository)
                val scheduleId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "Schedule id is required.")
                val request = call.receive<ScheduleDto>().validated()
                if (request.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                val updated = repository.updateSchedule(scheduleId, request)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Schedule item not found.")
                call.respond(updated)
            }

            delete("/schedules/{id}") {
                val teacher = call.requireTeacher(repository)
                val scheduleId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "Schedule id is required.")
                val schedule = repository.getScheduleById(scheduleId)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Schedule item not found.")

                if (schedule.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                repository.deleteSchedule(scheduleId)
                call.response.status(HttpStatusCode.NoContent)
            }

            get("/grades") {
                val requester = call.requireCurrentUser(repository)
                val studentId = call.request.queryParameters["studentId"].requiredQuery("studentId").toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "studentId must be an integer.")
                val targetStudent = repository.getUserById(studentId)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Student not found.")

                val canAccess = requester.id == targetStudent.id ||
                    (requester.isTeacher() && targetStudent.group != null && targetStudent.group in requester.managedGroups)

                if (!canAccess) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not have access to these grades.")
                }

                call.respond(repository.getGrades(studentId))
            }

            post("/grades") {
                val teacher = call.requireTeacher(repository)
                val studentId = call.request.queryParameters["studentId"].requiredQuery("studentId").toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "studentId must be an integer.")
                repository.requireManagedStudent(studentId, teacher)

                val request = call.receive<GradeDto>().validated()
                val created = repository.createGrade(studentId, request)
                call.respond(HttpStatusCode.Created, created)
            }

            put("/grades/{id}") {
                val teacher = call.requireTeacher(repository)
                val gradeId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "Grade id is required.")
                val studentId = call.request.queryParameters["studentId"].requiredQuery("studentId").toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "studentId must be an integer.")
                repository.requireManagedStudent(studentId, teacher)

                val request = call.receive<GradeDto>().validated()
                val updated = repository.updateGrade(studentId, gradeId, request)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Grade not found.")
                call.respond(updated)
            }

            delete("/grades/{id}") {
                val teacher = call.requireTeacher(repository)
                val gradeId = call.parameters["id"]?.toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "Grade id is required.")
                val studentId = call.request.queryParameters["studentId"].requiredQuery("studentId").toIntOrNull()
                    ?: throw ApiException(HttpStatusCode.BadRequest, "studentId must be an integer.")
                repository.requireManagedStudent(studentId, teacher)

                if (!repository.deleteGrade(studentId, gradeId)) {
                    throw ApiException(HttpStatusCode.NotFound, "Grade not found.")
                }
                call.response.status(HttpStatusCode.NoContent)
            }

            post("/attendance/sessions") {
                val teacher = call.requireTeacher(repository)
                val request = call.receive<StartAttendanceSessionRequestDto>().validated()
                if (request.teacherId != teacher.id) {
                    throw ApiException(HttpStatusCode.Forbidden, "You can only start your own attendance session.")
                }

                val schedule = repository.getScheduleById(request.scheduleId)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Schedule item not found.")
                if (schedule.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                val session = repository.startOrResumeAttendanceSession(request.scheduleId, teacher.id)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Schedule item not found.")
                call.respond(session)
            }

            get("/attendance/sessions/{id}") {
                val session = call.requireAttendanceSession(repository)
                call.respond(session)
            }

            get("/attendance/sessions/{id}/records") {
                val session = call.requireAttendanceSession(repository)
                call.respond(repository.getAttendanceRecords(session.id))
            }

            post("/attendance/sessions/{id}/records") {
                val teacher = call.requireTeacher(repository)
                val session = call.requireAttendanceSession(repository)
                if (session.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }
                if (session.state == "CLOSED") {
                    throw ApiException(HttpStatusCode.Conflict, "Attendance session is already closed.")
                }

                val request = call.receive<AttendanceMarkRequestDto>().validated()
                val student = repository.requireManagedStudent(request.studentId, teacher)
                if (student.group != session.group) {
                    throw ApiException(HttpStatusCode.Forbidden, "Student is not a member of this attendance group.")
                }

                val record = repository.markAttendance(session.id, request)
                    ?: throw ApiException(HttpStatusCode.Conflict, "Attendance session is not available.")
                call.respond(record)
            }

            post("/attendance/sessions/{id}/close") {
                val teacher = call.requireTeacher(repository)
                val session = call.requireAttendanceSession(repository)
                if (session.group !in teacher.managedGroups) {
                    throw ApiException(HttpStatusCode.Forbidden, "You do not manage this group.")
                }

                val closedSession = repository.closeAttendanceSession(session.id)
                    ?: throw ApiException(HttpStatusCode.NotFound, "Attendance session not found.")
                call.respond(closedSession)
            }

            get("/attendance/history") {
                val student = call.requireAttendanceStudentAccess(repository)
                call.respond(repository.getAttendanceHistory(student.id))
            }

            get("/attendance/summary") {
                val student = call.requireAttendanceStudentAccess(repository)
                call.respond(repository.getAttendanceSummary(student.id))
            }
        }
    }
}

private fun String?.requiredQuery(name: String): String {
    return this?.takeIf { it.isNotBlank() }
        ?: throw ApiException(HttpStatusCode.BadRequest, "Query parameter '$name' is required.")
}

private fun LoginRequestDto.validated(): LoginRequestDto {
    if (email.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Email is required.")
    }
    if (password.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Password is required.")
    }
    return copy(email = email.trim(), password = password.trim())
}

private fun NewsDto.validated(): NewsDto {
    if (title.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "News title is required.")
    }
    if (content.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "News content is required.")
    }
    if (date.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "News date is required.")
    }
    return copy(
        title = title.trim(),
        content = content.trim(),
        date = date.trim()
    )
}

private fun ScheduleDto.validated(): ScheduleDto {
    if (subject.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Schedule subject is required.")
    }
    if (time.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Schedule time is required.")
    }
    if (teacher.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Teacher name is required.")
    }
    if (room.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Room is required.")
    }
    if (group.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Group is required.")
    }
    return copy(
        subject = subject.trim(),
        time = time.trim(),
        teacher = teacher.trim(),
        room = room.trim(),
        group = group.trim()
    )
}

private fun GradeDto.validated(): GradeDto {
    if (subject.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Grade subject is required.")
    }
    if (score.isBlank()) {
        throw ApiException(HttpStatusCode.BadRequest, "Grade score is required.")
    }
    return copy(
        subject = subject.trim(),
        score = score.trim()
    )
}

private fun StartAttendanceSessionRequestDto.validated(): StartAttendanceSessionRequestDto {
    if (scheduleId <= 0) {
        throw ApiException(HttpStatusCode.BadRequest, "Schedule id is required.")
    }
    if (teacherId <= 0) {
        throw ApiException(HttpStatusCode.BadRequest, "Teacher id is required.")
    }
    return this
}

private fun AttendanceMarkRequestDto.validated(): AttendanceMarkRequestDto {
    val allowedStatuses = setOf("PRESENT", "LATE", "ABSENT", "EXCUSED")
    val allowedSources = setOf("MANUAL", "QR")
    val normalizedStatus = status.trim().uppercase()
    val normalizedSource = source.trim().uppercase()
    if (studentId <= 0) {
        throw ApiException(HttpStatusCode.BadRequest, "Student id is required.")
    }
    if (normalizedStatus !in allowedStatuses) {
        throw ApiException(HttpStatusCode.BadRequest, "Attendance status is not supported.")
    }
    if (normalizedSource !in allowedSources) {
        throw ApiException(HttpStatusCode.BadRequest, "Attendance source is not supported.")
    }
    return copy(
        status = normalizedStatus,
        source = normalizedSource,
        comment = comment?.trim()?.takeIf { it.isNotBlank() }
    )
}

private suspend fun ApplicationCall.requireCurrentUser(repository: UniversityRepository): UserDto {
    val principal = principal<JWTPrincipal>()
        ?: throw ApiException(HttpStatusCode.Unauthorized, "Authentication is required.")
    val userId = principal.payload.getClaim("userId").asInt()
        ?: throw ApiException(HttpStatusCode.Unauthorized, "Token does not contain a user id.")

    return repository.getUserById(userId)
        ?: throw ApiException(HttpStatusCode.Unauthorized, "Authenticated user was not found.")
}

private suspend fun ApplicationCall.requireTeacher(repository: UniversityRepository): UserDto {
    val user = requireCurrentUser(repository)
    if (!user.isTeacher()) {
        throw ApiException(HttpStatusCode.Forbidden, "Teacher access is required.")
    }
    return user
}

private suspend fun ApplicationCall.requireNewsManager(repository: UniversityRepository): UserDto {
    val user = requireCurrentUser(repository)
    if (!user.permissions.contains("manage_news")) {
        throw ApiException(HttpStatusCode.Forbidden, "News management permission is required.")
    }
    return user
}

private suspend fun ApplicationCall.requireAttendanceSession(repository: UniversityRepository): AttendanceSessionDto {
    val requester = requireCurrentUser(repository)
    val sessionId = parameters["id"]?.toIntOrNull()
        ?: throw ApiException(HttpStatusCode.BadRequest, "Attendance session id is required.")
    val session = repository.getAttendanceSession(sessionId)
        ?: throw ApiException(HttpStatusCode.NotFound, "Attendance session not found.")

    val canAccess = requester.isTeacher() && session.group in requester.managedGroups
    if (!canAccess) {
        throw ApiException(HttpStatusCode.Forbidden, "You do not have access to this attendance session.")
    }

    return session
}

private suspend fun ApplicationCall.requireAttendanceStudentAccess(repository: UniversityRepository): UserDto {
    val requester = requireCurrentUser(repository)
    val studentId = request.queryParameters["studentId"].requiredQuery("studentId").toIntOrNull()
        ?: throw ApiException(HttpStatusCode.BadRequest, "studentId must be an integer.")
    val student = repository.getUserById(studentId)
        ?: throw ApiException(HttpStatusCode.NotFound, "Student not found.")

    val canAccess = requester.id == student.id ||
        (requester.isTeacher() && student.group != null && student.group in requester.managedGroups)

    if (!canAccess) {
        throw ApiException(HttpStatusCode.Forbidden, "You do not have access to this attendance data.")
    }

    return student
}

private suspend fun UniversityRepository.requireManagedStudent(
    studentId: Int,
    teacher: UserDto
): UserDto {
    val student = getUserById(studentId)
        ?: throw ApiException(HttpStatusCode.NotFound, "Student not found.")

    val canManage = teacher.isTeacher() &&
        student.baseRole == "student" &&
        student.group != null &&
        student.group in teacher.managedGroups

    if (!canManage) {
        throw ApiException(HttpStatusCode.Forbidden, "You do not manage this student.")
    }

    return student
}

private fun UserDto.isTeacher(): Boolean = baseRole == "teacher"

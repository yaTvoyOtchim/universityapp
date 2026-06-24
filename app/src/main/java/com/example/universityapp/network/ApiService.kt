package com.example.universityapp.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @GET("auth/me")
    suspend fun getCurrentUser(): UserDto

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: Int): UserDto

    @GET("students")
    suspend fun getStudentsByGroup(@Query("group") group: String): List<UserDto>

    @GET("news")
    suspend fun getNews(): List<NewsDto>

    @POST("news")
    suspend fun createNews(@Body news: NewsDto): NewsDto

    @PUT("news/{id}")
    suspend fun updateNews(@Path("id") newsId: Int, @Body news: NewsDto): NewsDto

    @DELETE("news/{id}")
    suspend fun deleteNews(@Path("id") newsId: Int)

    @GET("schedules")
    suspend fun getSchedules(@Query("group") group: String? = null): List<ScheduleDto>

    @POST("schedules")
    suspend fun createSchedule(@Body schedule: ScheduleDto): ScheduleDto

    @PUT("schedules/{id}")
    suspend fun updateSchedule(@Path("id") scheduleId: Int, @Body schedule: ScheduleDto): ScheduleDto

    @DELETE("schedules/{id}")
    suspend fun deleteSchedule(@Path("id") scheduleId: Int)

    @GET("grades")
    suspend fun getGrades(@Query("studentId") studentId: Int): List<GradeDto>

    @POST("grades")
    suspend fun createGrade(
        @Query("studentId") studentId: Int,
        @Body grade: GradeDto
    ): GradeDto

    @PUT("grades/{id}")
    suspend fun updateGrade(
        @Path("id") gradeId: Int,
        @Query("studentId") studentId: Int,
        @Body grade: GradeDto
    ): GradeDto

    @DELETE("grades/{id}")
    suspend fun deleteGrade(
        @Path("id") gradeId: Int,
        @Query("studentId") studentId: Int
    )

    @POST("attendance/sessions")
    suspend fun startAttendanceSession(@Body request: StartAttendanceSessionRequestDto): AttendanceSessionDto

    @GET("attendance/sessions/{id}")
    suspend fun getAttendanceSession(@Path("id") sessionId: Int): AttendanceSessionDto

    @GET("attendance/sessions/{id}/records")
    suspend fun getAttendanceRecords(@Path("id") sessionId: Int): List<AttendanceRecordDto>

    @POST("attendance/sessions/{id}/records")
    suspend fun markAttendance(
        @Path("id") sessionId: Int,
        @Body request: AttendanceMarkRequestDto
    ): AttendanceRecordDto

    @POST("attendance/sessions/{id}/close")
    suspend fun closeAttendanceSession(@Path("id") sessionId: Int): AttendanceSessionDto

    @GET("attendance/history")
    suspend fun getAttendanceHistory(@Query("studentId") studentId: Int): List<AttendanceHistoryItemDto>

    @GET("attendance/summary")
    suspend fun getAttendanceSummary(@Query("studentId") studentId: Int): AttendanceSummaryDto
}

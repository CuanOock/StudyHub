package com.example.studyhub.data.remote.api

import com.example.studyhub.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<Unit>

    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>

    // Devices / Notifications
    @POST("api/devices")
    suspend fun registerDevice(@Body device: DeviceDto): Response<Unit>

    // Users
    @GET("api/users/profile/{id}")
    suspend fun getUser(@Path("id") id: String): UserDto

    @PUT("api/users/profile/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body user: UserDto): Response<Unit>

    @POST("api/users/profile")
    suspend fun createUser(@Body user: UserDto): UserDto

    // Tasks
    @GET("api/tasks")
    suspend fun getTasks(): List<TaskDto>

    @GET("api/tasks/{id}")
    suspend fun getTask(@Path("id") id: String): TaskDto

    @POST("api/tasks")
    suspend fun createTask(@Body task: TaskDto): TaskDto

    @PUT("api/tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body task: TaskDto): Response<Unit>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Unit>

    // Subjects
    @GET("api/subjects")
    suspend fun getSubjects(): List<SubjectDto>

    @POST("api/subjects")
    suspend fun createSubject(@Body subject: SubjectDto): SubjectDto

    @PUT("api/subjects/{id}")
    suspend fun updateSubject(@Path("id") id: String, @Body subject: SubjectDto): Response<Unit>

    @DELETE("api/subjects/{id}")
    suspend fun deleteSubject(@Path("id") id: String): Response<Unit>

    // Notes
    @GET("api/notes")
    suspend fun getNotes(): List<NoteDto>

    @GET("api/notes/{id}")
    suspend fun getNote(@Path("id") id: String): NoteDto

    @POST("api/notes")
    suspend fun createNote(@Body note: NoteDto): NoteDto

    @PUT("api/notes/{id}")
    suspend fun updateNote(@Path("id") id: String, @Body note: NoteDto): Response<Unit>

    @DELETE("api/notes/{id}")
    suspend fun deleteNote(@Path("id") id: String): Response<Unit>

    // Calendar Events
    @GET("api/timeline")
    suspend fun getTimeline(): List<CalendarEventDto>

    @POST("api/timeline/events")
    suspend fun createEvent(@Body event: CalendarEventDto): CalendarEventDto

    @PUT("api/timeline/events/{id}")
    suspend fun updateEvent(@Path("id") id: String, @Body event: CalendarEventDto): Response<Unit>

    @DELETE("api/timeline/events/{id}")
    suspend fun deleteEvent(@Path("id") id: String): Response<Unit>

    // Study Sessions
    @GET("api/study-sessions")
    suspend fun getStudySessions(): List<StudySessionDto>

    @POST("api/study-sessions")
    suspend fun createStudySession(@Body session: StudySessionDto): StudySessionDto

    @GET("api/study-sessions/stats")
    suspend fun getStats(): StatsDto

    // Badges
    @GET("api/badges")
    suspend fun getBadges(): List<BadgeDto>

    // Study Spots
    @GET("api/spots")
    suspend fun getStudySpots(): List<StudySpotDto>

    @GET("api/spots/search")
    suspend fun searchStudySpots(@Query("query") query: String): List<StudySpotDto>

    @GET("api/spots/nearby")
    suspend fun getNearbyStudySpots(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): List<StudySpotDto>

    @GET("api/settings/{userId}")
    suspend fun getSettings(@Path("userId") userId: String): SettingsDto

    @PUT("api/settings/{userId}")
    suspend fun updateSettings(
        @Path("userId") userId: String,
        @Body settings: SettingsDto
    ): Response<Unit>

    @POST("api/settings")
    suspend fun createSettings(@Body settings: SettingsDto): SettingsDto
}
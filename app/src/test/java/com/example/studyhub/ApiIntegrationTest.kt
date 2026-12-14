
package com.example.studyhub

import com.example.studyhub.data.remote.api.ApiService
import com.example.studyhub.data.remote.dto.LoginRequest
import com.example.studyhub.data.remote.dto.RegisterRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ApiIntegrationTest {

    private lateinit var mockServer: MockWebServer
    private lateinit var api: ApiService

    @Before
    fun setup() {
        mockServer = MockWebServer()
        mockServer.start()

        api = Retrofit.Builder()
            .baseUrl(mockServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockServer.shutdown()
    }

    // TASKS

    @Test
    fun getTasksReturnsParsedTaskList(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    [
                      {
                        "taskId": "t1",
                        "userId": "u1",
                        "title": "PROG7314 POE Part 2",
                        "notes": null,
                        "dueDate": "2026-09-25T23:59:00Z",
                        "priority": "Urgent",
                        "category": "Academic",
                        "completed": false,
                        "subjectId": "sub_001"
                      },
                      {
                        "taskId": "t2",
                        "userId": "u1",
                        "title": "INSY7314 Exam",
                        "notes": null,
                        "dueDate": null,
                        "priority": "DueSoon",
                        "category": "Academic",
                        "completed": true,
                        "subjectId": null
                      }
                    ]
                    """.trimIndent()
                )
        )

        val tasks = api.getTasks()

        assertEquals(2, tasks.size)
        assertEquals("t1", tasks[0].taskId)
        assertEquals("PROG7314 POE Part 2", tasks[0].title)
        assertEquals("Urgent", tasks[0].priority)
        assertFalse(tasks[0].completed)

        assertEquals("t2", tasks[1].taskId)
        assertEquals("DueSoon", tasks[1].priority)
        assertTrue(tasks[1].completed)
        assertNull(tasks[1].dueDate)
    }

    @Test
    fun getTasksReturnsEmptyListWhenNoTasksExist(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("[]")
        )

        assertTrue(api.getTasks().isEmpty())
    }

    @Test
    fun getTaskUsesCorrectEndpoint(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "taskId": "t99",
                      "userId": "u1",
                      "title": "Single Task",
                      "notes": "Some notes",
                      "dueDate": null,
                      "priority": "Normal",
                      "category": "Personal",
                      "completed": false,
                      "subjectId": null
                    }
                    """.trimIndent()
                )
        )

        val task = api.getTask("t99")
        val request = mockServer.takeRequest()

        assertEquals("t99", task.taskId)
        assertEquals("Single Task", task.title)
        assertEquals("GET", request.method)
        assertEquals("/api/tasks/t99", request.path)
    }

    @Test
    fun getTaskThrowsHttpExceptionWhenServerReturnsNotFound(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse().setResponseCode(404)
        )

        try {
            api.getTask("missing")
            fail("Expected an HTTP 404 exception")
        } catch (exception: HttpException) {
            assertEquals(404, exception.code())
        }
    }

    // STATISTICS

    @Test
    fun getStatsParsesResponseCorrectly(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "currentStreak": 7,
                      "longestStreak": 14,
                      "focusHoursThisWeek": 13,
                      "totalSessions": 42,
                      "tasksCompletedThisWeek": 5,
                      "gradeAverage": 78,
                      "attendanceRate": 92
                    }
                    """.trimIndent()
                )
        )

        val stats = api.getStats()

        assertEquals(7, stats.currentStreak)
        assertEquals(14, stats.longestStreak)
        assertEquals(13, stats.focusHoursThisWeek)
        assertEquals(42, stats.totalSessions)
        assertEquals(5, stats.tasksCompletedThisWeek)
        assertEquals(78, stats.gradeAverage)
        assertEquals(92, stats.attendanceRate)
    }

    // AUTHENTICATION

    @Test
    fun loginSendsCorrectRequest(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse().setResponseCode(200)
        )

        val response = api.login(
            LoginRequest(idToken = "test-firebase-token")
        )

        val request = mockServer.takeRequest()

        assertTrue(response.isSuccessful)
        assertEquals("POST", request.method)
        assertEquals("/api/auth/login", request.path)
        assertTrue(request.body.readUtf8().contains("test-firebase-token"))
    }

    @Test
    fun registerSendsCorrectRequest(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse().setResponseCode(200)
        )

        val response = api.register(
            RegisterRequest(
                idToken = "test-firebase-token",
                studentId = "ST10446907"
            )
        )

        val request = mockServer.takeRequest()
        val requestBody = request.body.readUtf8()

        assertTrue(response.isSuccessful)
        assertEquals("POST", request.method)
        assertEquals("/api/auth/register", request.path)
        assertTrue(requestBody.contains("test-firebase-token"))
        assertTrue(requestBody.contains("ST10446907"))
    }

    @Test
    fun loginReportsUnauthorizedResponse(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse().setResponseCode(401)
        )

        val response = api.login(
            LoginRequest(idToken = "invalid-token")
        )

        assertEquals(401, response.code())
        assertFalse(response.isSuccessful)
    }

    @Test
    fun registerReportsServerError(): Unit = runBlocking {
        mockServer.enqueue(
            MockResponse().setResponseCode(500)
        )

        val response = api.register(
            RegisterRequest(
                idToken = "test-token",
                studentId = "ST10446907"
            )
        )

        assertEquals(500, response.code())
        assertFalse(response.isSuccessful)
    }
}

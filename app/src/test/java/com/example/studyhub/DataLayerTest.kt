
package com.example.studyhub

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.studyhub.data.local.AppDatabase
import com.example.studyhub.data.local.entity.TaskEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.model.TaskCategory
import com.example.studyhub.data.model.TaskPriority
import com.example.studyhub.data.remote.dto.TaskDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataLayerTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // TASK DATABASE OPERATIONS

    @Test
    fun insertTaskCanBeRetrievedById() = runBlocking {
        val task = createTask(
            taskId = "t1",
            title = "PROG7314 POE",
            priority = "Urgent",
            category = "Academic",
            dueDate = "2026-09-20T23:59:00Z",
            subjectId = "sub_001"
        )

        db.taskDao().upsert(task)

        val retrieved = db.taskDao().getById("t1")

        assertNotNull(retrieved)
        assertEquals("PROG7314 POE", retrieved?.title)
        assertEquals("Urgent", retrieved?.priority)
        assertEquals("Academic", retrieved?.category)
        assertEquals("sub_001", retrieved?.subjectId)
    }

    @Test
    fun observingTasksEmitsNewlyInsertedTask() = runBlocking {
        val userId = "u1"
        val tasksFlow = db.taskDao().observeAllForUser(userId)

        assertTrue(tasksFlow.first().isEmpty())

        db.taskDao().upsert(
            createTask(
                taskId = "t1",
                userId = userId,
                title = "Test task"
            )
        )

        val tasks = tasksFlow.first()

        assertEquals(1, tasks.size)
        assertEquals("Test task", tasks.first().title)
    }

    @Test
    fun tasksAreIsolatedBetweenUsers() = runBlocking {
        db.taskDao().upsert(
            createTask(
                taskId = "t1",
                userId = "u1",
                title = "User One Task"
            )
        )

        db.taskDao().upsert(
            createTask(
                taskId = "t2",
                userId = "u2",
                title = "User Two Task"
            )
        )

        val userOneTasks = db.taskDao().observeAllForUser("u1").first()
        val userTwoTasks = db.taskDao().observeAllForUser("u2").first()

        assertEquals(1, userOneTasks.size)
        assertEquals("User One Task", userOneTasks.first().title)

        assertEquals(1, userTwoTasks.size)
        assertEquals("User Two Task", userTwoTasks.first().title)
    }

    @Test
    fun deletingTaskRemovesItFromDatabase() = runBlocking {
        db.taskDao().upsert(
            createTask(taskId = "t1", title = "Task to delete")
        )

        assertNotNull(db.taskDao().getById("t1"))

        db.taskDao().deleteById("t1")

        assertNull(db.taskDao().getById("t1"))
    }

    // DATA MAPPING

    @Test
    fun taskDtoCanBeConvertedToEntityAndBack() {
        val dto = TaskDto(
            taskId = "t1",
            userId = "u1",
            title = "Test task",
            notes = "Study notes",
            dueDate = null,
            priority = "DueSoon",
            category = "Group",
            completed = true,
            subjectId = null
        )

        val entity = dto.toEntity()
        val convertedDto = entity.toDto()

        assertEquals(dto.taskId, convertedDto.taskId)
        assertEquals(dto.userId, convertedDto.userId)
        assertEquals(dto.title, convertedDto.title)
        assertEquals(dto.notes, convertedDto.notes)
        assertEquals(dto.priority, convertedDto.priority)
        assertEquals(dto.category, convertedDto.category)
        assertEquals(dto.completed, convertedDto.completed)
        assertTrue(entity.isSynced)
    }

    // ENUM MAPPING

    @Test
    fun taskPriorityMapsApiValuesCorrectly() {
        assertEquals(TaskPriority.URGENT, TaskPriority.fromApi("Urgent"))
        assertEquals(TaskPriority.DUE_SOON, TaskPriority.fromApi("DueSoon"))
        assertEquals(TaskPriority.NORMAL, TaskPriority.fromApi("Normal"))

        assertEquals(TaskPriority.URGENT, TaskPriority.fromApi("urgent"))
        assertEquals(TaskPriority.DUE_SOON, TaskPriority.fromApi("duesoon"))

        assertNull(TaskPriority.fromApi(null))
        assertNull(TaskPriority.fromApi(""))
        assertNull(TaskPriority.fromApi("NotARealPriority"))
    }

    @Test
    fun taskCategoryMapsApiValuesCorrectly() {
        assertEquals(TaskCategory.PERSONAL, TaskCategory.fromApi("Personal"))
        assertEquals(TaskCategory.GROUP, TaskCategory.fromApi("Group"))
        assertEquals(TaskCategory.ACADEMIC, TaskCategory.fromApi("Academic"))

        assertNull(TaskCategory.fromApi(null))
        assertNull(TaskCategory.fromApi("NotARealCategory"))
    }

    // TEST DATA FACTORY

    private fun createTask(
        taskId: String,
        userId: String = "u1",
        title: String = "Test task",
        priority: String? = null,
        category: String? = null,
        dueDate: String? = null,
        subjectId: String? = null
    ) = TaskEntity(
        taskId = taskId,
        userId = userId,
        title = title,
        notes = null,
        dueDate = dueDate,
        priority = priority,
        category = category,
        completed = false,
        subjectId = subjectId
    )
}

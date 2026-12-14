using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyTask = StudyHubAPI.Models.Task;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/tasks")]
    public class TasksController : ControllerBase
    {
        private readonly TaskFirestoreService _taskService;

        public TasksController(TaskFirestoreService taskService)
        {
            _taskService = taskService;
        }

        // GET: api/tasks
        [HttpGet]
        public async Task<ActionResult<IEnumerable<StudyTask>>> GetTasks()
        {
            var tasks = await _taskService.GetTasksAsync();

            return Ok(tasks);
        }

        // GET: api/tasks/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<StudyTask>> GetTask(string id)
        {
            var task = await _taskService.GetTaskAsync(id);

            if (task == null)
                return NotFound();

            return Ok(task);
        }

        // POST: api/tasks
        [HttpPost]
        public async Task<ActionResult<StudyTask>> CreateTask(
            StudyTask task)
        {
            if (string.IsNullOrWhiteSpace(task.TaskId))
                return BadRequest("TaskId is required.");

            if (await _taskService.TaskExistsAsync(task.TaskId))
                return Conflict("A task with this TaskId already exists.");

            await _taskService.CreateTaskAsync(task);

            return CreatedAtAction(
                nameof(GetTask),
                new { id = task.TaskId },
                task);
        }

        // PUT: api/tasks/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateTask(
            string id,
            StudyTask updatedTask)
        {
            if (id != updatedTask.TaskId)
                return BadRequest("TaskId does not match the URL.");

            var existingTask = await _taskService.GetTaskAsync(id);

            if (existingTask == null)
                return NotFound();

            await _taskService.UpdateTaskAsync(updatedTask);

            return NoContent();
        }

        // DELETE: api/tasks/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteTask(string id)
        {
            var existingTask = await _taskService.GetTaskAsync(id);

            if (existingTask == null)
                return NotFound();

            await _taskService.DeleteTaskAsync(id);

            return NoContent();
        }
    }
}
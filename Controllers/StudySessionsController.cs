using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/study-sessions")]
    public class StudySessionsController : ControllerBase
    {
        private readonly StudySessionFirestoreService _sessionService;

        public StudySessionsController(
            StudySessionFirestoreService sessionService)
        {
            _sessionService = sessionService;
        }

        // GET: api/study-sessions
        [HttpGet]
        public async Task<ActionResult<IEnumerable<StudySession>>> GetSessions()
        {
            var sessions = await _sessionService.GetSessionsAsync();

            return Ok(sessions);
        }

        // GET: api/study-sessions/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<StudySession>> GetSession(string id)
        {
            var session = await _sessionService.GetSessionAsync(id);

            if (session == null)
                return NotFound();

            return Ok(session);
        }

        // POST: api/study-sessions
        [HttpPost]
        public async Task<ActionResult<StudySession>> CreateSession(
            StudySession session)
        {
            if (string.IsNullOrWhiteSpace(session.SessionId))
                return BadRequest("SessionId is required.");

            if (await _sessionService.SessionExistsAsync(session.SessionId))
                return Conflict(
                    "A session with this SessionId already exists.");

            await _sessionService.CreateSessionAsync(session);

            return CreatedAtAction(
                nameof(GetSession),
                new { id = session.SessionId },
                session);
        }

        // PUT: api/study-sessions/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateSession(
            string id,
            StudySession updatedSession)
        {
            if (id != updatedSession.SessionId)
                return BadRequest("SessionId does not match the URL.");

            var existingSession =
                await _sessionService.GetSessionAsync(id);

            if (existingSession == null)
                return NotFound();

            await _sessionService.UpdateSessionAsync(updatedSession);

            return NoContent();
        }

        // DELETE: api/study-sessions/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteSession(string id)
        {
            var existingSession =
                await _sessionService.GetSessionAsync(id);

            if (existingSession == null)
                return NotFound();

            await _sessionService.DeleteSessionAsync(id);

            return NoContent();
        }

        // GET: api/study-sessions/stats
        [HttpGet("stats")]
        public async Task<IActionResult> GetStats()
        {
            var sessions = await _sessionService.GetAllSessionsAsync();

            return Ok(new
            {
                totalSessions = sessions.Count,
                totalMinutes = sessions.Sum(
                    s => s.DurationMinutes)
            });
        }
    }
}
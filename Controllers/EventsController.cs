using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/timeline")]
    public class EventsController : ControllerBase
    {
        private readonly EventFirestoreService _eventService;
        private readonly NotificationFirestoreService _notificationService;
        public EventsController(
    EventFirestoreService eventService,
    NotificationFirestoreService notificationService)
        {
            _eventService = eventService;
            _notificationService = notificationService;
        }

        // GET: api/timeline
        [HttpGet]
        public async Task<ActionResult<IEnumerable<CalendarEvent>>> GetEvents()
        {
            var events = await _eventService.GetEventsAsync();

            return Ok(events);
        }

        // GET: api/timeline/events/{id}
        [HttpGet("events/{id}")]
        public async Task<ActionResult<CalendarEvent>> GetEvent(string id)
        {
            var calendarEvent = await _eventService.GetEventAsync(id);

            if (calendarEvent == null)
                return NotFound();

            return Ok(calendarEvent);
        }

        // POST: api/timeline/events
        [HttpPost("events")]
        public async Task<ActionResult<CalendarEvent>> CreateEvent(
            CalendarEvent calendarEvent)
        {
            if (string.IsNullOrWhiteSpace(calendarEvent.EventId))
                return BadRequest("EventId is required.");

            if (await _eventService.EventExistsAsync(calendarEvent.EventId))
                return Conflict("An event with this EventId already exists.");

            calendarEvent.CreatedAt = DateTime.UtcNow;
            calendarEvent.UpdatedAt = DateTime.UtcNow;

            await _eventService.CreateEventAsync(calendarEvent);
            try
            {
                await _notificationService.SendPushToUserAsync(
                    calendarEvent.UserId,
                    "Calendar event created",
                    $"Your event '{calendarEvent.Title}' has been added to your timeline.");
            }
            catch (Exception ex)
            {
                // A push failure must not undo a successfully created event.
                Console.WriteLine($"Failed to send event-created notification: {ex.Message}");
            }
            return CreatedAtAction(
                nameof(GetEvent),
                new { id = calendarEvent.EventId },
                calendarEvent);
        }

        // PUT: api/timeline/events/{id}
        [HttpPut("events/{id}")]
        public async Task<IActionResult> UpdateEvent(
            string id,
            CalendarEvent updatedEvent)
        {
            if (id != updatedEvent.EventId)
                return BadRequest("EventId does not match the URL.");

            var existingEvent = await _eventService.GetEventAsync(id);

            if (existingEvent == null)
                return NotFound();

            updatedEvent.UpdatedAt = DateTime.UtcNow;

            await _eventService.UpdateEventAsync(updatedEvent);

            return NoContent();
        }

        // DELETE: api/timeline/events/{id}
        [HttpDelete("events/{id}")]
        public async Task<IActionResult> DeleteEvent(string id)
        {
            var existingEvent = await _eventService.GetEventAsync(id);

            if (existingEvent == null)
                return NotFound();

            await _eventService.DeleteEventAsync(id);

            return NoContent();
        }
    }
}
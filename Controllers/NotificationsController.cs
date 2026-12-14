using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/notifications")]
    public class NotificationsController : ControllerBase
    {
        private readonly NotificationFirestoreService _notificationService;

        public NotificationsController(
            NotificationFirestoreService notificationService)
        {
            _notificationService = notificationService;
        }

        // GET: api/notifications
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Notification>>> GetNotifications()
        {
            var notifications =
                await _notificationService.GetNotificationsAsync();

            return Ok(notifications);
        }

        // GET: api/notifications/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<Notification>> GetNotification(
            string id)
        {
            var notification =
                await _notificationService.GetNotificationAsync(id);

            if (notification == null)
                return NotFound();

            return Ok(notification);
        }

        // POST: api/notifications
        [HttpPost]
        public async Task<ActionResult<Notification>> CreateNotification(
            Notification notification)
        {
            if (string.IsNullOrWhiteSpace(notification.NotificationId))
                return BadRequest("NotificationId is required.");

            if (await _notificationService
                .NotificationExistsAsync(notification.NotificationId))
            {
                return Conflict(
                    "A notification with this NotificationId already exists.");
            }

            notification.CreatedAt = DateTime.UtcNow;

            await _notificationService
                .CreateNotificationAsync(notification);

            return CreatedAtAction(
                nameof(GetNotification),
                new { id = notification.NotificationId },
                notification);
        }

        // PUT: api/notifications/{id}/read
        [HttpPut("{id}/read")]
        public async Task<IActionResult> MarkAsRead(string id)
        {
            var notification =
                await _notificationService.GetNotificationAsync(id);

            if (notification == null)
                return NotFound();

            notification.IsRead = true;

            await _notificationService
                .UpdateNotificationAsync(notification);

            return NoContent();
        }

        // DELETE: api/notifications/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteNotification(string id)
        {
            var notification =
                await _notificationService.GetNotificationAsync(id);

            if (notification == null)
                return NotFound();

            await _notificationService.DeleteNotificationAsync(id);

            return NoContent();
        }
    }
}
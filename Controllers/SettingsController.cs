using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/settings")]
    public class SettingsController : ControllerBase
    {
        private readonly SettingsFirestoreService _settingsService;

        public SettingsController(SettingsFirestoreService settingsService)
        {
            _settingsService = settingsService;
        }

        // GET: api/settings/{userId}
        [HttpGet("{userId}")]
        public async Task<ActionResult<Settings>> GetSettings(string userId)
        {
            var settings = await _settingsService.GetSettingsAsync(userId);

            if (settings == null)
                return NotFound();

            return Ok(settings);
        }

        // POST: api/settings
        [HttpPost]
        public async Task<ActionResult<Settings>> CreateSettings(
            Settings settings)
        {
            if (string.IsNullOrWhiteSpace(settings.UserId))
                return BadRequest("UserId is required.");

            var existingSettings =
                await _settingsService.GetSettingsAsync(settings.UserId);

            if (existingSettings != null)
                return Conflict(
                    "Settings for this user already exist.");

            await _settingsService.CreateSettingsAsync(settings);

            return CreatedAtAction(
                nameof(GetSettings),
                new { userId = settings.UserId },
                settings);
        }

        // PUT: api/settings/{userId}
        [HttpPut("{userId}")]
        public async Task<IActionResult> UpdateSettings(
            string userId,
            Settings updatedSettings)
        {
            if (userId != updatedSettings.UserId)
                return BadRequest("UserId does not match the URL.");

            var existingSettings =
                await _settingsService.GetSettingsAsync(userId);

            if (existingSettings == null)
                return NotFound();

            await _settingsService.UpdateSettingsAsync(updatedSettings);

            return NoContent();
        }

        // DELETE: api/settings/{userId}
        [HttpDelete("{userId}")]
        public async Task<IActionResult> DeleteSettings(string userId)
        {
            var existingSettings =
                await _settingsService.GetSettingsAsync(userId);

            if (existingSettings == null)
                return NotFound();

            await _settingsService.DeleteSettingsAsync(userId);

            return NoContent();
        }
    }
}
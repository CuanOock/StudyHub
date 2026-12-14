using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/badges")]
    public class BadgesController : ControllerBase
    {
        private readonly BadgeFirestoreService _badgeService;

        public BadgesController(BadgeFirestoreService badgeService)
        {
            _badgeService = badgeService;
        }

        // GET: api/badges
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Badge>>> GetBadges()
        {
            var badges = await _badgeService.GetBadgesAsync();

            return Ok(badges);
        }

        // GET: api/badges/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<Badge>> GetBadge(string id)
        {
            var badge = await _badgeService.GetBadgeAsync(id);

            if (badge == null)
                return NotFound();

            return Ok(badge);
        }

        // POST: api/badges
        [HttpPost]
        public async Task<ActionResult<Badge>> CreateBadge(Badge badge)
        {
            if (string.IsNullOrWhiteSpace(badge.BadgeId))
                return BadRequest("BadgeId is required.");

            if (await _badgeService.BadgeExistsAsync(badge.BadgeId))
                return Conflict(
                    "A badge with this BadgeId already exists.");

            if (badge.IsEarned && badge.EarnedAt == null)
                badge.EarnedAt = DateTime.UtcNow;

            await _badgeService.CreateBadgeAsync(badge);

            return CreatedAtAction(
                nameof(GetBadge),
                new { id = badge.BadgeId },
                badge);
        }

        // PUT: api/badges/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateBadge(
            string id,
            Badge updatedBadge)
        {
            if (id != updatedBadge.BadgeId)
                return BadRequest("BadgeId does not match the URL.");

            var existingBadge =
                await _badgeService.GetBadgeAsync(id);

            if (existingBadge == null)
                return NotFound();

            updatedBadge.EarnedAt =
                updatedBadge.IsEarned && updatedBadge.EarnedAt == null
                    ? DateTime.UtcNow
                    : updatedBadge.EarnedAt;

            await _badgeService.UpdateBadgeAsync(updatedBadge);

            return NoContent();
        }

        // DELETE: api/badges/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteBadge(string id)
        {
            var existingBadge =
                await _badgeService.GetBadgeAsync(id);

            if (existingBadge == null)
                return NotFound();

            await _badgeService.DeleteBadgeAsync(id);

            return NoContent();
        }
    }
}
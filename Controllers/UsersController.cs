using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/users")]
    public class UsersController : ControllerBase
    {
        private readonly UserFirestoreService _userService;

        public UsersController(UserFirestoreService userService)
        {
            _userService = userService;
        }

        // GET: api/users/profile/{id}
        [HttpGet("profile/{id}")]
        public async Task<ActionResult<User>> GetProfile(string id)
        {
            var user = await _userService.GetUserAsync(id);

            if (user == null)
                return NotFound();

            return Ok(user);
        }

        // POST: api/users/profile
        [HttpPost("profile")]
        public async Task<ActionResult<User>> CreateProfile(User user)
        {
            if (string.IsNullOrWhiteSpace(user.UserId))
                return BadRequest("UserId is required.");

            if (await _userService.UserExistsAsync(user.UserId))
                return Conflict(
                    "A user with this UserId already exists.");

            user.CreatedAt = DateTime.UtcNow;
            user.UpdatedAt = DateTime.UtcNow;

            await _userService.CreateUserAsync(user);

            return CreatedAtAction(
                nameof(GetProfile),
                new { id = user.UserId },
                user);
        }

        // PUT: api/users/profile/{id}
        [HttpPut("profile/{id}")]
        public async Task<IActionResult> UpdateProfile(
            string id,
            User updatedUser)
        {
            if (id != updatedUser.UserId)
                return BadRequest("UserId does not match the URL.");

            var existingUser = await _userService.GetUserAsync(id);

            if (existingUser == null)
                return NotFound();

            updatedUser.CreatedAt = existingUser.CreatedAt;
            updatedUser.UpdatedAt = DateTime.UtcNow;

            await _userService.UpdateUserAsync(updatedUser);

            return NoContent();
        }
    }
}
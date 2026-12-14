using FirebaseAdmin.Auth;
using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/auth")]
    public class AuthController : ControllerBase
    {
        private readonly UserFirestoreService _userService;

        public AuthController(UserFirestoreService userService)
        {
            _userService = userService;
        }

        [HttpPost("register")]
        public async Task<IActionResult> Register(
            [FromBody] RegisterRequest request)
        {
            if (string.IsNullOrWhiteSpace(request.IdToken))
                return BadRequest("Firebase ID token is required.");

            if (string.IsNullOrWhiteSpace(request.StudentId))
                return BadRequest("StudentId is required.");

            try
            {
                var decodedToken =
                    await FirebaseAuth.DefaultInstance
                        .VerifyIdTokenAsync(request.IdToken);

                var firebaseUser =
                    await FirebaseAuth.DefaultInstance
                        .GetUserAsync(decodedToken.Uid);

                var existingUser =
                    await _userService.GetUserAsync(decodedToken.Uid);

                if (existingUser != null)
                    return Conflict("User already exists.");

                var user = new User
                {
                    UserId = decodedToken.Uid,
                    FullName = firebaseUser.DisplayName ?? "",
                    StudentId = request.StudentId,
                    Email = firebaseUser.Email ?? "",
                    ProfileImageUrl = firebaseUser.PhotoUrl,
                    SsoProvider = "Google",
                    SsoProviderId = decodedToken.Uid,
                    CreatedAt = DateTime.UtcNow,
                    UpdatedAt = DateTime.UtcNow
                };

                await _userService.CreateUserAsync(user);

                return Created(
                    $"/api/users/profile/{user.UserId}",
                    user);
            }
            catch (FirebaseAuthException)
            {
                return Unauthorized("Invalid Firebase ID token.");
            }
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login(
            [FromBody] LoginRequest request)
        {
            if (string.IsNullOrWhiteSpace(request.IdToken))
                return BadRequest("Firebase ID token is required.");

            try
            {
                var decodedToken =
                    await FirebaseAuth.DefaultInstance
                        .VerifyIdTokenAsync(request.IdToken);

                var user =
                    await _userService.GetUserAsync(decodedToken.Uid);

                if (user == null)
                {
                    return NotFound(
                        "User profile does not exist. Register first.");
                }

                return Ok(new
                {
                    message = "Login successful.",
                    userId = user.UserId,
                    email = user.Email
                });
            }
            catch (FirebaseAuthException)
            {
                return Unauthorized("Invalid Firebase ID token.");
            }
        }

        [HttpPost("logout")]
        public IActionResult Logout()
        {
            return Ok(new
            {
                message = "Logout is handled by Firebase on the client."
            });
        }
    }

    public class RegisterRequest
    {
        public string IdToken { get; set; } = string.Empty;
        public string StudentId { get; set; } = string.Empty;
    }

    public class LoginRequest
    {
        public string IdToken { get; set; } = string.Empty;
    }
}
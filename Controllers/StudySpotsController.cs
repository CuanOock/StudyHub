using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/spots")]
    public class StudySpotsController : ControllerBase
    {
        private readonly StudySpotFirestoreService _spotService;

        public StudySpotsController(
            StudySpotFirestoreService spotService)
        {
            _spotService = spotService;
        }

        // GET: api/spots
        [HttpGet]
        public async Task<ActionResult<IEnumerable<StudySpot>>> GetSpots()
        {
            var spots = await _spotService.GetSpotsAsync();

            return Ok(spots);
        }

        // GET: api/spots/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<StudySpot>> GetSpot(string id)
        {
            var spot = await _spotService.GetSpotAsync(id);

            if (spot == null)
                return NotFound();

            return Ok(spot);
        }

        // GET: api/spots/search?query=library
        [HttpGet("search")]
        public async Task<ActionResult<IEnumerable<StudySpot>>> SearchSpots(
            [FromQuery] string query)
        {
            if (string.IsNullOrWhiteSpace(query))
                return BadRequest("Search query is required.");

            var spots = await _spotService.SearchSpotsAsync(query);

            return Ok(spots);
        }

        // GET: api/spots/nearby?latitude=-26.2041&longitude=28.0473
        [HttpGet("nearby")]
        public async Task<ActionResult<IEnumerable<StudySpot>>> GetNearbySpots(
            [FromQuery] double latitude,
            [FromQuery] double longitude)
        {
            var spots = await _spotService.GetNearbySpotsAsync(
                latitude,
                longitude);

            return Ok(spots);
        }

        // POST: api/spots
        [HttpPost]
        public async Task<ActionResult<StudySpot>> CreateSpot(
            StudySpot spot)
        {
            if (string.IsNullOrWhiteSpace(spot.StudySpotId))
                return BadRequest("StudySpotId is required.");

            if (await _spotService.SpotExistsAsync(spot.StudySpotId))
                return Conflict(
                    "A study spot with this StudySpotId already exists.");

            await _spotService.CreateSpotAsync(spot);

            return CreatedAtAction(
                nameof(GetSpot),
                new { id = spot.StudySpotId },
                spot);
        }

        // PUT: api/spots/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateSpot(
            string id,
            StudySpot updatedSpot)
        {
            if (id != updatedSpot.StudySpotId)
                return BadRequest(
                    "StudySpotId does not match the URL.");

            var existingSpot =
                await _spotService.GetSpotAsync(id);

            if (existingSpot == null)
                return NotFound();

            await _spotService.UpdateSpotAsync(updatedSpot);

            return NoContent();
        }

        // DELETE: api/spots/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteSpot(string id)
        {
            var existingSpot =
                await _spotService.GetSpotAsync(id);

            if (existingSpot == null)
                return NotFound();

            await _spotService.DeleteSpotAsync(id);

            return NoContent();
        }
    }
}
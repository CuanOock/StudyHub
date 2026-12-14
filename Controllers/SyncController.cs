using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/sync")]
    public class SyncController : ControllerBase
    {
        private readonly SyncMetadataFirestoreService _syncService;

        public SyncController(
            SyncMetadataFirestoreService syncService)
        {
            _syncService = syncService;
        }

        // GET: api/sync/status
        [HttpGet("status")]
        public async Task<ActionResult<IEnumerable<SyncMetadata>>> GetSyncStatus()
        {
            var metadata = await _syncService.GetSyncStatusAsync();

            return Ok(metadata);
        }

        // GET: api/sync/{localId}
        [HttpGet("{localId}")]
        public async Task<ActionResult<SyncMetadata>> GetSyncMetadata(
            string localId)
        {
            var metadata =
                await _syncService.GetSyncMetadataAsync(localId);

            if (metadata == null)
                return NotFound();

            return Ok(metadata);
        }

        // POST: api/sync
        [HttpPost]
        public async Task<ActionResult<SyncMetadata>> CreateSyncMetadata(
            SyncMetadata metadata)
        {
            if (string.IsNullOrWhiteSpace(metadata.LocalId))
                return BadRequest("LocalId is required.");

            if (await _syncService.SyncMetadataExistsAsync(metadata.LocalId))
            {
                return Conflict(
                    "Sync metadata with this LocalId already exists.");
            }

            metadata.UpdatedAt = DateTime.UtcNow;

            await _syncService.CreateSyncMetadataAsync(metadata);

            return CreatedAtAction(
                nameof(GetSyncMetadata),
                new { localId = metadata.LocalId },
                metadata);
        }

        // PUT: api/sync/{localId}
        [HttpPut("{localId}")]
        public async Task<IActionResult> UpdateSyncMetadata(
            string localId,
            SyncMetadata updatedMetadata)
        {
            if (localId != updatedMetadata.LocalId)
                return BadRequest("LocalId does not match the URL.");

            var existingMetadata =
                await _syncService.GetSyncMetadataAsync(localId);

            if (existingMetadata == null)
                return NotFound();

            updatedMetadata.UpdatedAt = DateTime.UtcNow;

            await _syncService.UpdateSyncMetadataAsync(updatedMetadata);

            return NoContent();
        }
    }
}
using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/devices")]
    public class DevicesController : ControllerBase
    {
        private readonly DeviceFirestoreService _deviceService;

        public DevicesController(DeviceFirestoreService deviceService)
        {
            _deviceService = deviceService;
        }

        // GET: api/devices
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Device>>> GetDevices()
        {
            var devices = await _deviceService.GetDevicesAsync();

            return Ok(devices);
        }

        // GET: api/devices/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<Device>> GetDevice(string id)
        {
            var device = await _deviceService.GetDeviceAsync(id);

            if (device == null)
                return NotFound();

            return Ok(device);
        }

        // POST: api/devices
        [HttpPost]
        public async Task<ActionResult<Device>> RegisterDevice(Device device)
        {
            if (string.IsNullOrWhiteSpace(device.DeviceId))
                return BadRequest("DeviceId is required.");

            device.RegisteredAt = DateTime.UtcNow;

            await _deviceService.RegisterDeviceAsync(device);

            return CreatedAtAction(
                nameof(GetDevice),
                new { id = device.DeviceId },
                device);
        }

        // DELETE: api/devices/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteDevice(string id)
        {
            var existingDevice =
                await _deviceService.GetDeviceAsync(id);

            if (existingDevice == null)
                return NotFound();

            await _deviceService.DeleteDeviceAsync(id);

            return NoContent();
        }
    }
}
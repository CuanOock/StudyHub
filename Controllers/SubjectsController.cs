using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/subjects")]
    public class SubjectsController : ControllerBase
    {
        private readonly SubjectFirestoreService _subjectService;

        public SubjectsController(SubjectFirestoreService subjectService)
        {
            _subjectService = subjectService;
        }

        // GET: api/subjects
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Subject>>> GetSubjects()
        {
            var subjects = await _subjectService.GetSubjectsAsync();

            return Ok(subjects);
        }

        // GET: api/subjects/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<Subject>> GetSubject(string id)
        {
            var subject = await _subjectService.GetSubjectAsync(id);

            if (subject == null)
                return NotFound();

            return Ok(subject);
        }

        // POST: api/subjects
        [HttpPost]
        public async Task<ActionResult<Subject>> CreateSubject(
            Subject subject)
        {
            if (string.IsNullOrWhiteSpace(subject.SubjectId))
                return BadRequest("SubjectId is required.");

            if (await _subjectService.SubjectExistsAsync(subject.SubjectId))
                return Conflict("A subject with this SubjectId already exists.");

            await _subjectService.CreateSubjectAsync(subject);

            return CreatedAtAction(
                nameof(GetSubject),
                new { id = subject.SubjectId },
                subject);
        }

        // PUT: api/subjects/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateSubject(
            string id,
            Subject updatedSubject)
        {
            if (id != updatedSubject.SubjectId)
                return BadRequest("SubjectId does not match the URL.");

            var existingSubject =
                await _subjectService.GetSubjectAsync(id);

            if (existingSubject == null)
                return NotFound();

            await _subjectService.UpdateSubjectAsync(updatedSubject);

            return NoContent();
        }

        // DELETE: api/subjects/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteSubject(string id)
        {
            var existingSubject =
                await _subjectService.GetSubjectAsync(id);

            if (existingSubject == null)
                return NotFound();

            await _subjectService.DeleteSubjectAsync(id);

            return NoContent();
        }
    }
}
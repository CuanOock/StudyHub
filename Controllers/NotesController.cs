using Microsoft.AspNetCore.Mvc;
using StudyHubAPI.Firebase;
using StudyHubAPI.Models;

namespace StudyHubAPI.Controllers
{
    [ApiController]
    [Route("api/notes")]
    public class NotesController : ControllerBase
    {
        private readonly NoteFirestoreService _noteService;

        public NotesController(NoteFirestoreService noteService)
        {
            _noteService = noteService;
        }

        // GET: api/notes
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Note>>> GetNotes()
        {
            var notes = await _noteService.GetNotesAsync();

            return Ok(notes);
        }

        // GET: api/notes/{id}
        [HttpGet("{id}")]
        public async Task<ActionResult<Note>> GetNote(string id)
        {
            var note = await _noteService.GetNoteAsync(id);

            if (note == null)
                return NotFound();

            return Ok(note);
        }

        // POST: api/notes
        [HttpPost]
        public async Task<ActionResult<Note>> CreateNote(Note note)
        {
            if (string.IsNullOrWhiteSpace(note.NoteId))
                return BadRequest("NoteId is required.");

            if (await _noteService.NoteExistsAsync(note.NoteId))
                return Conflict("A note with this NoteId already exists.");

            note.CreatedAt = DateTime.UtcNow;
            note.UpdatedAt = DateTime.UtcNow;

            await _noteService.CreateNoteAsync(note);

            return CreatedAtAction(
                nameof(GetNote),
                new { id = note.NoteId },
                note);
        }

        // PUT: api/notes/{id}
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateNote(
            string id,
            Note updatedNote)
        {
            if (id != updatedNote.NoteId)
                return BadRequest("NoteId does not match the URL.");

            var existingNote = await _noteService.GetNoteAsync(id);

            if (existingNote == null)
                return NotFound();

            updatedNote.CreatedAt = existingNote.CreatedAt;
            updatedNote.UpdatedAt = DateTime.UtcNow;

            await _noteService.UpdateNoteAsync(updatedNote);

            return NoContent();
        }

        // DELETE: api/notes/{id}
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteNote(string id)
        {
            var existingNote = await _noteService.GetNoteAsync(id);

            if (existingNote == null)
                return NotFound();

            await _noteService.DeleteNoteAsync(id);

            return NoContent();
        }
    }
}
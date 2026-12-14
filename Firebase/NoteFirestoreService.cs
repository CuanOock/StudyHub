using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class NoteFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _notes;

        public NoteFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _notes = _firestore.Collection("notes");
        }

        public async System.Threading.Tasks.Task<List<Note>> GetNotesAsync()
        {
            QuerySnapshot snapshot = await _notes
                .OrderByDescending("UpdatedAt")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<Note>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<Note?> GetNoteAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _notes.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<Note>();
        }

        public async System.Threading.Tasks.Task<bool> NoteExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _notes.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateNoteAsync(Note note)
        {
            await _notes
                .Document(note.NoteId)
                .CreateAsync(note);
        }

        public async System.Threading.Tasks.Task UpdateNoteAsync(Note note)
        {
            await _notes
                .Document(note.NoteId)
                .SetAsync(note);
        }

        public async System.Threading.Tasks.Task DeleteNoteAsync(string id)
        {
            await _notes
                .Document(id)
                .DeleteAsync();
        }
    }
}
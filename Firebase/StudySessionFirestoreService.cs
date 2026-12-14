using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class StudySessionFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _sessions;

        public StudySessionFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _sessions = _firestore.Collection("studySessions");
        }

        public async System.Threading.Tasks.Task<List<StudySession>> GetSessionsAsync()
        {
            QuerySnapshot snapshot = await _sessions
                .OrderByDescending("StartTime")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudySession>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<StudySession?> GetSessionAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _sessions.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<StudySession>();
        }

        public async System.Threading.Tasks.Task<bool> SessionExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _sessions.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateSessionAsync(StudySession session)
        {
            await _sessions
                .Document(session.SessionId)
                .CreateAsync(session);
        }

        public async System.Threading.Tasks.Task UpdateSessionAsync(StudySession session)
        {
            await _sessions
                .Document(session.SessionId)
                .SetAsync(session);
        }

        public async System.Threading.Tasks.Task DeleteSessionAsync(string id)
        {
            await _sessions
                .Document(id)
                .DeleteAsync();
        }

        public async System.Threading.Tasks.Task<List<StudySession>> GetAllSessionsAsync()
        {
            QuerySnapshot snapshot =
                await _sessions.GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudySession>())
                .ToList();
        }
    }
}
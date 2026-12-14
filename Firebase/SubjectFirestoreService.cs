using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class SubjectFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _subjects;

        public SubjectFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _subjects = _firestore.Collection("subjects");
        }

        public async System.Threading.Tasks.Task<List<Subject>> GetSubjectsAsync()
        {
            QuerySnapshot snapshot = await _subjects
                .OrderBy("SubjectCode")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<Subject>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<Subject?> GetSubjectAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _subjects.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<Subject>();
        }

        public async System.Threading.Tasks.Task<bool> SubjectExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _subjects.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateSubjectAsync(Subject subject)
        {
            await _subjects
                .Document(subject.SubjectId)
                .CreateAsync(subject);
        }

        public async System.Threading.Tasks.Task UpdateSubjectAsync(Subject subject)
        {
            await _subjects
                .Document(subject.SubjectId)
                .SetAsync(subject);
        }

        public async System.Threading.Tasks.Task DeleteSubjectAsync(string id)
        {
            await _subjects
                .Document(id)
                .DeleteAsync();
        }
    }
}
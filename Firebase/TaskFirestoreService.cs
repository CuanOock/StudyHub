using Google.Cloud.Firestore;
using StudyTask = StudyHubAPI.Models.Task;

namespace StudyHubAPI.Firebase
{
    public class TaskFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _tasks;

        public TaskFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _tasks = _firestore.Collection("tasks");
        }

        public async System.Threading.Tasks.Task<List<StudyTask>> GetTasksAsync()
        {
            QuerySnapshot snapshot = await _tasks
                .OrderBy("DueDate")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudyTask>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<StudyTask?> GetTaskAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _tasks.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<StudyTask>();
        }

        public async System.Threading.Tasks.Task<bool> TaskExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _tasks.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateTaskAsync(StudyTask task)
        {
            await _tasks
                .Document(task.TaskId)
                .CreateAsync(task);
        }

        public async System.Threading.Tasks.Task UpdateTaskAsync(StudyTask task)
        {
            await _tasks
                .Document(task.TaskId)
                .SetAsync(task);
        }

        public async System.Threading.Tasks.Task DeleteTaskAsync(string id)
        {
            await _tasks
                .Document(id)
                .DeleteAsync();
        }
    }
}
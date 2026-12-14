using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Task
    {
        [FirestoreProperty]
        public string TaskId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Title { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? Notes { get; set; }

        [FirestoreProperty]
        public DateTime? DueDate { get; set; }

        [FirestoreProperty]
        public TaskPriority? Priority { get; set; }

        [FirestoreProperty]
        public TaskCategory? Category { get; set; }

        [FirestoreProperty]
        public bool Completed { get; set; }

        [FirestoreProperty]
        public string? SubjectId { get; set; }
    }

    public enum TaskPriority
    {
        Urgent,
        DueSoon,
        Normal
    }

    public enum TaskCategory
    {
        Personal,
        Group,
        Academic
    }
}
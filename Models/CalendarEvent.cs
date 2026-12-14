using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class CalendarEvent
    {
        [FirestoreProperty]
        public string EventId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? SubjectId { get; set; }

        [FirestoreProperty]
        public EventType Type { get; set; }

        [FirestoreProperty]
        public string Title { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? Description { get; set; }

        [FirestoreProperty]
        public DateTime Date { get; set; }

        [FirestoreProperty]
        public EventStatus Status { get; set; }

        [FirestoreProperty]
        public DateTime CreatedAt { get; set; }

        [FirestoreProperty]
        public DateTime UpdatedAt { get; set; }
    }

    public enum EventType
    {
        Assignment,
        Exam,
        Class,
        TaskActivity
    }

    public enum EventStatus
    {
        Pending,
        Completed,
        Submitted,
        Missed
    }
}
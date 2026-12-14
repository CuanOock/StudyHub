using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Notification
    {
        [FirestoreProperty]
        public string NotificationId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Title { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Message { get; set; } = string.Empty;

        [FirestoreProperty]
        public NotificationType Type { get; set; }

        [FirestoreProperty]
        public bool IsRead { get; set; }

        [FirestoreProperty]
        public DateTime CreatedAt { get; set; }
    }

    public enum NotificationType
    {
        General,
        Assignment,
        Exam,
        Reminder
    }
}
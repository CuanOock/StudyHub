using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class StudySession
    {
        [FirestoreProperty]
        public string SessionId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public DateTime StartTime { get; set; }

        [FirestoreProperty]
        public DateTime EndTime { get; set; }

        [FirestoreProperty]
        public int DurationMinutes { get; set; }

        [FirestoreProperty]
        public string? SubjectId { get; set; }
    }
}
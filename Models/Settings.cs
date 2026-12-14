using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Settings
    {
        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Language { get; set; } = string.Empty;

        [FirestoreProperty]
        public bool NotificationsEnabled { get; set; }

        [FirestoreProperty]
        public string? Theme { get; set; }
    }
}
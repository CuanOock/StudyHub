using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Badge
    {
        [FirestoreProperty]
        public string BadgeId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Name { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? Description { get; set; }

        [FirestoreProperty]
        public string? IconUrl { get; set; }

        [FirestoreProperty]
        public bool IsEarned { get; set; }

        [FirestoreProperty]
        public DateTime? EarnedAt { get; set; }

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;
    }
}
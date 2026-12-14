using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class SyncMetadata
    {
        [FirestoreProperty]
        public string LocalId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? ServerId { get; set; }

        [FirestoreProperty]
        public SyncStatus SyncStatus { get; set; }

        [FirestoreProperty]
        public DateTime? LastSyncedAt { get; set; }

        [FirestoreProperty]
        public DateTime UpdatedAt { get; set; }

        [FirestoreProperty]
        public bool IsDeleted { get; set; }
    }

    public enum SyncStatus
    {
        Pending,
        Synced,
        Failed
    }
}
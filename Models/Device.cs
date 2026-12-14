using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Device
    {
        [FirestoreProperty]
        public string DeviceId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string PushToken { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Platform { get; set; } = string.Empty;

        [FirestoreProperty]
        public DateTime RegisteredAt { get; set; }
    }
}
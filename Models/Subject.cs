using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class Subject
    {
        [FirestoreProperty]
        public string SubjectId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string UserId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string SubjectCode { get; set; } = string.Empty;

        [FirestoreProperty]
        public string SubjectName { get; set; } = string.Empty;
    }
}
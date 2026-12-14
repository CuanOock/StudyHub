using Google.Cloud.Firestore;

namespace StudyHubAPI.Models
{
    [FirestoreData]
    public class StudySpot
    {
        [FirestoreProperty]
        public string StudySpotId { get; set; } = string.Empty;

        [FirestoreProperty]
        public string Name { get; set; } = string.Empty;

        [FirestoreProperty]
        public string? Address { get; set; }

        [FirestoreProperty]
        public double? Latitude { get; set; }

        [FirestoreProperty]
        public double? Longitude { get; set; }

        [FirestoreProperty]
        public bool? IsFavourite { get; set; }
    }
}
using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class StudySpotFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _spots;

        public StudySpotFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _spots = _firestore.Collection("studySpots");
        }

        public async System.Threading.Tasks.Task<List<StudySpot>> GetSpotsAsync()
        {
            QuerySnapshot snapshot = await _spots.GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudySpot>())
                .OrderByDescending(s => s.IsFavourite ?? false)
                .ThenBy(s => s.Name)
                .ToList();
        }

        public async System.Threading.Tasks.Task<StudySpot?> GetSpotAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _spots.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<StudySpot>();
        }

        public async System.Threading.Tasks.Task<List<StudySpot>> SearchSpotsAsync(
            string query)
        {
            QuerySnapshot snapshot = await _spots.GetSnapshotAsync();

            query = query.Trim();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudySpot>())
                .Where(s =>
                    s.Name.Contains(query, StringComparison.OrdinalIgnoreCase) ||
                    (s.Address != null &&
                     s.Address.Contains(query, StringComparison.OrdinalIgnoreCase)))
                .ToList();
        }

        public async System.Threading.Tasks.Task<List<StudySpot>> GetNearbySpotsAsync(
            double latitude,
            double longitude)
        {
            QuerySnapshot snapshot = await _spots.GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<StudySpot>())
                .Where(s => s.Latitude.HasValue && s.Longitude.HasValue)
                .Select(s => new
                {
                    Spot = s,
                    Distance = Math.Sqrt(
                        Math.Pow(s.Latitude!.Value - latitude, 2) +
                        Math.Pow(s.Longitude!.Value - longitude, 2))
                })
                .OrderBy(s => s.Distance)
                .Select(s => s.Spot)
                .Take(20)
                .ToList();
        }

        public async System.Threading.Tasks.Task<bool> SpotExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _spots.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateSpotAsync(
            StudySpot spot)
        {
            await _spots
                .Document(spot.StudySpotId)
                .CreateAsync(spot);
        }

        public async System.Threading.Tasks.Task UpdateSpotAsync(
            StudySpot spot)
        {
            await _spots
                .Document(spot.StudySpotId)
                .SetAsync(spot);
        }

        public async System.Threading.Tasks.Task DeleteSpotAsync(string id)
        {
            await _spots
                .Document(id)
                .DeleteAsync();
        }
    }
}
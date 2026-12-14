using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class BadgeFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _badges;

        public BadgeFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _badges = _firestore.Collection("badges");
        }

        public async System.Threading.Tasks.Task<List<Badge>> GetBadgesAsync()
        {
            QuerySnapshot snapshot = await _badges
                .OrderByDescending("IsEarned")
                .OrderBy("Name")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<Badge>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<Badge?> GetBadgeAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _badges.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<Badge>();
        }

        public async System.Threading.Tasks.Task<bool> BadgeExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _badges.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateBadgeAsync(Badge badge)
        {
            await _badges
                .Document(badge.BadgeId)
                .CreateAsync(badge);
        }

        public async System.Threading.Tasks.Task UpdateBadgeAsync(Badge badge)
        {
            await _badges
                .Document(badge.BadgeId)
                .SetAsync(badge);
        }

        public async System.Threading.Tasks.Task DeleteBadgeAsync(string id)
        {
            await _badges
                .Document(id)
                .DeleteAsync();
        }
    }
}
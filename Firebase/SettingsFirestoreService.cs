using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class SettingsFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _settings;

        public SettingsFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _settings = _firestore.Collection("settings");
        }

        public async System.Threading.Tasks.Task<Settings?> GetSettingsAsync(
            string userId)
        {
            DocumentSnapshot snapshot =
                await _settings.Document(userId).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<Settings>();
        }

        public async System.Threading.Tasks.Task CreateSettingsAsync(
            Settings settings)
        {
            await _settings
                .Document(settings.UserId)
                .CreateAsync(settings);
        }

        public async System.Threading.Tasks.Task UpdateSettingsAsync(
            Settings settings)
        {
            await _settings
                .Document(settings.UserId)
                .SetAsync(settings);
        }

        public async System.Threading.Tasks.Task DeleteSettingsAsync(
            string userId)
        {
            await _settings
                .Document(userId)
                .DeleteAsync();
        }
    }
}
using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class SyncMetadataFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _syncMetadata;

        public SyncMetadataFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _syncMetadata = _firestore.Collection("syncMetadata");
        }

        public async System.Threading.Tasks.Task<List<SyncMetadata>> GetSyncStatusAsync()
        {
            QuerySnapshot snapshot = await _syncMetadata
                .OrderByDescending("UpdatedAt")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<SyncMetadata>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<SyncMetadata?> GetSyncMetadataAsync(
            string localId)
        {
            DocumentSnapshot snapshot =
                await _syncMetadata.Document(localId).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<SyncMetadata>();
        }

        public async System.Threading.Tasks.Task<bool> SyncMetadataExistsAsync(
            string localId)
        {
            DocumentSnapshot snapshot =
                await _syncMetadata.Document(localId).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateSyncMetadataAsync(
            SyncMetadata metadata)
        {
            await _syncMetadata
                .Document(metadata.LocalId)
                .CreateAsync(metadata);
        }

        public async System.Threading.Tasks.Task UpdateSyncMetadataAsync(
            SyncMetadata metadata)
        {
            await _syncMetadata
                .Document(metadata.LocalId)
                .SetAsync(metadata);
        }
    }
}
using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class DeviceFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _devices;

        public DeviceFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _devices = _firestore.Collection("devices");
        }

        public async System.Threading.Tasks.Task<List<Device>> GetDevicesAsync()
        {
            QuerySnapshot snapshot = await _devices
                .OrderByDescending("RegisteredAt")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<Device>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<Device?> GetDeviceAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _devices.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<Device>();
        }
        public async System.Threading.Tasks.Task<List<Device>> GetDevicesForUserAsync(
    string userId)
        {
            QuerySnapshot snapshot = await _devices
                .WhereEqualTo("UserId", userId)
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<Device>())
                .ToList();
        }
        public async System.Threading.Tasks.Task<bool> DeviceExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _devices.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task RegisterDeviceAsync(Device device)
        {
            await _devices
                .Document(device.DeviceId)
                .SetAsync(device);
        }

        public async System.Threading.Tasks.Task DeleteDeviceAsync(string id)
        {
            await _devices
                .Document(id)
                .DeleteAsync();
        }
    }
}
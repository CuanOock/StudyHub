using FirebaseAdmin.Messaging;
using Google.Cloud.Firestore;
// Explicitly map model types to eliminate the naming collision
using AppNotification = StudyHubAPI.Models.Notification;
using FcmNotification = FirebaseAdmin.Messaging.Notification;

namespace StudyHubAPI.Firebase
{
    public class NotificationFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _notifications;
        private readonly DeviceFirestoreService _deviceService;
        private readonly SettingsFirestoreService _settingsService;
        public NotificationFirestoreService(
      FirestoreDb firestore,
      DeviceFirestoreService deviceService,
      SettingsFirestoreService settingsService)
        {
            _firestore = firestore;
            _notifications = _firestore.Collection("notifications");
            _deviceService = deviceService;
            _settingsService = settingsService;
        }

        public async System.Threading.Tasks.Task<List<AppNotification>> GetNotificationsAsync()
        {
            QuerySnapshot snapshot = await _notifications
                .OrderByDescending("CreatedAt")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<AppNotification>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<AppNotification?> GetNotificationAsync(
            string id)
        {
            DocumentSnapshot snapshot =
                await _notifications.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<AppNotification>();
        }

        public async System.Threading.Tasks.Task<bool> NotificationExistsAsync(
            string id)
        {
            DocumentSnapshot snapshot =
                await _notifications.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateNotificationAsync(
            AppNotification notification)
        {
            await _notifications
                .Document(notification.NotificationId)
                .CreateAsync(notification);
        }

        public async System.Threading.Tasks.Task UpdateNotificationAsync(
            AppNotification notification)
        {
            await _notifications
                .Document(notification.NotificationId)
                .SetAsync(notification);
        }


        public async System.Threading.Tasks.Task DeleteNotificationAsync(
            string id)
        {
            await _notifications
                .Document(id)
                .DeleteAsync();
        }

        public async System.Threading.Tasks.Task PushNotificationToDeviceAsync(
            string fcmToken,
            string title,
            string body)
        {
            var message = new Message()
            {
                Token = fcmToken,
                Notification = new FcmNotification
                {
                    Title = title,
                    Body = body
                }
            };


            await FirebaseMessaging.DefaultInstance.SendAsync(message);
        }
        public async System.Threading.Tasks.Task SendPushToUserAsync(
    string userId,
    string title,
    string body)
        {
            var settings = await _settingsService.GetSettingsAsync(userId);
            if (settings != null && !settings.NotificationsEnabled)
                return;

            var devices = await _deviceService.GetDevicesForUserAsync(userId);

            foreach (var device in devices)
            {
                if (string.IsNullOrWhiteSpace(device.PushToken))
                    continue;

                await PushNotificationToDeviceAsync(
                    device.PushToken,
                    title,
                    body);
            }
        }
    }
}
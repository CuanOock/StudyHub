using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class EventFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _events;

        public EventFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _events = _firestore.Collection("events");
        }

        public async System.Threading.Tasks.Task<List<CalendarEvent>> GetEventsAsync()
        {
            QuerySnapshot snapshot = await _events
                .OrderBy("Date")
                .GetSnapshotAsync();

            return snapshot.Documents
                .Where(document => document.Exists)
                .Select(document => document.ConvertTo<CalendarEvent>())
                .ToList();
        }

        public async System.Threading.Tasks.Task<CalendarEvent?> GetEventAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _events.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<CalendarEvent>();
        }

        public async System.Threading.Tasks.Task<bool> EventExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _events.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateEventAsync(
    CalendarEvent calendarEvent)
        {
            calendarEvent.Date =
                DateTime.SpecifyKind(
                    calendarEvent.Date,
                    DateTimeKind.Utc);

            calendarEvent.CreatedAt =
                DateTime.SpecifyKind(
                    calendarEvent.CreatedAt,
                    DateTimeKind.Utc);

            calendarEvent.UpdatedAt =
                DateTime.SpecifyKind(
                    calendarEvent.UpdatedAt,
                    DateTimeKind.Utc);

            await _events
                .Document(calendarEvent.EventId)
                .CreateAsync(calendarEvent);
        }

        public async System.Threading.Tasks.Task UpdateEventAsync(
    CalendarEvent calendarEvent)
        {
            calendarEvent.Date =
                DateTime.SpecifyKind(
                    calendarEvent.Date,
                    DateTimeKind.Utc);

            calendarEvent.CreatedAt =
                DateTime.SpecifyKind(
                    calendarEvent.CreatedAt,
                    DateTimeKind.Utc);

            calendarEvent.UpdatedAt = DateTime.UtcNow;

            await _events
                .Document(calendarEvent.EventId)
                .SetAsync(calendarEvent);
        }

        public async System.Threading.Tasks.Task DeleteEventAsync(string id)
        {
            await _events
                .Document(id)
                .DeleteAsync();
        }
    }
}
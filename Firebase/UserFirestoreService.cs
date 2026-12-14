using Google.Cloud.Firestore;
using StudyHubAPI.Models;

namespace StudyHubAPI.Firebase
{
    public class UserFirestoreService
    {
        private readonly FirestoreDb _firestore;
        private readonly CollectionReference _users;

        public UserFirestoreService(FirestoreDb firestore)
        {
            _firestore = firestore;
            _users = _firestore.Collection("users");
        }

        public async System.Threading.Tasks.Task<User?> GetUserAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _users.Document(id).GetSnapshotAsync();

            if (!snapshot.Exists)
                return null;

            return snapshot.ConvertTo<User>();
        }

        public async System.Threading.Tasks.Task<bool> UserExistsAsync(string id)
        {
            DocumentSnapshot snapshot =
                await _users.Document(id).GetSnapshotAsync();

            return snapshot.Exists;
        }

        public async System.Threading.Tasks.Task CreateUserAsync(User user)
        {
            await _users
                .Document(user.UserId)
                .CreateAsync(user);
        }

        public async System.Threading.Tasks.Task UpdateUserAsync(User user)
        {
            await _users
                .Document(user.UserId)
                .SetAsync(user);
        }
    }
}
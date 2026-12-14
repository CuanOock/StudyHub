using FirebaseAdmin;
using Google.Apis.Auth.OAuth2;
using Google.Cloud.Firestore;
using StudyHubAPI.Firebase;

namespace StudyHubAPI
{
    public class Program
    {
        public static void Main(string[] args)
        {
            var builder = WebApplication.CreateBuilder(args);

            // Firebase service account credentials
            GoogleCredential credential;

            var firebaseJson = Environment.GetEnvironmentVariable("FIREBASE_SERVICE_ACCOUNT_JSON");

            Console.WriteLine(
                $"Firebase environment variable detected: {!string.IsNullOrWhiteSpace(firebaseJson)}");

            if (!string.IsNullOrWhiteSpace(firebaseJson))
            {
                // Production: load credentials from environment variable (Render)
                credential = GoogleCredential.FromJson(firebaseJson);
            }
            else
            {
                // Development: load credentials from local JSON file
                var serviceAccountPath = Path.Combine(
                    builder.Environment.ContentRootPath,
                    "Firebase",
                    "service-account.json");

                if (!File.Exists(serviceAccountPath))
                {
                    throw new FileNotFoundException(
                        "Firebase service account credentials were not found.");
                }

                credential = GoogleCredential.FromFile(serviceAccountPath);
            }

            // Firebase Admin SDK
            FirebaseApp.Create(new AppOptions
            {
                Credential = credential
            });

            // Firestore
            var firestoreDb = new FirestoreDbBuilder
            {
                ProjectId = "studyhub-f4294",
                Credential = credential
            }.Build();

            builder.Services.AddSingleton(firestoreDb);
            builder.Services.AddScoped<TaskFirestoreService>();
            builder.Services.AddScoped<SubjectFirestoreService>();
            builder.Services.AddScoped<EventFirestoreService>();
            builder.Services.AddScoped<NoteFirestoreService>();
            builder.Services.AddScoped<StudySessionFirestoreService>();
            builder.Services.AddScoped<StudySpotFirestoreService>();
            builder.Services.AddScoped<BadgeFirestoreService>();
            builder.Services.AddScoped<NotificationFirestoreService>();
            builder.Services.AddScoped<UserFirestoreService>();
            builder.Services.AddScoped<SettingsFirestoreService>();
            builder.Services.AddScoped<DeviceFirestoreService>();
            builder.Services.AddScoped<SyncMetadataFirestoreService>();
            builder.Services.AddControllers()

                .AddJsonOptions(options =>
                {
                    options.JsonSerializerOptions.Converters.Add(
                        new System.Text.Json.Serialization.JsonStringEnumConverter());
                });

            builder.Services.AddAuthorization();

            builder.Services.AddOpenApi();

            var app = builder.Build();

            if (app.Environment.IsDevelopment())
            {
                app.MapOpenApi();
            }

            //app.UseHttpsRedirection();
            app.UseAuthorization();

            app.MapControllers();

            app.Run();
        }
    }
}
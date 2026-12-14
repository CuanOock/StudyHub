# StudyHub API

The **StudyHub API** is the backend service for the StudyHub student productivity application. It provides RESTful endpoints for managing student profiles, tasks, subjects, notes, study sessions, calendar events, study locations, notifications, devices, badges and synchronisation metadata.

Built with **ASP.NET Core 10**, the API uses **Google Cloud Firestore** for cloud-based data persistence and the **Firebase Admin SDK** for Firebase authentication-token verification and Firebase Cloud Messaging (FCM) push notifications.

The API is designed to work alongside the StudyHub Android application, providing a central backend for application data and notification services.

---

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Firestore Collections](#firestore-collections)
- [API Endpoints](#api-endpoints)
- [Firebase Configuration](#firebase-configuration)
- [Local Development Setup](#local-development-setup)
- [Running with Docker](#running-with-docker)
- [Deployment](#deployment)
- [Error Handling](#error-handling)
- [Security Considerations](#security-considerations)

---

## Features

### Student and Account Management
- Firebase ID-token verification during registration and login.
- Student profile creation and retrieval.
- Profile updates and account information management.
- Google sign-in provider information stored with user profiles.

### Academic Management
- Create, retrieve, update and delete academic tasks.
- Organise subjects and associate tasks with subjects.
- Create and manage study notes.
- Track study sessions and their durations.
- Retrieve study-session statistics, including total sessions and total study minutes.

### Calendar and Timeline
- Manage calendar events, including assignments, examinations, classes and task activities.
- Track event status and scheduled dates.
- Store creation and update timestamps.
- Trigger push notifications when calendar events are created.

### Study Location Discovery
- Retrieve available study locations.
- Search study spots by name or address.
- Find nearby study spots using supplied coordinates.
- Prioritise favourite locations when listing study spots.

### Notifications and Devices
- Store and manage notification records.
- Mark notifications as read.
- Register devices and store Firebase Cloud Messaging tokens.
- Send push notifications to a user's registered devices.
- Respect the user's notification preference.

### Badges and Achievements
- Manage student badges and achievement records.
- Track whether badges have been earned.
- Record the date a badge was earned.

### Synchronisation Metadata
- Store local and server record identifiers.
- Track synchronisation status.
- Record last-synchronised and updated timestamps.
- Track deletion state through metadata.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| C# | Backend programming language |
| ASP.NET Core 10 | REST API framework |
| .NET 10 | Application runtime |
| Google Cloud Firestore | NoSQL document database |
| Firebase Admin SDK 3.7.0 | Firebase administration and authentication-token verification |
| Google.Cloud.Firestore 4.4.0 | Firestore database integration |
| Firebase Cloud Messaging | Push notification delivery |
| Microsoft.AspNetCore.OpenApi 10.0.11 | OpenAPI document generation |
| Docker | Containerisation |
| Render | API hosting and deployment |

---

## Architecture

The API follows a controller-and-service architecture.

```text
                 StudyHub Android Application
                            |
                            |
                       HTTP Requests
                            |
                            v
                  ASP.NET Core Web API
                            |
                            v
                       Controllers
                            |
                            v
                   Firestore Services
                            |
                            v
                   Google Cloud Firestore
```

Firebase services provide additional functionality:

```text
                 Firebase Admin SDK
                         |
             +-----------+-----------+
             |                       |
             v                       v
      Firebase Auth             Firebase Cloud
      Token Verification        Messaging (FCM)
             |                       |
             v                       v
      Account Login and        Registered Android
      Registration             Devices
```

### Controllers

Controllers define the API's HTTP routes, handle incoming requests, perform request validation and return HTTP responses.

### Firestore Services

Each Firestore service is responsible for communicating with its corresponding Firestore collection.

This separates database operations from HTTP request handling and keeps the controllers focused on API functionality.

### Dependency Injection

Firestore services are registered through ASP.NET Core dependency injection.

- `FirestoreDb` is registered as a singleton.
- Firestore service classes are registered as scoped services.

---

## Project Structure

```text
StudyHubAPI/
Γöé
Γö£ΓöÇΓöÇ Controllers/
Γöé   Γö£ΓöÇΓöÇ AuthController.cs
Γöé   Γö£ΓöÇΓöÇ BadgesController.cs
Γöé   Γö£ΓöÇΓöÇ DevicesController.cs
Γöé   Γö£ΓöÇΓöÇ EventsController.cs
Γöé   Γö£ΓöÇΓöÇ NotesController.cs
Γöé   Γö£ΓöÇΓöÇ NotificationsController.cs
Γöé   Γö£ΓöÇΓöÇ SettingsController.cs
Γöé   Γö£ΓöÇΓöÇ StudySessionsController.cs
Γöé   Γö£ΓöÇΓöÇ StudySpotsController.cs
Γöé   Γö£ΓöÇΓöÇ SubjectsController.cs
Γöé   Γö£ΓöÇΓöÇ SyncController.cs
Γöé   Γö£ΓöÇΓöÇ TasksController.cs
Γöé   ΓööΓöÇΓöÇ UsersController.cs
Γöé
Γö£ΓöÇΓöÇ Firebase/
Γöé   Γö£ΓöÇΓöÇ BadgeFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ DeviceFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ EventFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ NoteFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ NotificationFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ SettingsFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ StudySessionFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ StudySpotFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ SubjectFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ SyncMetadataFirestoreService.cs
Γöé   Γö£ΓöÇΓöÇ TaskFirestoreService.cs
Γöé   ΓööΓöÇΓöÇ UserFirestoreService.cs
Γöé
Γö£ΓöÇΓöÇ Models/
Γöé   Γö£ΓöÇΓöÇ Badge.cs
Γöé   Γö£ΓöÇΓöÇ CalendarEvent.cs
Γöé   Γö£ΓöÇΓöÇ Device.cs
Γöé   Γö£ΓöÇΓöÇ Note.cs
Γöé   Γö£ΓöÇΓöÇ Notification.cs
Γöé   Γö£ΓöÇΓöÇ Settings.cs
Γöé   Γö£ΓöÇΓöÇ StudySession.cs
Γöé   Γö£ΓöÇΓöÇ StudySpot.cs
Γöé   Γö£ΓöÇΓöÇ Subject.cs
Γöé   Γö£ΓöÇΓöÇ SyncMetadata.cs
Γöé   Γö£ΓöÇΓöÇ Task.cs
Γöé   ΓööΓöÇΓöÇ User.cs
Γöé
Γö£ΓöÇΓöÇ Properties/
Γöé   ΓööΓöÇΓöÇ launchSettings.json
Γöé
Γö£ΓöÇΓöÇ Program.cs
Γö£ΓöÇΓöÇ StudyHubAPI.csproj
Γö£ΓöÇΓöÇ Dockerfile
Γö£ΓöÇΓöÇ .dockerignore
ΓööΓöÇΓöÇ .gitignore
```

### Folder Responsibilities

| Folder | Responsibility |
|---|---|
| `Controllers/` | HTTP endpoints and request handling |
| `Firebase/` | Firestore persistence and Firebase notification services |
| `Models/` | Data models mapped to Firestore documents |
| `Properties/` | Local development launch profiles |

---

## Firestore Collections

The API uses Google Cloud Firestore as its primary database.

Each model is decorated with Firestore mapping attributes, allowing model properties to map to Firestore document fields.

| Collection | Model | Description |
|---|---|---|
| `users` | User | Student profiles and account information |
| `tasks` | Task | Student tasks and academic activities |
| `subjects` | Subject | Academic subject information |
| `notes` | Note | Student study notes |
| `studySessions` | StudySession | Recorded study sessions |
| `events` | CalendarEvent | Calendar and timeline events |
| `studySpots` | StudySpot | Study location information |
| `devices` | Device | Registered devices and FCM tokens |
| `notifications` | Notification | Stored notification records |
| `settings` | Settings | User application preferences |
| `badges` | Badge | Student achievements |
| `syncMetadata` | SyncMetadata | Local-to-server synchronisation metadata |

### Document Identification

Documents use application-generated identifiers as their Firestore document IDs.

For example:

```text
tasks/
    task-001

users/
    firebase-user-uid

studySessions/
    session-001
```

This allows the services to retrieve, update and delete records using their corresponding identifiers.

### Firestore Operations

The persistence services use asynchronous Firestore operations:

- `GetSnapshotAsync()` for retrieving documents and collections.
- `CreateAsync()` for creating documents without replacing an existing document.
- `SetAsync()` for writing or replacing document data.
- `DeleteAsync()` for removing documents.

---

## API Endpoints

All endpoints are organised under the `/api` route prefix.

The API exposes 61 endpoints across 13 controllers.

### Authentication

Base route: `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a student using a Firebase ID token |
| POST | `/api/auth/login` | Verify a Firebase ID token and retrieve the user profile |
| POST | `/api/auth/logout` | Return a logout response; Firebase logout is handled by the client |

### Users

Base route: `/api/users`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/profile/{id}` | Retrieve a student profile |
| POST | `/api/users/profile` | Create a student profile |
| PUT | `/api/users/profile/{id}` | Update a student profile |

### Tasks

Base route: `/api/tasks`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks` | Retrieve tasks |
| GET | `/api/tasks/{id}` | Retrieve a task by ID |
| POST | `/api/tasks` | Create a task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |

### Subjects

Base route: `/api/subjects`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/subjects` | Retrieve subjects |
| GET | `/api/subjects/{id}` | Retrieve a subject |
| POST | `/api/subjects` | Create a subject |
| PUT | `/api/subjects/{id}` | Update a subject |
| DELETE | `/api/subjects/{id}` | Delete a subject |

### Notes

Base route: `/api/notes`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/notes` | Retrieve notes |
| GET | `/api/notes/{id}` | Retrieve a note |
| POST | `/api/notes` | Create a note |
| PUT | `/api/notes/{id}` | Update a note |
| DELETE | `/api/notes/{id}` | Delete a note |

### Study Sessions

Base route: `/api/study-sessions`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/study-sessions` | Retrieve study sessions |
| GET | `/api/study-sessions/{id}` | Retrieve a study session |
| POST | `/api/study-sessions` | Create a study session |
| PUT | `/api/study-sessions/{id}` | Update a study session |
| DELETE | `/api/study-sessions/{id}` | Delete a study session |
| GET | `/api/study-sessions/stats` | Retrieve study-session statistics |

The statistics endpoint returns the total number of sessions and the sum of recorded study minutes.

### Calendar Events

Base route: `/api/timeline`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/timeline` | Retrieve calendar events |
| GET | `/api/timeline/events/{id}` | Retrieve an event |
| POST | `/api/timeline/events` | Create an event |
| PUT | `/api/timeline/events/{id}` | Update an event |
| DELETE | `/api/timeline/events/{id}` | Delete an event |

Creating an event also attempts to send a push notification to the associated user. A push-notification failure is logged and does not undo a successfully created event.

### Study Spots

Base route: `/api/spots`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/spots` | Retrieve study spots |
| GET | `/api/spots/{id}` | Retrieve a study spot |
| GET | `/api/spots/search?query={query}` | Search by name or address |
| GET | `/api/spots/nearby?latitude={latitude}&longitude={longitude}` | Retrieve nearby study spots |
| POST | `/api/spots` | Create a study spot |
| PUT | `/api/spots/{id}` | Update a study spot |
| DELETE | `/api/spots/{id}` | Delete a study spot |

The search endpoint performs case-insensitive matching against study-spot names and addresses.

The nearby endpoint sorts locations by coordinate difference and returns up to 20 results. It is an approximate coordinate-based ranking, not a true kilometre-distance calculation.

### Notifications

Base route: `/api/notifications`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/notifications` | Retrieve notifications |
| GET | `/api/notifications/{id}` | Retrieve a notification |
| POST | `/api/notifications` | Create a notification record |
| PUT | `/api/notifications/{id}/read` | Mark a notification as read |
| DELETE | `/api/notifications/{id}` | Delete a notification |

### Devices

Base route: `/api/devices`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/devices` | Retrieve registered devices |
| GET | `/api/devices/{id}` | Retrieve a device |
| POST | `/api/devices` | Register a device |
| DELETE | `/api/devices/{id}` | Remove a device registration |

Device registrations contain the information required to associate a Firebase Cloud Messaging token with a user.

### Settings

Base route: `/api/settings`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/settings/{userId}` | Retrieve user settings |
| POST | `/api/settings` | Create settings |
| PUT | `/api/settings/{userId}` | Update settings |
| DELETE | `/api/settings/{userId}` | Delete settings |

Settings include preferences such as language, notification enablement and theme.

### Badges

Base route: `/api/badges`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/badges` | Retrieve badges |
| GET | `/api/badges/{id}` | Retrieve a badge |
| POST | `/api/badges` | Create a badge |
| PUT | `/api/badges/{id}` | Update a badge |
| DELETE | `/api/badges/{id}` | Delete a badge |

Earned badges can have an associated `EarnedAt` timestamp.

### Synchronisation Metadata

Base route: `/api/sync`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/sync/status` | Retrieve synchronisation metadata |
| GET | `/api/sync/{localId}` | Retrieve metadata for a local record |
| POST | `/api/sync` | Create synchronisation metadata |
| PUT | `/api/sync/{localId}` | Update synchronisation metadata |

The synchronisation endpoints manage metadata such as local IDs, server IDs, sync status, timestamps and deletion state. They do not independently implement the complete offline data-transfer process.

---

## Firebase Configuration

The API uses Firebase credentials to initialise the Firebase Admin SDK and connect to Google Cloud Firestore.

The Firestore project is:

```text
studyhub-f4294
```

### Local Development

For local development, place the Firebase service-account credentials at:

```text
Firebase/service-account.json
```

The application loads this file when the `FIREBASE_SERVICE_ACCOUNT_JSON` environment variable is not configured.

### Production

For production deployment, configure the following environment variable:

```text
FIREBASE_SERVICE_ACCOUNT_JSON
```

Its value must contain the complete JSON contents of the Firebase service-account credentials.

The application loads the credential using:

```csharp
GoogleCredential.FromJson(firebaseJson);
```

**Never commit service-account credentials to GitHub or include them in the Docker image.** The repository's `.gitignore` and `.dockerignore` exclude the local service-account file.

---

## Local Development Setup

### Prerequisites

Install the following:

- .NET 10 SDK
- Visual Studio 2022 or a compatible .NET IDE
- Git
- A Firebase project with Cloud Firestore enabled
- A Firebase service-account JSON file

### 1. Clone the Repository

```bash
git clone <repository-url>
```

Navigate into the project directory:

```bash
cd StudyHubAPI
```

### 2. Configure Firebase Credentials

Place your Firebase service-account file in:

```text
Firebase/service-account.json
```

Ensure that the service account has the necessary permissions to access the Firestore project.

### 3. Restore Dependencies

```bash
dotnet restore
```

### 4. Build the Project

```bash
dotnet build
```

### 5. Run the API

```bash
dotnet run
```

The configured local development profiles use:

| Protocol | Local URL |
|---|---|
| HTTP | `http://localhost:5145` |
| HTTPS | `https://localhost:7260` |

The HTTPS profile also exposes HTTP on port `5145`.

The application maps its OpenAPI document in the Development environment:

```text
/openapi/v1.json
```

For example:

```text
https://localhost:7260/openapi/v1.json
```

---

## Running with Docker

The project includes a multi-stage Dockerfile.

### Docker Build

Build the container image from the project directory:

```bash
docker build -t studyhub-api .
```

### Run the Container

For local testing, supply the Firebase credentials through an environment variable.

In PowerShell:

```powershell
$env:FIREBASE_SERVICE_ACCOUNT_JSON = Get-Content .\Firebase\service-account.json -Raw

docker run -d `
    --name studyhub-api `
    -p 10000:10000 `
    -e FIREBASE_SERVICE_ACCOUNT_JSON `
    studyhub-api
```

The API will be available at:

```text
http://localhost:10000
```

### View Container Logs

```bash
docker logs studyhub-api
```

### Stop the Container

```bash
docker stop studyhub-api
```

### Remove the Container

```bash
docker rm studyhub-api
```

### Docker Configuration

The Dockerfile uses:

- `mcr.microsoft.com/dotnet/sdk:10.0` for building.
- `mcr.microsoft.com/dotnet/aspnet:10.0` for runtime.
- Release configuration for publishing.
- Port `10000` for HTTP traffic.

The `.dockerignore` file excludes build output, IDE files, local credentials, development configuration and other unnecessary files from the Docker build context.

---

## Deployment

The API is designed to run as a Docker container and has been deployed using **Render**.

The production deployment uses the `FIREBASE_SERVICE_ACCOUNT_JSON` environment variable instead of relying on a local service-account file.

### Render Environment Configuration

Configure the following environment variable in the Render service:

| Variable | Description |
|---|---|
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Firebase service-account JSON contents |

The Docker image configures the application to listen on:

```text
http://+:10000
```

Render forwards requests to the container's exposed application port.

The deployed API has been used by the StudyHub Android application.

---

## Error Handling

The API uses HTTP status codes to communicate the outcome of requests.

| Status Code | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created successfully |
| `204 No Content` | Request completed without a response body |
| `400 Bad Request` | Invalid request or validation failure |
| `401 Unauthorized` | Firebase token verification failed |
| `404 Not Found` | Requested resource or user profile was not found |
| `409 Conflict` | A resource with the supplied identifier already exists |

Controllers perform validation such as:

- Required identifier checks.
- Duplicate document checks.
- URL and request-body identifier matching.
- Resource existence checks before updates and deletions.

Firestore operations are performed asynchronously.

---

## Security Considerations

### Firebase Credentials

Firebase service-account credentials are loaded from a local file during development or from an environment variable in production.

Credential files and environment files are excluded from version control and Docker build contexts.

### Firebase Token Verification

The registration and login endpoints explicitly verify Firebase ID tokens using the Firebase Admin SDK.

### API Authorisation

Although the application registers ASP.NET Core authorisation services, the inspected startup configuration does not register a Firebase authentication scheme or global authentication middleware. The controllers also do not currently declare `[Authorize]` attributes.

Consequently, the other API endpoints should not be considered protected by Firebase authentication based on the current implementation.

User IDs stored in Firestore documents also do not, by themselves, enforce data isolation. Some collection retrieval methods return all documents rather than filtering by user ID.

These areas should be addressed before exposing sensitive endpoints to untrusted clients.

---

## License

This project was developed as part of the StudyHub application and its associated academic coursework.

# StudyHub — Android Application

## 1. Project Overview

StudyHub is an Android-based student productivity application designed to help students organise their academic responsibilities, manage study activities and keep track of important events.

The application brings together academic task management, subject organisation, note-taking, calendar scheduling, study sessions, study locations and progress tracking in one application.

StudyHub uses a local Room database alongside a remote ASP.NET Core REST API. This architecture allows the application to retain local data and queue certain changes for synchronisation when an internet connection becomes available.

The Android application integrates Firebase Authentication for user authentication and Firebase Cloud Messaging (FCM) for push notifications.

### video demo link
https://youtu.be/17xJt53_xsI?si=-sHMdfFp_eNpmN0j

## 2. Application Features

### 2.1 Academic Management

- Create, update and manage academic tasks.
- Organise academic work by subject.
- Create and manage study notes.
- View upcoming academic events through the timeline and schedule features.
- Track study sessions and academic statistics.
- View achievement badges and study progress.

### 2.2 Study Organisation

- Calendar and schedule management.
- Study session tracking.
- Study spot discovery using Google Maps integration.
- Study spot search and nearby location functionality.
- Weather information integration to assist with study planning.

### 2.3 Authentication and Account Management

- Firebase Authentication integration.
- Google Sign-In using Android Credential Manager.
- Student profile registration and student ID management.
- Firebase ID tokens attached to authenticated API requests.
- Optional biometric authentication using AndroidX Biometric.

### 2.4 Notifications

- Firebase Cloud Messaging integration.
- Device registration with the backend for push notifications.
- Custom notification presentation with expanded notification text.
- Notification channels for Android notification management.

### 2.5 Accessibility and Personalisation

- Multiple language options, including English, Afrikaans, Spanish, French, Tswana and Zulu.
- Application language preferences.
- Theme preferences.
- Optional biometric app authentication.

## 3. Technology Stack

| Area | Technology |
|---|---|
| Platform | Android |
| Primary language | Kotlin |
| UI | Android Views, XML layouts and Jetpack Compose |
| Local database | Room / SQLite |
| Backend communication | Retrofit |
| HTTP client | OkHttp |
| JSON conversion | Gson |
| Authentication | Firebase Authentication |
| Push notifications | Firebase Cloud Messaging |
| Maps | Google Maps SDK |
| Biometric authentication | AndroidX Biometric |
| Image loading | Glide |
| Asynchronous operations | Kotlin Coroutines and Flow |
| Backend | ASP.NET Core REST API |
| API hosting | Render |
| Build system | Gradle |
| Database code generation | KSP |
| Version control | Git and GitHub |

### 3.1 Key Android Dependency Versions

| Dependency | Version |
|---|---|
| Android Gradle Plugin | 9.2.1 |
| Room | 2.7.0-alpha11 |
| Retrofit | 2.11.0 |
| OkHttp | 4.12.0 |
| Lifecycle | 2.8.7 |
| Kotlin Coroutines | 1.9.0 |
| KSP | 2.3.10 |
| Firebase BoM | 34.19.0 |
| Google Services Gradle Plugin | 4.5.0 |

Additional dependencies and versions are defined in `gradle/libs.versions.toml` and `app/build.gradle.kts`.

## 4. System Architecture

StudyHub follows a layered Android application architecture that separates the presentation, data access and remote communication responsibilities.

### 4.1 Presentation Layer

The presentation layer contains the Activities, screens, Fragments, adapters and ViewModels responsible for displaying application information and handling user interactions.

Examples include:

- `MainActivity.kt`
- `MainAppActivity.kt`
- `HomeScreen.kt`
- `CalendarScreen.kt`
- `ProfileScreen.kt`
- `SettingsScreen.kt`
- `StudySpotsScreen.kt`
- `TaskListViewModel.kt`

The application uses a combination of traditional Android Views and Jetpack Compose components.

### 4.2 Data Layer

The data layer manages local persistence, remote API communication and the repositories that coordinate data operations.

It is organised into the following areas:

- `local`: Room database configuration, DAOs and entities.
- `remote`: Retrofit API configuration, API interfaces and DTOs.
- `repository`: Data access and coordination logic.
- `mapper`: Conversion between local entities and remote DTOs.
- `sync`: Synchronisation of locally stored changes.

### 4.3 Local Database

StudyHub uses Android Room as its local persistence solution.

The database is defined in `AppDatabase.kt` and contains ten entity types:

1. Tasks
2. Subjects
3. Notes
4. Users
5. Calendar events
6. Study sessions
7. Study spots
8. Badges
9. Statistics
10. Settings

Each entity has a corresponding DAO responsible for database operations.

The database is created through `DatabaseProvider.kt`, which provides a singleton database instance named `studyhub_db`.

The current Room database version is 2.

**Migration consideration:** The current database configuration uses `fallbackToDestructiveMigration()`. If a migration path is unavailable, Room may recreate the database and remove existing local data. This is a limitation to address before a production release.

### 4.4 Remote API Communication

The application communicates with its ASP.NET Core backend through Retrofit.

`ApiService.kt` defines the available API operations, including:

- Authentication and user profile operations.
- Task management.
- Subject management.
- Note management.
- Calendar event management.
- Study session management and statistics.
- Badge retrieval.
- Study spot retrieval, searching and nearby location queries.
- Settings management.
- Device registration for notifications.

The Retrofit client is configured in `RetrofitClient.kt`.

It uses Gson for JSON conversion and OkHttp for HTTP communication.

The active API base URL is:

`https://studyhubapi-2x75.onrender.com/`

The connection timeout is configured to five seconds, while the read timeout is ten seconds.

### 4.5 API Authentication

StudyHub uses Firebase Authentication to establish the user's identity.

The `AuthInterceptor.kt` class retrieves the authenticated Firebase user's ID token and attaches it to outgoing API requests using the following HTTP header:

`Authorization: Bearer <Firebase-ID-token>`

This allows the backend to validate authenticated requests using Firebase-issued identity tokens.

The application also attaches an `Accept-Language` header to API requests based on the selected application language.

### 4.6 Data Mapping

Mapper classes convert between Room entities and remote API DTOs.

Examples include:

- `TaskMappers.kt`
- `NoteMappers.kt`
- `SubjectMappers.kt`
- `CalendarEventMappers.kt`
- `StudySessionMappers.kt`

Incoming DTO-to-entity mappings mark the resulting records as synchronised, while entity-to-DTO mappings prepare local records for API requests.

## 5. Offline Functionality and Synchronisation

StudyHub uses Room to retain application data locally.

The application monitors network connectivity through `NetworkMonitor.kt`, which uses Android's `ConnectivityManager` and Kotlin Flow to observe connectivity changes.

The `SyncManager.kt` class handles the upload of unsynchronised local records to the remote API.

The synchronisation process currently covers:

- Tasks
- Notes
- Subjects
- Calendar events
- Study sessions

The process identifies unsynchronised records for the current user, converts them into API DTOs, sends them to the backend and marks successfully uploaded records as synchronised.

Synchronisation is initiated:

- When the main application starts.
- When the network monitor detects that connectivity has become available.

Individual record failures are logged without preventing the remaining records from being processed.

**Current limitation:** The general `SyncManager` implements local-to-remote synchronisation. It does not currently implement a general remote-to-local refresh for all five content types. The API exposes GET operations, but their existence alone does not mean they are automatically used by the synchronisation process.

User profile and settings repositories have their own remote refresh functionality.

## 6. Firebase Integration

### 6.1 Firebase Authentication

Firebase Authentication is used for user authentication.

The application supports Google Sign-In through Android Credential Manager and Firebase authentication credentials.

After authentication, the application stores user information locally and attempts to synchronise the profile with the backend.

### 6.2 Firebase Cloud Messaging

Firebase Cloud Messaging provides push notification functionality.

The application registers the Android device with the backend using a device registration request containing the device identifier, Firebase user ID, push token and platform information.

`MyFirebaseMessagingService.kt` handles incoming messages and displays notifications using the application's custom notification icon.

The notification channel used by the messaging service is `studyhub_notifications`.

## 7. Deployment and Configuration

### 7.1 Android Build Configuration

The current Android application configuration is:

| Setting | Value |
|---|---|
| Application ID | `com.emeris.studyhub` |
| Namespace | `com.example.studyhub` |
| Minimum SDK | 26 |
| Target SDK | 36 |
| Compile SDK | 37.1 |
| Version Code | 1 |
| Version Name | 1.0 |
| Java compatibility | 11 |

The application uses Gradle for dependency management and Android builds.

### 7.2 Backend Deployment

The Android application communicates with the deployed StudyHub API hosted on Render.

API base URL:

`https://studyhubapi-2x75.onrender.com/`

The API base URL is currently configured through BuildConfig fields in the Android module's Gradle configuration.

### 7.3 Firebase Configuration

To build the Android application locally, the Firebase Android configuration file must be available in the app module.

The required file is:

`app/google-services.json`

This file must correspond to the configured Firebase project and Android application.

Do not commit private credentials, signing keys or unrestricted API secrets to a public repository.

## 8. System Logging and Error Handling

StudyHub uses Android's logging facilities to record application events and assist with troubleshooting.

Logging is implemented in areas including:

- Authentication and registration.
- User profile synchronisation.
- Firebase messaging.
- Device registration.
- Local-to-remote synchronisation.
- Settings persistence.
- API communication.

The OkHttp logging interceptor is configured to use BODY-level logging in debug builds and no HTTP logging in release builds.

The synchronisation process handles individual record failures separately so that one failed upload does not automatically prevent the remaining records from being processed.

**Security consideration:** Debug logs and diagnostic output must not expose Firebase ID tokens, FCM registration tokens, passwords or personal student information. Sensitive values should be redacted before logging evidence is submitted or shared.

## 9. Testing

The StudyHub Android application includes local unit tests covering its data layer and remote API communication.

The tests are implemented using JUnit 4, Robolectric, Room Testing, Kotlin Coroutines Test and MockWebServer.

The completed local unit-test suite contains **16 meaningful test methods** across two test classes.

### 9.1 Data Layer Tests — DataLayerTest

**File:** `app/src/test/java/com/example/studyhub/DataLayerTest.kt`

This test class contains seven tests focused on local database operations and data conversion.

| Test | Description |
|---|---|
| `insertTaskCanBeRetrievedById` | Verifies that a task inserted into the Room database can be retrieved using its task ID. |
| `observingTasksEmitsNewlyInsertedTask` | Verifies that the task observation Flow initially emits an empty list and subsequently emits the newly inserted task. |
| `tasksAreIsolatedBetweenUsers` | Verifies that tasks belonging to different user IDs remain isolated when queried. |
| `deletingTaskRemovesItFromDatabase` | Verifies that deleting a task by ID removes it from the database. |
| `taskDtoCanBeConvertedToEntityAndBack` | Verifies conversion between a task API DTO and its local Room entity representation. |
| `taskPriorityMapsApiValuesCorrectly` | Verifies that API priority values, including case variations and invalid values, are mapped correctly. |
| `taskCategoryMapsApiValuesCorrectly` | Verifies that API category values and invalid or missing values are handled correctly. |

The database tests use an in-memory Room database. This provides an isolated test environment without depending on a persistent database or existing application data.

The tests cover database insertion, retrieval, observation, user-level data isolation, deletion and mapper behaviour.

### 9.2 API Integration Tests — ApiIntegrationTest

**File:** `app/src/test/java/com/example/studyhub/ApiIntegrationTest.kt`

This test class contains nine tests that verify the Retrofit API service's request and response behaviour.

MockWebServer is used to simulate HTTP responses, allowing API behaviour to be tested without depending on the availability of the deployed backend.

| Test | Description |
|---|---|
| `getTasksReturnsParsedTaskList` | Verifies that a task-list JSON response is successfully parsed into task DTO objects. |
| `getTasksReturnsEmptyListWhenNoTasksExist` | Verifies that an empty task-list response is handled correctly. |
| `getTaskUsesCorrectEndpoint` | Verifies that retrieving an individual task uses the correct HTTP method and task-specific endpoint. |
| `getTaskThrowsHttpExceptionWhenServerReturnsNotFound` | Verifies that an HTTP 404 response for an individual task is surfaced as an HTTP exception. |
| `getStatsParsesResponseCorrectly` | Verifies that study statistics returned by the API are parsed correctly. |
| `loginSendsCorrectRequest` | Verifies that login sends a request to the correct endpoint with the expected request data. |
| `registerSendsCorrectRequest` | Verifies that registration sends a request to the correct endpoint with the expected request data. |
| `loginReportsUnauthorizedResponse` | Verifies that an unsuccessful HTTP 401 response from the login endpoint is correctly reported. |
| `registerReportsServerError` | Verifies that an unsuccessful HTTP 500 response from the registration endpoint is correctly reported. |

These tests validate the API client's HTTP methods, endpoint paths, request payloads, JSON response parsing and handling of unsuccessful HTTP responses.

**Testing limitation:** MockWebServer simulates the backend responses. These tests verify the Android application's API communication behaviour but do not constitute live-backend end-to-end tests.

### 9.3 Testing Frameworks and Dependencies

| Framework / Library | Purpose |
|---|---|
| JUnit 4 | Test execution and assertions. |
| Robolectric | Provides an Android-compatible environment for local JVM tests. |
| Room Testing | Supports testing of Room database operations. |
| Kotlin Coroutines Test | Supports testing of coroutine-based operations. |
| MockWebServer | Simulates HTTP responses for API tests. |
| Retrofit and Gson | Used by the API client and tested response conversion. |

### 9.4 Running the Tests

Tests can be executed from the project root directory using the Gradle wrapper.

**Run the complete local unit-test suite:**

```powershell
.\gradlew testDebugUnitTest
```

**Run only the data-layer tests:**

```powershell
.\gradlew testDebugUnitTest --tests "com.example.studyhub.DataLayerTest"
```

**Run only the API integration tests:**

```powershell
.\gradlew testDebugUnitTest --tests "com.example.studyhub.ApiIntegrationTest"
```

### 9.5 Test Execution Results

The following test executions were completed successfully:

| Test execution | Result |
|---|---|
| Individual priority mapping test | Passed |
| User data-isolation test | Passed |
| Task deletion test | Passed |
| Complete `DataLayerTest` class | Passed |
| Complete `testDebugUnitTest` suite | Passed |

The complete Gradle unit-test task finished with:

`BUILD SUCCESSFUL`

The final full-suite execution completed successfully without test failures.

**Note:** The project also contains Android instrumentation-test support, but the instrumented test was not included in the verified test results. Instrumentation tests require a connected Android device or running emulator and are separate from the local unit-test task.

## 10. Application Screenshots

The following screenshots demonstrate the completed StudyHub Android application, including its main features, user interface, authentication options, notifications, and API integration.

All screenshots are stored in `docs/screenshots/` within the project repository.

### 10.1 Home Screen and Dashboard

![Application icon on device home screen](docs/screenshots/AppOnHomeScreen.png)

![StudyHub home dashboard](docs/screenshots/HomeScreen.png)

### 10.2 Task Management

![Task management screen](docs/screenshots/Tasks.png)

![Add task screen](docs/screenshots/AddTask.png)

### 10.3 Subject Management

![Subject management screen](docs/screenshots/Subjects.png)

### 10.4 Notes

![Notes overview](docs/screenshots/Notes.png)

![Create note screen](docs/screenshots/CreateNote.png)

![Note successfully added](docs/screenshots/NoteAdded.png)

### 10.5 Authentication and Security

![Biometric authentication](docs/screenshots/BioAuth.png)

### 10.6 Profile and Settings

![Application settings screen](docs/screenshots/settingsScreen.png)

### 10.7 API and Database Integration

![Render API logs showing successful notes retrieval](docs/screenshots/APIdatabaseretrievalevidence.png)

### 10.8 Study Spot Discovery and Weather

![Weather API integration](docs/screenshots/WeatherApi.png)

### 10.9 Push Notifications

![StudyHub push notification example](docs/screenshots/notif.png)


## 11. Demonstration Video

A demonstration video should showcase the main StudyHub features and demonstrate the application in use.

**Video link:** [[Insert final demonstration video URL](https://youtu.be/17xJt53_xsI?si=-sHMdfFp_eNpmN0j)]

The demonstration should cover authentication, academic task management, scheduling, notes, study sessions, study spot discovery, settings and notification functionality.

## 12. Release Notes

The project's development history and version changes are documented separately.

See [RELEASE_NOTES.md](RELEASE_NOTES.md).

The Android Gradle configuration currently identifies the application as version `1.0`, with version code `1`. Historical development milestones should not be confused with the current packaged application version.

## 13. Google Play Store Readiness

The StudyHub Android application has successfully completed its production APK generation and signing process. A release build was generated using the dedicated production keystore, and its digital signature was independently verified using Android's APK signing verification tool.

The following release requirements have been completed:

- Production release APK successfully generated using the release build variant.
- Dedicated production keystore created using RSA 2048-bit encryption.
- Production signing certificate configured and used to sign the APK.
- APK signature successfully verified, confirming the expected signing certificate.
- Signing credentials stored outside the project repository to prevent accidental exposure.
- Generated APK and build outputs excluded from Git using `.gitignore`.
- Release build successfully compiled after correcting invalid Android manifest declarations for Fragment classes.
- Final signed APK produced as `app-release.apk`.

The application also includes launcher icon resources, application version configuration, Firebase Cloud Messaging integration and Android notification resources.

The final production APK is available for installation and submission testing. The signed release artifact is:

`app/release/app-release.apk`


**Release status:** Production APK successfully generated, signed and verified. The application is ready for release testing and academic submission. Public Google Play Store publication remains subject to completion of the outstanding store compliance and listing requirements.

## 14. Project Structure

The Android project follows a layered structure:

```text
StudyHub/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/studyhub/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── dao/
│       │   │   │   │   ├── entity/
│       │   │   │   │   ├── AppDatabase.kt
│       │   │   │   │   └── DatabaseProvider.kt
│       │   │   │   ├── mapper/
│       │   │   │   ├── model/
│       │   │   │   ├── remote/
│       │   │   │   │   ├── api/
│       │   │   │   │   ├── dto/
│       │   │   │   │   └── weather/
│       │   │   │   ├── repository/
│       │   │   │   └── sync/
│       │   │   ├── ui/
│       │   │   │   ├── notes/
│       │   │   │   ├── schedule/
│       │   │   │   └── tasks/
│       │   │   ├── util/
│       │   │   ├── MainActivity.kt
│       │   │   ├── MainAppActivity.kt
│       │   │   ├── RegisterActivity.kt
│       │   │   ├── MyFirebaseMessagingService.kt
│       │   │   └── ...
│       │   ├── res/
│       │   └── AndroidManifest.xml
│       ├── test/
│       │   └── java/com/example/studyhub/
│       │       ├── ApiIntegrationTest.kt
│       │       ├── DataLayerTest.kt
│       │       
│       └── androidTest/
│           └── java/com/example/studyhub/
│               └── ExampleInstrumentedTest.kt
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## 15. Installation and Setup

### Prerequisites

- Android Studio.
- A compatible JDK for the configured Android Gradle Plugin.
- Android SDK Platform 36 and the configured compile SDK.
- Access to the StudyHub Firebase project.
- A valid `google-services.json` file.
- Internet access for backend communication.

### Setup Instructions

1. Clone the repository:

   ```bash
   git clone https://github.com/EMGPRS/prog7314-2026-poe-final-tameezlambat.git
   ```

2. Open the cloned project in Android Studio.

3. Ensure that `google-services.json` is placed inside the `app/` directory.

4. Allow Android Studio to synchronise the Gradle project and download dependencies.

5. Confirm that the configured API base URL points to the intended backend environment.

6. Connect an Android device or start an emulator running Android 8.0 or later.

7. Build and run the application.

### Build from the Command Line

To build a debug APK:

```bash
.\gradlew assembleDebug
```

To run the configured unit tests:

```bash
.\gradlew testDebugUnitTest
```

To run Android instrumentation tests on a connected device or emulator:

```bash
.\gradlew connectedAndroidTest
```

The debug APK is normally generated under:

`app/build/outputs/apk/debug/`

## 16. Technical References

Android Developers. (2026a). Design your navigation graph. [online] Available at: https://developer.android.com/guide/navigation/design.

Android Developers. (2026b). Fragments. [online] Available at: https://developer.android.com/guide/fragments.

Android Developers. (2026c). Navigation bar. [online] Available at: https://developer.android.com/develop/ui/compose/components/navigation-bar.

GeeksforGeeks. (2017). Introduction to Fragments | Android. [online] Available at: https://www.geeksforgeeks.org/android/introduction-fragments-android/.

GeeksforGeeks. (2021a). How to Add Vector Assets in Android Studio? [online] Available at: https://www.geeksforgeeks.org/android/how-to-add-vector-assets-in-android-studio/.

GeeksforGeeks. (2021b). Overview of Navigation in Android Architecture Components. [online] Available at: https://www.geeksforgeeks.org/kotlin/overview-of-navigation-in-android-architecture-components/.

## 17. Project Information

**Project:** StudyHub  
**Platform:** Android  
**Language:** Kotlin  
**Backend:** ASP.NET Core REST API  
**API Hosting:** Render  
**Authentication and Notifications:** Firebase  
**Repository:** [StudyHub GitHub Repository](https://github.com/EMGPRS/prog7314-2026-poe-final-tameezlambat)
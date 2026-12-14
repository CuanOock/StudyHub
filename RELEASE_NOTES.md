# StudyHub – Release Notes

This document records the development history, major features, technical improvements, testing milestones and deployment progress of the StudyHub system.

StudyHub consists of an Android application and an ASP.NET Core Web API backend. These release notes cover changes made across both components and document the progression of the project from its initial architecture through to final testing and deployment preparation.

---

## V0.1 – Initial Backend and Application Architecture

**Focus:** Establishing the foundational application structure and backend services.

### Android Application
- Established the initial Android application project structure.
- Created the foundational application architecture and navigation structure.
- Introduced the initial data models required for study management functionality.
- Established the foundation for communication with the backend API.

### Backend API
- Created the initial ASP.NET Core Web API project.
- Established the initial controller and service architecture.
- Introduced foundational API endpoints and data transfer objects.
- Established the initial authentication and user-management functionality.
- Configured the backend development environment.

---

## V0.2 – Initial Android User Interface

**Focus:** Developing the initial Android application interface and user experience.

### Android Application
- Developed the initial application screens and navigation structure.
- Introduced the main dashboard and application layout.
- Implemented the initial task, subject and note management interfaces.
- Established the foundation for user interaction and application navigation.
- Integrated the Android application with the backend communication layer.

### Backend API
- Expanded the initial API functionality to support the Android application's core features.
- Developed the initial endpoints required for application data retrieval and management.
- Continued refining the communication between the Android client and backend services.

---

## V1.1 – Core Application Features

**Focus:** Implementing the primary StudyHub functionality.

### Android Application
- Implemented task management functionality.
- Added subject management and organisation.
- Introduced note creation and management.
- Implemented calendar and scheduling functionality.
- Added study session tracking.
- Introduced study spot discovery functionality.
- Integrated weather information into the application.
- Expanded user profile and application settings.
- Integrated Firebase Authentication.
- Implemented biometric authentication support.
- Added Firebase Cloud Messaging for push notifications.

### Backend API
- Expanded the API to support the application's core study-management functionality.
- Implemented backend operations for supported application entities.
- Established API communication for authentication and user-related operations.
- Integrated Firebase Admin SDK for backend Firebase services.
- Integrated Google Cloud Firestore for cloud-based data storage and retrieval.

---

## V1.2 – Offline Functionality and Data Synchronisation

**Focus:** Improving application availability and data persistence.

### Android Application
- Integrated Room as the local Android database.
- Implemented local data persistence for supported application features.
- Introduced offline access to locally stored application data.
- Implemented network connectivity monitoring.
- Added synchronisation functionality for supported data entities.
- Implemented automatic synchronisation when network connectivity becomes available.
- Improved handling of local and remote data operations.

### Backend API
- Continued supporting synchronisation operations between the Android application and backend.
- Expanded backend functionality to support synchronisation-related requests.
- Integrated cloud database operations through Google Cloud Firestore.

---

## V1.3 – Accessibility, Usability and Application Improvements

**Focus:** Refining the user experience, application functionality and reliability.

### Android Application
- Improved application navigation and usability.
- Expanded accessibility and user-interface refinements.
- Improved application settings and user preferences.
- Added multilingual resource support.
- Refined authentication and security-related functionality.
- Improved application feedback and error handling.
- Continued refinement of Android and backend integration.

### Backend API
- Continued refining API request handling and backend functionality.
- Improved integration between Firebase services and backend operations.
- Refined API responses and error-handling behaviour.
- Continued supporting the Android application's authentication and data-management requirements.

---

## V1.4 – Testing, Verification and Documentation

**Focus:** Strengthening application verification and completing project documentation.

### Android Application

**Unit Testing**
- Expanded the Android local unit test suite.
- Implemented `DataLayerTest` using JUnit, Robolectric and an in-memory Room database.
- Added tests covering task insertion, retrieval, deletion and Flow updates.
- Verified that task data is isolated between different users.
- Tested DTO-to-entity and entity-to-DTO conversions.
- Added tests for task priority and category mapping.
- Implemented `ApiIntegrationTest` using Retrofit and MockWebServer.
- Tested API task retrieval, individual task requests and statistics responses.
- Added authentication request tests for login and registration.
- Verified handling of successful responses, HTTP errors and unsuccessful authentication requests.

**Test Verification**
- Successfully executed the individual data-layer test class.
- Successfully executed the individual API integration test class.
- Successfully executed the complete local unit test suite using Gradle.
- Confirmed successful test execution with `BUILD SUCCESSFUL`.
- Documented testing frameworks, test coverage, execution commands and results.

**Documentation and Evidence**
- Comprehensively rewrote and expanded the Android application README.
- Documented application architecture, technology stack and major features.
- Expanded documentation covering offline functionality, synchronisation and Firebase integration.
- Updated deployment, configuration, logging and error-handling documentation.
- Added application screenshots under `docs/screenshots/`.
- Added visual evidence of the application interface, authentication, task and note management, settings and notifications.
- Added Render API log evidence demonstrating successful notes retrieval.
- Updated README screenshot references using repository-relative paths.

### Backend API

**Firebase Credential Configuration**
- Updated Firebase credential loading to support both local development and production-style configuration.
- Introduced environment-variable-based Firebase service-account loading through `FIREBASE_SERVICE_ACCOUNT_JSON`.
- Retained local JSON-file loading for development environments.
- Added credential detection verification during deployment testing.
- Updated `.gitignore` to exclude Firebase service-account credentials from source control.

**Dockerisation**
- Created a multi-stage Dockerfile using the official .NET 10 SDK and ASP.NET runtime images.
- Configured the Docker build to restore dependencies and publish the API in Release configuration.
- Configured the runtime container to listen on port `10000`.
- Created `.dockerignore` to exclude unnecessary development files, build output and sensitive credentials from the Docker build context.
- Successfully built the `studyhub-api` Docker image.
- Verified that the API starts successfully inside a Docker container.

**Local Deployment Verification**
- Successfully launched the API container using Docker Desktop.
- Verified API startup in the Production hosting environment.
- Tested local API accessibility through the mapped Docker port.
- Verified successful execution of the `/api/sync/status` endpoint.
- Confirmed an HTTP 200 response from the Firestore-backed endpoint.
- Tested Firebase credentials using a mounted read-only service-account file.
- Successfully tested the production-style environment-variable credential method.
- Confirmed that the API could start and access its Firebase services without mounting the local credential file.

**Deployment Preparation**
- Prepared the API for container-based deployment to Render.
- Identified the remaining deployment configuration and repository preparation steps.
- Documented the Dockerisation process, credential configuration and local verification results separately.

---
## API Deployment Documentation

The StudyHub API underwent a separate Dockerisation and local deployment verification process in preparation for production deployment.

The full technical process, including Docker configuration, Firebase credential management, environment-variable testing, troubleshooting commands and deployment verification results, is documented separately.

**[View the Complete API Dockerisation and Deployment Log](API_DEPLOYMENT_LOG.md)**

The deployment log provides the detailed technical evidence supporting the API deployment milestone documented in V1.4.


## Current Project Status

StudyHub has progressed into a feature-rich Android study management system supported by an ASP.NET Core backend.

### Android Application
The Android application includes:
- Task and subject management.
- Note creation and management.
- Calendar and scheduling functionality.
- Study session tracking.
- Study spot discovery and weather integration.
- Firebase Authentication and biometric authentication.
- Firebase Cloud Messaging notifications.
- Local Room database persistence.
- Offline functionality and supported data synchronisation.
- Automated local unit and API integration tests.

### Backend API
The backend includes:
- ASP.NET Core 10 Web API.
- Firebase Admin SDK integration.
- Google Cloud Firestore integration.
- Firebase-based authentication and service-account credential handling.
- API endpoints supporting Android application functionality.
- Docker-based containerisation.
- Production-style environment-variable credential configuration.
- Successful local Docker deployment and endpoint verification.

### Verification Summary
- Android local unit test suite executed successfully.
- Data-layer and API integration test classes verified independently.
- Docker image built successfully.
- API container started successfully in Production mode.
- Firebase environment-variable credential loading verified.
- Firestore-backed API endpoint returned HTTP 200.

### Deployment Status

<badge color="success">Local Docker verification completed</badge>

<badge color="warning">Render deployment pending</badge>

The API has been successfully containerised and tested locally. Deployment to Render, production endpoint verification and final Android-to-production-API communication testing remain subsequent deployment steps.

---

## Supporting Documentation

Additional project documentation and evidence:

- `README.md` – Android application overview, architecture, features, setup and testing documentation.
- `docs/screenshots/` – Application screenshots and API evidence.
- `RELEASE_NOTES.md` – Development milestones and release history.
- `API_DEPLOYMENT_LOG.md` – Detailed API Dockerisation, Firebase credential configuration and local deployment verification.


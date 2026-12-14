# StudyHub API – Dockerisation & Local Deployment Log

**Project:** StudyHub Android Application – .NET API  
**Technology:** ASP.NET Core 10, Docker, Firebase Admin SDK, Google Cloud Firestore  
**Date:** 5 November 2026  
**Objective:** Containerise the StudyHub API, verify its operation locally using Docker and production-style Firebase credentials, and deploy the containerised API to Render. The hosted API was subsequently tested and integrated with the Android application.

---

## 1. Initial Project Inspection

Inspected the standalone StudyHub API project located at:

`C:\Users\emeris\source\repos\StudyHubAPI`

Reviewed the project structure, dependencies, configuration and database implementation.

Findings:

- The API uses ASP.NET Core 10.
- Firebase Admin SDK is used for Firebase authentication and service integration.
- Google Cloud Firestore is used as the cloud database.
- The Android application uses Room (SQLite) for its local database.
- No active PostgreSQL implementation was found in the API source code.
- The PostgreSQL connection string in `appsettings.json` appeared to be leftover configuration and was not required for the current API implementation.

Conclusion: A separate PostgreSQL database deployment was not necessary for this deployment because the API uses Firestore.

## 2. Firebase Credential Configuration

Originally, the API loaded its Firebase service-account credentials from:

`Firebase/service-account.json`

This approach works locally but is unsuitable for production deployment because sensitive credentials should not be included in a Docker image or public repository.

Updated `Program.cs` to support two credential-loading methods:

- Local development: Load credentials from the JSON file.
- Production: Load credentials from an environment variable.

The credential-loading implementation:

```csharp
GoogleCredential credential;

var firebaseJson = Environment.GetEnvironmentVariable(
    "FIREBASE_SERVICE_ACCOUNT_JSON");

if (!string.IsNullOrWhiteSpace(firebaseJson))
{
    // Production: load credentials from environment variable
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
```

The same credential is then used to initialise Firebase Admin and Firestore.

A diagnostic message was temporarily added to verify environment-variable detection:

```csharp
Console.WriteLine(
    $"Firebase environment variable detected: {!string.IsNullOrWhiteSpace(firebaseJson)}");
```

This confirmed that the production credential-loading method was being reached.

## 3. Protecting Firebase Credentials

Updated `.gitignore` to include:

```gitignore
# Firebase credentials
Firebase/service-account.json
```

Important: Adding a file to `.gitignore` does not automatically remove it from Git tracking if it was already committed.

The following command was identified for removing the file from Git tracking while keeping the local copy:

```powershell
git rm --cached Firebase/service-account.json
```

Also created `.dockerignore` to prevent unnecessary files and sensitive information from entering the Docker build context.

## 4. Creating the Dockerfile

Created a multi-stage Dockerfile using the official .NET 10 SDK and ASP.NET runtime images.

Dockerfile:

```dockerfile
FROM mcr.microsoft.com/dotnet/sdk:10.0 AS build

WORKDIR /src

COPY ["StudyHubAPI.csproj", "./"]
RUN dotnet restore "StudyHubAPI.csproj"

COPY . .

RUN dotnet publish "StudyHubAPI.csproj" -c Release -o /app/publish /p:UseAppHost=false

FROM mcr.microsoft.com/dotnet/aspnet:10.0 AS final

WORKDIR /app

COPY --from=build /app/publish .

ENV ASPNETCORE_URLS=http://+:10000

EXPOSE 10000

ENTRYPOINT ["dotnet", "StudyHubAPI.dll"]
```

### Explanation

The Dockerfile uses a multi-stage build:

**Build stage:**
- Uses the .NET 10 SDK image.
- Copies the project file.
- Restores NuGet dependencies.
- Copies the source code.
- Publishes the application in Release configuration.

**Runtime stage:**
- Uses the smaller ASP.NET 10 runtime image.
- Copies the published application.
- Configures the application to listen on port 10000.
- Starts the API using `dotnet StudyHubAPI.dll`.

This keeps the final image smaller because it does not include the full SDK or development tooling.

## 5. Creating .dockerignore

Created the following `.dockerignore`:

```dockerignore
.git
.gitignore

.vs
*.user
*.suo
.idea/

bin/
obj/

Firebase/service-account.json

appsettings.Development.json

.env
.env.*

README.md
*.http
```

This prevents unnecessary development files, Git history, build output and Firebase credentials from being included in the Docker build context.

## 6. Installing and Starting Docker

Installed Docker Desktop and verified that the Docker engine was running.

Checked the installation:

```powershell
docker --version
```

Checked Docker engine information:

```powershell
docker info
```

Docker Desktop was configured to use Linux containers through WSL2.

## 7. Building the Docker Image

Built the API image using:

```powershell
docker build -t studyhub-api .
```

The build completed successfully.

The build process:

1. Pulled the .NET 10 SDK image.
2. Restored NuGet dependencies.
3. Compiled and published the API.
4. Created the final ASP.NET runtime image.
5. Tagged the resulting image as `studyhub-api:latest`.

The Docker image was successfully created.

## 8. First Local Container Test – Mounted Credentials

Started the container using the local Firebase service-account file mounted as a read-only volume.

Command:

```powershell
docker run -d `
  --name studyhub-api-test `
  -p 10000:10000 `
  -v "${PWD}/Firebase/service-account.json:/app/Firebase/service-account.json:ro" `
  studyhub-api
```

Explanation:

- `-d`: Runs the container in detached mode.
- `--name`: Assigns a name to the container.
- `-p 10000:10000`: Maps the host port to the container port.
- `-v`: Mounts the local credential file into the container.
- `:ro`: Makes the mounted credential file read-only.

Verified the container:

```powershell
docker ps
```

Checked application logs:

```powershell
docker logs studyhub-api-test
```

The API successfully started:

```text
Now listening on: http://[::]:10000
Application started.
Hosting environment: Production
Content root path: /app
```

The API was successfully running inside Docker.

## 9. Testing the API and Firestore

Tested the sync status endpoint:

```powershell
Invoke-RestMethod http://localhost:10000/api/sync/status
```

The endpoint returned without an exception.

Confirmed the HTTP status and response body:

```powershell
$response = Invoke-WebRequest -UseBasicParsing http://localhost:10000/api/sync/status

$response.StatusCode
$response.Content
```

Result:

```text
200
[]
```

This confirmed that:

- The API was accessible through the mapped Docker port.
- The endpoint executed successfully.
- The Firestore-backed query completed successfully.
- No sync metadata records were currently present.

The empty array was expected because there was no sync metadata to return.

## 10. Testing Production-Style Environment Variables

The first container test used a mounted JSON file.

However, Render will provide production credentials through environment variables rather than a mounted local file.

Therefore, a second test was performed to verify this deployment method.

First, stopped and removed the original container:

```powershell
docker stop studyhub-api-test
docker rm studyhub-api-test
```

Loaded the Firebase JSON into a PowerShell environment variable:

```powershell
$env:FIREBASE_SERVICE_ACCOUNT_JSON = Get-Content .\Firebase\service-account.json -Raw
```

Verified that the variable was loaded without displaying its contents:

```powershell
if ([string]::IsNullOrWhiteSpace($env:FIREBASE_SERVICE_ACCOUNT_JSON)) {
    "VARIABLE IS EMPTY"
}
else {
    "VARIABLE LOADED - Length: $($env:FIREBASE_SERVICE_ACCOUNT_JSON.Length)"
}
```

Result:

```text
VARIABLE LOADED - Length: 2382
```

## 11. Troubleshooting Environment Variable Passing

The first attempt to pass the JSON directly into Docker resulted in the application falling back to the local file-loading method.

The container exited with an error:

```text
System.IO.DirectoryNotFoundException:
Could not find a part of the path '/app/Firebase/service-account.json'.
```

Investigated the issue by checking whether Docker had received the environment variable.

Inspected the container configuration:

```powershell
$container = (docker inspect studyhub-api-test | ConvertFrom-Json)[0]

$firebaseEntry = $container.Config.Env |
    Where-Object { $_.StartsWith("FIREBASE_SERVICE_ACCOUNT_JSON=") }

$containerJson = $firebaseEntry.Substring("FIREBASE_SERVICE_ACCOUNT_JSON=".Length)

"Container variable length: $($containerJson.Length)"

try {
    $null = $containerJson | ConvertFrom-Json -ErrorAction Stop
    "Container variable contains valid JSON"
}
catch {
    "Container variable contains invalid JSON"
}
```

Result:

```text
Container variable length: 2382
Container variable contains valid JSON
```

This confirmed that Docker had received the complete JSON credential.

To simplify environment-variable access and eliminate uncertainty around .NET configuration lookup, the application was changed to use:

```csharp
Environment.GetEnvironmentVariable("FIREBASE_SERVICE_ACCOUNT_JSON");
```

A diagnostic message was also added to confirm detection.

The Docker image was rebuilt without cache:

```powershell
docker rm studyhub-api-test

docker build --no-cache -t studyhub-api .
```

The container was recreated using:

```powershell
docker run -d `
  --name studyhub-api-test `
  -p 10000:10000 `
  -e FIREBASE_SERVICE_ACCOUNT_JSON `
  studyhub-api
```

The `-e FIREBASE_SERVICE_ACCOUNT_JSON` argument inherits the variable from the current PowerShell environment.

## 12. Successful Environment Variable Test

Checked the application logs:

```powershell
docker logs studyhub-api-test
```

Successful output:

```text
Firebase environment variable detected: True

Now listening on: http://[::]:10000
Application started.
Hosting environment: Production
Content root path: /app
```

This confirmed that:

- Docker successfully passed the environment variable.
- The application detected the Firebase credential.
- The application no longer needed the mounted local JSON file.
- The API successfully started in Production mode.

Finally, tested the endpoint again:

```powershell
Invoke-RestMethod http://localhost:10000/api/sync/status
```

Confirmed HTTP response:

```text
200
```

The API successfully responded using the environment-variable credential method.

---

## 13. Final Outcome

**Dockerisation: SUCCESSFUL**

The StudyHub API has been successfully containerised and tested locally.

Verified:

- [x] Docker Desktop installed and running.
- [x] Dockerfile created.
- [x] .dockerignore created.
- [x] Multi-stage .NET 10 Docker build successful.
- [x] Docker image created successfully.
- [x] API container starts successfully.
- [x] API runs in Production environment.
- [x] Port 10000 correctly exposed and mapped.
- [x] Firebase credentials loaded through a mounted file.
- [x] Firebase credentials loaded through an environment variable.
- [x] Firestore-backed endpoint returned HTTP 200.
- [x] Firebase service-account JSON excluded from Docker build context.

**Production Deployment: SUCCESSFUL**

The Dockerised StudyHub API has also been deployed to Render and tested through its hosted HTTPS endpoint. The Android application has been configured to communicate with the deployed API, and Android-to-API communication has been verified.

The deployment process is complete.


## 14. Render Deployment – Completed

Following successful local Docker testing, the StudyHub API was deployed to Render as a Docker-based Web Service.

### Deployment Configuration

- **Hosting platform:** Render
- **Deployment method:** Docker
- **Runtime:** ASP.NET Core 10
- **Container port:** 10000
- **Database:** Google Cloud Firestore
- **Firebase credentials:** Supplied through the `FIREBASE_SERVICE_ACCOUNT_JSON` environment variable.

The Render service was configured to receive the Firebase service-account JSON through its environment variables, avoiding the need to include the credential file in the deployed container or repository.

### Production Verification

The deployed API was tested using its hosted HTTPS address.

Testing confirmed that:

- The Render service successfully started the Docker container.
- The API was accessible through its public HTTPS endpoint.
- The application could connect to Firebase and Firestore.
- API requests returned successful HTTP responses.

### Android Integration

The Android application was configured to use the deployed Render API address instead of relying on a locally running API instance.

Communication between the Android application and the hosted API was tested successfully.

### Final Deployment Status

**Render deployment: SUCCESSFUL**

The StudyHub API is deployed and operational on Render. Local Docker testing, production-style Firebase credential loading, hosted API testing and Android-to-API integration have been completed.

Author: Tameez Lambat

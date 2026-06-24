# Backend

Ktor REST API for the Android client. The backend is ready for PostgreSQL and mirrors the current mobile DTO contracts: auth, users, news, schedule, grades, attendance sessions, attendance records, student history and attendance summary.

## Stack

- Kotlin/JVM 17
- Ktor server
- PostgreSQL 16
- HikariCP
- JWT authentication

## Local Run

1. Start PostgreSQL:

```powershell
docker compose up -d postgres
```

2. Run the backend:

```powershell
.\gradlew.bat :backend:run
```

3. Check health:

```powershell
curl http://localhost:8080/api/health
```

The server starts on `http://localhost:8080` and exposes the client API under `/api`.

## Default Database Settings

- `DB_HOST=localhost`
- `DB_PORT=5432`
- `DB_NAME=universityapp`
- `DB_USER=universityapp`
- `DB_PASSWORD=universityapp`
- `APP_PORT=8080`
- `JWT_SECRET=dev-universityapp-secret-change-me`
- `JWT_ISSUER=universityapp-backend`
- `JWT_AUDIENCE=universityapp-mobile`
- `JWT_REALM=universityapp-api`
- `JWT_EXPIRES_IN_HOURS=24`

For production-like testing, set `JWT_SECRET` to a long random value before starting the backend.

## Android Integration

The Android app uses `DataSourceProvider` and can switch between in-memory demo data and the REST API without UI changes.

Default emulator URL:

```text
http://10.0.2.2:8080/api/
```

Build with local in-memory data:

```powershell
.\gradlew.bat :app:assembleDebug
```

Build with backend data:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true
```

Build with a custom API URL:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true -PapiBaseUrl="http://10.0.2.2:8080/api/"
```

If you run the app on a real phone, replace `10.0.2.2` with the computer IP address in the same network:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true -PapiBaseUrl="http://192.168.1.10:8080/api/"
```

## Demo Accounts

- Student: `alice@student.edu` / `password`
- Student: `petr@student.edu` / `password`
- Teacher: `bob@teacher.edu` / `password`
- Teacher: `elena@teacher.edu` / `password`
- News editor: `news@univ.edu` / `news123`

## Implemented API

- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET /api/users/{id}`
- `GET /api/students?group=CS-101`
- `GET /api/news`
- `POST /api/news`
- `PUT /api/news/{id}`
- `DELETE /api/news/{id}`
- `GET /api/schedules?group=CS-101`
- `POST /api/schedules`
- `PUT /api/schedules/{id}`
- `DELETE /api/schedules/{id}`
- `GET /api/grades?studentId=1`
- `POST /api/grades?studentId=1`
- `PUT /api/grades/{id}?studentId=1`
- `DELETE /api/grades/{id}?studentId=1`
- `POST /api/attendance/sessions`
- `GET /api/attendance/sessions/{id}`
- `GET /api/attendance/sessions/{id}/records`
- `POST /api/attendance/sessions/{id}/records`
- `POST /api/attendance/sessions/{id}/close`
- `GET /api/attendance/history?studentId=1`
- `GET /api/attendance/summary?studentId=1`

## Reset Seed Data

Seed data is inserted only when the `users` table is empty. To recreate the demo database:

```powershell
docker compose down -v
docker compose up -d postgres
.\gradlew.bat :backend:run
```

## Diploma Notes

The implementation keeps the Android UI independent from the data source:

- repositories depend on interfaces from `data/source`;
- in-memory and remote data sources implement the same contracts;
- DTOs match the backend API shape;
- attendance session flow uses backend-ready IDs, statuses and payload fields;
- QR payload is structured and versioned for future server signature validation.

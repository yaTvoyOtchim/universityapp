# Подключение приложения к базе данных и backend

Документ описывает, как перевести Android-приложение с демонстрационных in-memory данных на PostgreSQL через готовый Ktor backend.

## Что уже готово

- Android UI работает через репозитории и интерфейсы источников данных.
- Есть две реализации источников данных: локальная in-memory и удаленная через Retrofit.
- Backend реализует REST API для авторизации, пользователей, новостей, расписания, оценок и посещаемости.
- PostgreSQL-схема создается автоматически при запуске backend.
- Seed-данные соответствуют демо-пользователям приложения.
- Attendance flow готов к серверному хранению: сессии, отметки, статусы, история и расчет процента.

## 1. Запуск PostgreSQL

Из корня проекта:

```powershell
docker compose up -d postgres
```

Проверить контейнер:

```powershell
docker ps
```

По умолчанию используются параметры:

```text
DB_HOST=localhost
DB_PORT=5432
DB_NAME=universityapp
DB_USER=universityapp
DB_PASSWORD=universityapp
```

## 2. Запуск backend

```powershell
.\gradlew.bat :backend:run
```

Проверка:

```powershell
curl http://localhost:8080/api/health
```

Ожидаемый ответ:

```json
{"status":"ok"}
```

## 3. Сборка Android-приложения с backend

Для Android Emulator:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true -PapiBaseUrl="http://10.0.2.2:8080/api/"
```

Для реального телефона в одной Wi-Fi сети:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true -PapiBaseUrl="http://IP_КОМПЬЮТЕРА:8080/api/"
```

Пример:

```powershell
.\gradlew.bat :app:assembleDebug -PuseRemoteData=true -PapiBaseUrl="http://192.168.1.10:8080/api/"
```

Если backend не нужен, обычная сборка оставляет локальные демонстрационные данные:

```powershell
.\gradlew.bat :app:assembleDebug
```

## 4. Демо-аккаунты

```text
alice@student.edu / password
petr@student.edu / password
maria@student.edu / password
ivan@student.edu / password
bob@teacher.edu / password
elena@teacher.edu / password
news@univ.edu / news123
```

## 5. Как работает переключение источника данных

В `app/build.gradle.kts` есть параметры:

```kotlin
buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
buildConfigField("Boolean", "USE_REMOTE_DATA", useRemoteData.toString())
```

`DataSourceProvider` выбирает источник:

- `USE_REMOTE_DATA=false` - локальные данные в памяти;
- `USE_REMOTE_DATA=true` - REST API backend.

UI и ViewModel при этом не меняются, потому что работают через `AuthRepository`, `NewsRepository`, `ScheduleRepository`, `GradesRepository` и `AttendanceRepository`.

## 6. Сброс базы

Если нужно заново получить seed-данные:

```powershell
docker compose down -v
docker compose up -d postgres
.\gradlew.bat :backend:run
```

## 7. Что можно улучшить после защиты

- Заменить хранение паролей на BCrypt.
- Добавить refresh-token flow.
- Подписывать QR payload на backend.
- Добавить роли администратора и деканата.
- Добавить миграции через Flyway или Liquibase.
- Добавить интеграционные тесты Ktor API.

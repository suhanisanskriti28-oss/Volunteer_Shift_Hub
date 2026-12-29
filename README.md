# Volunteer Shift Hub
(Lab 03)

A Spring Boot REST API for managing **Organizer Profiles** and **Volunteer Shifts**, extended in Lab 03 with Jakarta Bean Validation, database-level pagination, custom domain exceptions, and centralised error handling.

---

## 1. Project Overview

Volunteer Shift Hub solves the problem of coordinating community volunteer opportunities by giving organizer groups a structured backend to publish, categorize, and update shift listings. Organizations register an organizer profile and manage volunteer shifts owned by that profile.

### Key Features

- **Organizer & Shift Management**: Full create, read, replace (`PUT`), and partial update (`PATCH`) workflows for organizer profiles and volunteer shifts.
- **Case-Insensitive Tag Search**: Search organizers by `causes` and shifts by `causeTags` using exact, case-insensitive matching.
- **Database-Level Pagination**: Paginated collection endpoints (`page`, `size`) sorted by `id` ascending.
- **Strict Input Validation & Error Handling**: Jakarta Bean Validation on request bodies, path IDs, and query parameters with consistent JSON `ErrorResponse` payloads.

---

## 2. Technologies & Dependencies

- **Java**: 17 (compiled with `--release 17`)
- **Spring Boot**: 4.2.1
- **Spring Web MVC** (`spring-boot-starter-webmvc`)
- **Spring Data JPA / Hibernate** (`spring-boot-starter-data-jpa`)
- **Spring Boot Validation** (`spring-boot-starter-validation`)
- **PostgreSQL Driver** (`org.postgresql:postgresql`, PostgreSQL 18.7)
- **Maven Wrapper** (`./mvnw`)
- **Testing**: JUnit 5, Spring Boot Test, MockMvc

---

## 3. Prerequisites & Database Setup

- Java 17+ (JDK 17 or higher) and Maven (or the included `./mvnw` Maven Wrapper)
- PostgreSQL 18.7 running on `localhost:5432`
- Create both the development and isolated test databases:
  ```sql
  CREATE DATABASE volunteer_shift_hub;
  CREATE DATABASE volunteer_shift_hub_test;
  ```

### Environment Variable Configuration

Both [src/main/resources/application.properties](src/main/resources/application.properties) and [src/test/resources/application.properties](src/test/resources/application.properties) read the database password from `DB_PASSWORD` (no hardcoded credentials).

Use [.env.example](.env.example) as a reference template for required environment variables. Export `DB_PASSWORD` in your shell before running the application or tests (never commit a `.env` file or real passwords):

```bash
export DB_PASSWORD=your_postgresql_password
```

---

## 4. How to Run the Project

```bash
export DB_PASSWORD=your_postgresql_password
./mvnw spring-boot:run
```

Once started, access the API locally at `http://localhost:8080` (for example, `GET http://localhost:8080/api/profiles`).

If port `8080` is already in use:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Importing the Postman Collection

1. Open Postman and click **Import**.
2. Select [postman_collection.json](postman_collection.json) from the project root.
3. Ensure the `baseUrl` collection variable matches your running server (`http://localhost:8080` by default).

---

## 5. Project Folder Structure

```text
edu.sst.volunteershifthub
├── VolunteerShiftHubApplication.java
├── controller
│   ├── OrganizerProfileController.java
│   └── VolunteerShiftController.java
├── dto
│   ├── ErrorResponse.java
│   ├── OrganizerProfileCreateRequest.java
│   ├── OrganizerProfilePageResponse.java
│   ├── OrganizerProfilePatchRequest.java
│   ├── OrganizerProfileReplaceRequest.java
│   ├── OrganizerProfileResponse.java
│   ├── VolunteerShiftCreateRequest.java
│   ├── VolunteerShiftPageResponse.java
│   ├── VolunteerShiftPatchRequest.java
│   ├── VolunteerShiftReplaceRequest.java
│   └── VolunteerShiftResponse.java
├── entity
│   ├── OrganizerProfile.java
│   └── VolunteerShift.java
├── exception
│   ├── DuplicateOrganizerProfileEmailException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidRequestException.java
│   ├── OrganizerProfileNotFoundException.java
│   └── VolunteerShiftNotFoundException.java
├── repository
│   ├── OrganizerProfileRepository.java
│   └── VolunteerShiftRepository.java
└── service
    ├── OrganizerProfileService.java
    └── VolunteerShiftService.java
```

---

## 6. API Endpoints (All 13 Endpoints)

### Organizer Profiles (`/api/profiles`)

| HTTP | Endpoint | Java Method | Description |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | Create a new organizer profile (`201`) |
| `GET` | `/api/profiles?page=0&size=10` | `findAll` | List organizer profiles (paginated, sorted by `id` ASC) |
| `GET` | `/api/profiles/{id}` | `findById` | Retrieve organizer profile by positive ID |
| `PUT` | `/api/profiles/{id}` | `replace` | Replace organizer profile |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partially update organizer profile |
| `GET` | `/api/profiles/search?tag=environment&page=0&size=10` | `searchByTag` | Search organizers by exact cause tag (paginated, case-insensitive) |

### Volunteer Shifts (`/api/listings`)

| HTTP | Endpoint | Java Method | Description |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | Create a new volunteer shift under an existing organizer (`201`) |
| `GET` | `/api/listings?page=0&size=10` | `findAll` | List volunteer shifts (paginated, sorted by `id` ASC) |
| `GET` | `/api/listings/{id}` | `findById` | Retrieve volunteer shift by positive ID |
| `PUT` | `/api/listings/{id}` | `replace` | Replace volunteer shift |
| `PATCH` | `/api/listings/{id}` | `patch` | Partially update volunteer shift |
| `GET` | `/api/listings/search?tag=cleanup&page=0&size=10` | `searchByTag` | Search shifts by exact cause tag (paginated, case-insensitive) |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | `findByOwnerId` | Retrieve shifts owned by an existing organizer (paginated) |

---

## 7. Validation Rules

- **Organization name / shift title**: Required, nonblank, `2–100` characters after trimming.
- **Contact email**: Required, valid email, max `254` characters.
- **Mission / description**: Required, nonblank, `5–1000` characters after trimming.
- **Causes / causeTags**: Required array on `POST`/`PUT`, `0–10` elements; each tag must be nonblank and `1–40` characters after trimming.
- **Owner ID**: Required on `POST`/`PUT` for shifts, positive integer (`> 0`).
- **Path IDs (`id`, `ownerId`)**: Must be positive integers (`> 0`).
- **Search `tag`**: Mandatory query parameter, nonblank, `1–40` characters after trimming.

---

## 8. PATCH Semantics

- Omitted fields remain unchanged.
- Empty PATCH body `{}` is accepted as a valid no-op (`200 OK`).
- Explicit `null` for required fields (`organizationName`, `email`, `mission`, `causes`, `title`, `description`, `causeTags`, `ownerId`) is rejected with `400 Bad Request` and leaves the stored record unchanged.
- Empty array `[]` for `causes` or `causeTags` clears the tags.

---

## 9. Pagination & Sample Responses

Every collection endpoint accepts:
- `page`: default `0`, minimum `0`
- `size`: default `10`, range `1–100`

Results are paginated at the database level via Spring Data JPA `Pageable` and sorted by `id` ascending. When there are no matches, `totalElements` is `0`, `totalPages` is `0`, and both `first` and `last` are `true`.

### Paginated Response Example (`GET /api/profiles?page=0&size=10`)

```json
{
  "content": [
    {
      "id": 1,
      "organizationName": "River Cleanup Collective",
      "email": "river-team@example.test",
      "mission": "Organizes riverside cleanups",
      "causes": ["environment"]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

---

## 10. Error Response Structure & Status Codes

All errors return a consistent JSON `ErrorResponse`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "organizationName": "Organization name must be between 2 and 100 characters"
  }
}
```

| Situation | HTTP Status |
|---|---|
| Successful creation | `201 Created` |
| Successful reads and updates | `200 OK` |
| Validation failure, malformed JSON, wrong type, missing parameter, invalid ID | `400 Bad Request` |
| Missing organizer profile, missing shift, or unknown owner | `404 Not Found` |
| Unsupported HTTP method | `405 Method Not Allowed` |
| Duplicate organizer email (case-insensitive) | `409 Conflict` |
| Unsupported media type | `415 Unsupported Media Type` |
| Unexpected internal error (`message: "Internal server error"`, `errors: {}`) | `500 Internal Server Error` |

---

## 11. Testing Instructions

Run the full test suite against the isolated `volunteer_shift_hub_test` database:

```bash
export DB_PASSWORD=your_postgres_password
./mvnw clean
./mvnw test
./mvnw package
```

See [postman_collection.json](postman_collection.json) for example requests covering all 13 endpoints, pagination, and validation/error cases.

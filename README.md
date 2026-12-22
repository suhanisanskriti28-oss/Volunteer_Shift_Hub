# Volunteer Shift Hub (Lab 02)

A Spring Boot REST API for managing **Organizer Profiles** and their **Volunteer Shifts**, backed by PostgreSQL and Spring Data JPA.

---

## 1. Project Overview

Volunteer Shift Hub allows organizations to register organizer profiles and publish volunteer shift listings under those profiles. Each shift belongs to exactly one existing organizer profile, and both organizers and shifts can be searched by cause tags (case-insensitively).

---

## 2. Technology Stack

- **Java**: 17 (compiled with `--release 17` on Java 24)
- **Spring Boot**: 4.2.1
- **Spring Web MVC**: REST controllers and JSON serialization
- **Spring Data JPA / Hibernate**: ORM and PostgreSQL persistence
- **Spring Boot Validation**: Bean Validation (`@NotBlank`, `@NotNull`, `@Email`, `@Size`)
- **PostgreSQL**: 18.7
- **Build Tool**: Maven (`./mvnw`)
- **Testing**: JUnit 5 + Spring Boot Test + MockMvc

---

## 3. Prerequisites

- Java 17+ (JDK 24 installed locally, Maven compiler release configured to 17)
- PostgreSQL 18.7 (running on `localhost:5432`)
- Maven Wrapper (`./mvnw`, included in the repository)

---

## 4. Installation & PostgreSQL Database Setup

1. Clone or open the project directory:
   ```bash
   cd volunteershifthub
   ```
2. Create the PostgreSQL databases (development and isolated test database):
   ```sql
   CREATE DATABASE volunteer_shift_hub;
   CREATE DATABASE volunteer_shift_hub_test;
   ```
3. Configure `src/main/resources/application.properties` (already configured for `volunteer_shift_hub`):
   ```properties
   spring.application.name=Volunteer Shift Hub

   spring.datasource.url=jdbc:postgresql://localhost:5432/volunteer_shift_hub
   spring.datasource.username=postgres
   spring.datasource.password=${DB_PASSWORD}

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   ```

### Environment Variable Configuration

If using `${DB_PASSWORD}` in `application.properties`, export it before starting the application:

```bash
export DB_PASSWORD=your_postgres_password
```

*(Note: `src/test/resources/application.properties` points to `volunteer_shift_hub_test` with `ddl-auto=create-drop` so running tests never modifies your development data in `volunteer_shift_hub`.)*

---

## 5. How to Run the Application

```bash
./mvnw spring-boot:run
```

If port `8080` is already in use, you can specify another port:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

---

## 6. Project Folder Structure

```text
edu.sst.volunteershifthub
├── VolunteerShiftHubApplication.java
├── controller
│   ├── OrganizerProfileController.java
│   └── VolunteerShiftController.java
├── dto
│   ├── OrganizerProfileCreateRequest.java
│   ├── OrganizerProfilePatchRequest.java
│   ├── OrganizerProfileReplaceRequest.java
│   ├── OrganizerProfileResponse.java
│   ├── VolunteerShiftCreateRequest.java
│   ├── VolunteerShiftPatchRequest.java
│   ├── VolunteerShiftReplaceRequest.java
│   └── VolunteerShiftResponse.java
├── entity
│   ├── OrganizerProfile.java
│   └── VolunteerShift.java
├── exception
│   ├── ApiError.java
│   ├── DuplicateEmailException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidRequestException.java
│   └── ResourceNotFoundException.java
├── repository
│   ├── OrganizerProfileRepository.java
│   └── VolunteerShiftRepository.java
└── service
    ├── OrganizerProfileService.java
    └── VolunteerShiftService.java
```

---

## 7. Entity Relationship & DTO Decisions

### Entity Relationship

- `OrganizerProfile` (`organizer_profile`) has a `@OneToMany(mappedBy = "owner")` relationship with `VolunteerShift` (`volunteer_shift`).
- `VolunteerShift` has a `@ManyToOne(fetch = FetchType.LAZY)` relationship with `OrganizerProfile` via `@JoinColumn(name = "owner_id", nullable = false)`.
- `causes` (`organizer_causes`) and `causeTags` (`volunteer_shift_tags`) are stored using `@ElementCollection`.

### DTO Decisions

- **No direct entity exposure**: Controllers never accept or return JPA entities. This prevents clients from supplying generated `id` values on creation and avoids recursive JSON serialization between `OrganizerProfile.shifts` and `VolunteerShift.owner`.
- **Separate Create / Replace / Patch / Response DTOs**:
  - `CreateRequest` validates required fields for `POST`.
  - `ReplaceRequest` represents the complete editable state for `PUT`.
  - `PatchRequest` tracks which fields were supplied in the JSON payload for `PATCH`.
  - `VolunteerShiftResponse` returns `ownerId` instead of embedding the entire `OrganizerProfile` object.

---

## 8. API Endpoints (All 13 Endpoints)

### Organizer Profiles (`/api/profiles`)

| HTTP | Endpoint | Java Method | Description |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | Create a new organizer profile |
| `GET` | `/api/profiles` | `findAll` | List all organizer profiles |
| `GET` | `/api/profiles/{id}` | `findById` | Retrieve an organizer profile by ID |
| `PUT` | `/api/profiles/{id}` | `replace` | Replace an organizer profile |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partially update an organizer profile |
| `GET` | `/api/profiles/search?tag=environment` | `searchByTag` | Search organizers by exact cause tag (case-insensitive) |

### Volunteer Shifts (`/api/listings`)

| HTTP | Endpoint | Java Method | Description |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | Create a new volunteer shift under an existing organizer |
| `GET` | `/api/listings` | `findAll` | List all volunteer shifts |
| `GET` | `/api/listings/{id}` | `findById` | Retrieve a volunteer shift by ID |
| `PUT` | `/api/listings/{id}` | `replace` | Replace a volunteer shift |
| `PATCH` | `/api/listings/{id}` | `patch` | Partially update a volunteer shift |
| `GET` | `/api/listings/search?tag=cleanup` | `searchByTag` | Search shifts by exact cause tag (case-insensitive) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | Retrieve all shifts owned by an existing organizer |

---

## 9. Sample Request and Response JSON

### Create OrganizerProfile (`POST /api/profiles`)

**Request:**
```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

### Create VolunteerShift (`POST /api/listings`)

**Request:**
```json
{
  "title": "Riverside Sorting Shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "title": "Riverside Sorting Shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

---

## 10. HTTP Status Codes

| Situation | HTTP Status |
|---|---|
| Successful creation | `201 Created` |
| Successful reads and updates | `200 OK` |
| Invalid input / validation error / explicit null on required PATCH field | `400 Bad Request` |
| Missing organizer, missing shift, or unknown owner | `404 Not Found` |
| Duplicate contact email (case-insensitive) | `409 Conflict` |

---

## 11. PUT, PATCH, and Explicit-Null Handling

- **`PUT` (Replace)**: Replaces the full editable state of the resource while preserving its generated `id`. Any omitted optional field (such as `mission`, `description`, `causes`, or `causeTags`) is reset (`null` for text, empty set `[]` for tags).
- **`PATCH` (Partial Update)**: Only updates fields that are present in the JSON request body. Omitted fields remain unchanged.
- **Explicit-Null Handling in `PATCH`**:
  - Each `PatchRequest` DTO tracks whether a field's setter was invoked during JSON deserialization (`*Specified` flags).
  - **Optional fields** (`mission`, `description`): An explicit `null` clears the stored value to `null`.
  - **Tag collections** (`causes`, `causeTags`): An explicit `null` clears the collection to an empty set `[]`.
  - **Required fields** (`organizationName`, `email`, `title`, `ownerId`): An explicit `null` (or blank string for text fields) is rejected with `400 Bad Request`.

---

## 12. How to Run Tests

Run the full test suite (runs against the isolated `volunteer_shift_hub_test` PostgreSQL database):

```bash
./mvnw test
```

---

## 13. Verification Results

- **Maven Compilation (`./mvnw test-compile`)**: Passed (`BUILD SUCCESS`, 22 main source files compiled).
- **Integration Tests (`./mvnw test`)**: All 5 test methods passed (`Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`), covering organizer/shift CRUD, PUT/PATCH semantics, explicit-null handling, case-insensitive tag searches, empty searches, validation errors (400), missing records/owners (404), duplicate emails (409), and persistence verification.
- **Live PostgreSQL Verification**: Verified live startup against PostgreSQL 18.7 (`volunteer_shift_hub`) and tested the complete sample workflow (`River Cleanup Collective` + `Riverside Sorting Shift`, tag searches, and by-owner listing).

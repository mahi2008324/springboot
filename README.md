# DevConnect API (Group B), Lab 01

Spring Boot REST API with two modules, **Developer** and **Project**. Every endpoint goes from an HTTP request through a request DTO, the service, and a JPA repository to PostgreSQL, and returns a response DTO. No JPA entity is accepted or returned by a controller.

**Group:** B (starter: `github.com/ayushsharmasst/DevConnectGroupB`)

## Tech stack

Java 17+, Spring Boot 4.1.2 (Web MVC, Data JPA / Hibernate), PostgreSQL, Maven wrapper.

## Project structure

```
com.devconnect.DevConnect
├── controller/   DeveloperController, ProjectController, HealthController   (HTTP in/out only)
├── dto/
│   ├── developer/  DeveloperRequest, DeveloperPatchRequest, DeveloperResponse, DeveloperSummary
│   └── project/    CreateProjectRequest, UpdateProjectRequest, ProjectPatchRequest, ProjectResponse
├── service/      DeveloperService, ProjectService (+ Impl/)   business rules, transactions
├── mapper/       DeveloperMapper, ProjectMapper                 DTO <-> entity conversion
├── repository/   DeveloperRepository, ProjectRepository         Spring Data JPA
├── model/        Developer, Project, ProjectStatus              JPA entities
└── exception/    ResourceNotFoundException (404), DuplicateResourceException (409),
                  InvalidRequestException (400), mapped through @ResponseStatus
```

### Data model

- `developers`: one row per developer. `skills` is an `@ElementCollection` stored in the `developer_skills` table.
- `projects`: one row per project. `techStack` is stored in the `project_tech_stack` table.
- **Relationship:** `Project.owner` is `@ManyToOne` to `Developer` (FK `projects.owner_id`). One developer owns many projects. The link is one-way, so `Developer` has no project list and the JSON can't loop back on itself. A developer's projects are loaded with `ProjectRepository.findByOwnerDeveloperIdOrderByProjectIdAsc`.

## Setup

### 1. Database

Create a PostgreSQL database and user. Use psql or pgAdmin:

```sql
CREATE USER devconnect_b WITH PASSWORD '<your-password>';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

You can also use Docker:

```bash
docker run -d --name devconnect-b-pg -p 5432:5432 \
  -e POSTGRES_DB=devconnectB -e POSTGRES_USER=devconnect_b -e POSTGRES_PASSWORD=<your-password> \
  -v devconnect-b-data:/var/lib/postgresql/data postgres:16
```

Hibernate creates and updates the tables on startup (`ddl-auto=update`).

### 2. Credentials (not committed)

`application.properties` reads the connection details from environment variables:

| Variable      | Required | Default                                       |
|---------------|----------|-----------------------------------------------|
| `DB_PASSWORD` | yes      | none                                          |
| `DB_USERNAME` | no       | `devconnect_b`                                |
| `DB_URL`      | no       | `jdbc:postgresql://localhost:5432/devconnectB`|

### 3. Run

```bash
# macOS / Linux / Git Bash
export DB_PASSWORD=<your-password>
./mvnw spring-boot:run
```

```powershell
# Windows PowerShell
$env:DB_PASSWORD = "<your-password>"
.\mvnw.cmd spring-boot:run
```

In IntelliJ, add `DB_PASSWORD` under Run Configuration → Environment variables. Check that the app is running with `GET http://localhost:8080/health`.

> **Windows / India timezone note:** if startup fails with `FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"`, the JVM is sending a legacy timezone name that newer PostgreSQL versions reject. Start the app with `-Duser.timezone=Asia/Kolkata`. For example, add it to IntelliJ's VM options, or run `./mvnw spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=Asia/Kolkata"`.

## Endpoints

Base URL: `http://localhost:8080`

### Developer: `/api/v1/developers`

| Method | Path                               | Body                    | Success          | Errors        |
|--------|------------------------------------|-------------------------|------------------|---------------|
| POST   | `/api/v1/developers`               | `DeveloperRequest`      | 201 + Developer  | 400, 409      |
| GET    | `/api/v1/developers`               | none                    | 200 + list       | none          |
| GET    | `/api/v1/developers/{id}`          | none                    | 200 + Developer  | 404           |
| PUT    | `/api/v1/developers/{id}`          | `DeveloperRequest`      | 200 + Developer  | 400, 404, 409 |
| PATCH  | `/api/v1/developers/{id}`          | `DeveloperPatchRequest` | 200 + Developer  | 400, 404, 409 |
| GET    | `/api/v1/developers/search?skill=` | none                    | 200 + list       | 400 (blank)   |
| GET    | `/api/v1/developers/{id}/projects` | none                    | 200 + projects   | 404           |

### Project: `/api/v1/projects`

| Method | Path                                      | Body                   | Success        | Errors                        |
|--------|-------------------------------------------|------------------------|----------------|-------------------------------|
| POST   | `/api/v1/projects`                        | `CreateProjectRequest` | 201 + Project  | 400, 404 (owner), 409         |
| GET    | `/api/v1/projects`                        | none                   | 200 + list     | none                          |
| GET    | `/api/v1/projects/{id}`                   | none                   | 200 + Project  | 404                           |
| PUT    | `/api/v1/projects/{id}`                   | `UpdateProjectRequest` | 200 + Project  | 400, 404, 409                 |
| PATCH  | `/api/v1/projects/{id}`                   | `ProjectPatchRequest`  | 200 + Project  | 400, 404, 409                 |
| GET    | `/api/v1/projects/search?skill=`          | none                   | 200 + list     | 400 (blank)                   |
| GET    | `/api/v1/projects/developer/{developerId}`| none                   | 200 + list     | 404 (unknown developer)       |

Both projects-by-developer routes return the same result.

Errors use Spring Boot's default JSON error body, which includes a `message`, for example `{"status":404,"error":"Not Found","message":"Developer not found with id 999", ...}`.

## Request and response fields

### Developer

**`DeveloperRequest`** is used for both POST (create) and PUT (full update), because the two contracts are identical.

| Field               | Type     | Rules                                                     |
|---------------------|----------|-----------------------------------------------------------|
| `name`              | string   | **required**, non-blank                                   |
| `email`             | string   | **required**, unique (case-insensitive, stored lowercase) |
| `phoneNumber`       | string   | **required**, unique                                      |
| `bio`               | string   | **required**, non-blank                                   |
| `city`              | string   | optional                                                  |
| `skills`            | string[] | optional; trimmed, blanks and duplicates removed          |
| `linkedInUrl`       | string   | optional, unique                                          |
| `githubUrl`         | string   | optional, unique                                          |
| `yearsOfExperience` | number   | optional                                                  |

**PUT replaces the whole profile:** an optional field that is left out or set to `null` is cleared (`skills` becomes `[]`). The ID and `createdAt` are never changed.

**`DeveloperPatchRequest`** has the same fields, all optional.

- A field you leave out stays unchanged.
- **An explicit `null` is treated like a missing field and leaves the value unchanged.** PATCH never clears a value. Use PUT to clear an optional field.
- A blank string for a required field (`name`, `email`, `phoneNumber`, `bio`) returns 400.
- `skills`, when sent, **replaces** the whole list. `[]` removes all skills.
- The uniqueness rules still apply and ignore the developer being updated, so re-sending your own email doesn't cause a conflict.

**`DeveloperResponse`**: `developerId, name, email, phoneNumber, bio, city, skills, linkedInUrl, githubUrl, yearsOfExperience, createdAt, updatedAt`. It contains no projects.

**`DeveloperSummary`**: `developerId, name`. This bounded view is embedded in project responses.

### Project

**`CreateProjectRequest`** (POST)

| Field           | Type     | Rules                                                                  |
|-----------------|----------|------------------------------------------------------------------------|
| `title`         | string   | **required**; unique per owner (case-insensitive), otherwise 409       |
| `ownerId`       | number   | **required**; must be an existing developer, otherwise 404             |
| `description`   | string   | optional                                                               |
| `repositoryUrl` | string   | optional                                                               |
| `status`        | enum     | optional: `PLANNED` (default), `IN_PROGRESS`, `COMPLETED`, `ON_HOLD`   |
| `techStack`     | string[] | optional; searched by `/projects/search`                               |

**`UpdateProjectRequest`** (PUT): `title` (required), `status` (required), `description`, `repositoryUrl`, `techStack`. Optional fields that are left out are cleared. There is **no `ownerId`**: the owner is set when the project is created and kept on every update, just like the ID and `createdAt`. Because of that difference, create and update use separate DTOs.

**`ProjectPatchRequest`** (PATCH): the same fields as PUT, all optional. The rules match Developer PATCH: a missing field or an explicit `null` leaves the value unchanged, and `techStack` replaces the list when sent.

**`ProjectResponse`**: `projectId, title, description, repositoryUrl, status, techStack, owner {developerId, name}, createdAt, updatedAt`.

### Search behaviour

- `skill` is a required query parameter. It matches whole skill names exactly, ignoring case: `java` matches `Java` but not `JavaScript`.
- A skill that matches nothing returns `200 []`. A blank skill returns 400.
- The searches are JPQL queries that `JOIN` the skill collection and use `SELECT DISTINCT`, so a record never appears twice.

## Repository queries

| Repository            | Method                                                    | Kind                     |
|-----------------------|-----------------------------------------------------------|--------------------------|
| `DeveloperRepository` | `findById`, `findAll(Sort)`, `saveAndFlush`, `existsById` | JpaRepository built-ins  |
|                       | `existsByEmail / PhoneNumber / LinkedInURL / GithubInURL` | derived (create)         |
|                       | `existsBy…AndDeveloperIdNot`                              | derived (update)         |
|                       | `findBySkill(skill)`                                      | JPQL, `DISTINCT` + `JOIN d.skills` |
| `ProjectRepository`   | `findById`, `findAll(Sort)`, `saveAndFlush`               | JpaRepository built-ins  |
|                       | `findByOwnerDeveloperIdOrderByProjectIdAsc`               | derived, uses the relationship |
|                       | `existsByOwnerDeveloperIdAndTitleIgnoreCase[AndProjectIdNot]` | derived (duplicate rule) |
|                       | `findBySkill(skill)`                                      | JPQL, `DISTINCT` + `JOIN p.techStack` |

## Checks performed

I ran these against a local PostgreSQL 16 database with the request collection in [`postman/DevConnect-GroupB.postman_collection.json`](postman/DevConnect-GroupB.postman_collection.json). Import it into Postman. It uses `baseUrl`, `developerId`, `developerId2` and `projectId` variables, and the create requests save the returned IDs.

**Developer**
- [x] POST creates a developer (201). The response has an ID and timestamps and no unintended fields.
- [x] GET by ID returns it (200). GET all lists it.
- [x] PUT replaces the profile. Optional fields left out are cleared, and the ID and `createdAt` stay the same.
- [x] PATCH `{"city": "..."}` changes only the city. All other fields stay the same, and `updatedAt` changes.
- [x] PATCH with `"bio": null` leaves the bio unchanged.
- [x] Search `?skill=java` (different case) matches. `?skill=Cobol` returns `[]`.
- [x] Unknown ID returns 404 on GET, PUT and PATCH.
- [x] A duplicate email or phone on POST returns 409. PATCH to another developer's email returns 409.
- [x] A missing required field (`name`) returns 400.

**Project**
- [x] POST with a valid `ownerId` returns 201, and `owner` is `{developerId, name}`, not a nested entity.
- [x] POST with an unknown `ownerId` returns 404. A duplicate title for the same owner returns 409.
- [x] GET by ID, GET all, PUT (status and techStack replaced, owner kept), PATCH (only the status changes).
- [x] Search by tech-stack skill: a match and a non-match. Each project appears only once.
- [x] `GET /developers/{id}/projects` and `/projects/developer/{id}` return that developer's projects. A developer with no projects gets `[]`, and an unknown developer gets 404.
- [x] Unknown project ID returns 404.

**Persistence**
- [x] I restarted the application and all developers and projects (including skills and tech stacks) were still returned. The rows are also visible in the `developers`, `projects`, `developer_skills` and `project_tech_stack` tables.

## Notes and incomplete work

- Not included, as the lab says they are out of scope: Bean Validation annotations, global exception handling (`@ControllerAdvice`), authentication and pagination. The services check required fields by hand and return 400.
- DELETE endpoints are not part of the lab requirements and are not implemented.
- The starter's `application.properties` had a database password in it. It now comes from `DB_PASSWORD`. That old password is still in the starter's git history, so use a different password locally.

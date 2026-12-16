# DevConnect Lab 01

Taheer Hatia

25BCS10303

2029 Group C

Developer and Project REST APIs for the DevConnect lab. Controllers accept DTO request bodies and return DTO response bodies. Services map them to JPA entities and persist them in PostgreSQL.

## Setup

Install Java 17, Maven (or use the included `./mvnw` wrapper), and PostgreSQL.

The default PostgreSQL database is `devconnectc` on `localhost:5432`. Hibernate uses `ddl-auto=update`. If you already have a database user who owns this database, skip the creation step.

For a fresh setup, run these commands in the **psql** shell as a PostgreSQL administrator. Replace `your_role` with the local role name you want. The password prompt keeps the password out of command history.

```sql
CREATE ROLE your_role LOGIN;
\password your_role
CREATE DATABASE devconnectc OWNER your_role;
```

For local setup, copy `.env.example` to `.env` once and fill in your PostgreSQL credentials. Git ignores `.env`. Spring Boot does not load it automatically, so run these commands from the project root in each new zsh session before starting the app or tests.

```zsh
source ./.env
export DB_USERNAME DB_PASSWORD
```

Alternatively, enter the credentials at the prompts without saving them to disk.

```zsh
read -r 'DB_USERNAME?PostgreSQL username: '
read -rs 'DB_PASSWORD?PostgreSQL password: '
echo
export DB_USERNAME DB_PASSWORD
```

For an IDE, set `DB_USERNAME` and `DB_PASSWORD` in the local run and test configurations. Keep credentials out of Git and shared configurations.

Start the application in the same terminal.

```bash
./mvnw spring-boot:run
```

The API is available at `http://localhost:8080`.

## Developer endpoints

Base path: `/api/v1/developers`

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/developers` | `201` |
| GET | `/api/v1/developers` | `200` |
| GET | `/api/v1/developers/{id}` | `200` |
| PUT | `/api/v1/developers/{id}` | `200` |
| PATCH | `/api/v1/developers/{id}` | `200` |
| GET | `/api/v1/developers/search?skill=Java` | `200` |

Create and response fields:

- Create fields: `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`
- Response fields: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `createdAt`, `updatedAt`

`name`, `email`, `phoneNumber`, `bio`, and `yearsOfExperience` are required by the create DTO. The create endpoint also validates that `yearsOfExperience` is zero or greater and no more than 60.

`skills` is a list of strings, for example:

```json
["Java", "Spring Boot"]
```

Do not send `id`, `createdAt`, or `updatedAt`. The server controls those fields.

Unknown developer IDs return `404`. A duplicate email or phone number returns `409`. Create and full-update required fields are validated by the service: `name`, `email`, `phoneNumber`, and `bio`.

## Project endpoints

Base path: `/api/v1/projects`

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/projects` | `201` |
| GET | `/api/v1/projects` | `200` |
| GET | `/api/v1/projects/{projectId}` | `200` |
| PUT | `/api/v1/projects/{projectId}` | `200` |
| PATCH | `/api/v1/projects/{projectId}` | `200` |
| GET | `/api/v1/projects/search?skill=Java` | `200` |
| GET | `/api/v1/projects/developer/{developerId}` | `200` |

Create and response fields:

- Create fields: `projectTitle`, `projectDescription`, `projectOwnerId`, `skills`, `gitHubUrl`, `memberIds`
- Response fields: `projectId`, `projectTitle`, `projectDescription`, `projectOwnerId`, `skills`, `gitHubUrl`, `memberIds`, `projectCreatedAt`

The project owner and membership developers are represented by IDs, not entity graphs.

Do not send `projectId` or `projectCreatedAt`. The server controls those fields.

Unknown project or developer IDs return `404`. `projects/developer/{developerId}` verifies that the developer exists, then returns projects where the developer is the owner or a member.

## PUT and PATCH

PUT replaces the writable fields in the full-update DTO. Existing IDs and server-managed timestamps are preserved.

PATCH changes only fields whose JSON value is not `null`. Omitted fields and explicit `null` values leave the stored value unchanged. An explicit list value, including an empty list, replaces the stored list.

For `skills`, `memberIds`, and other list fields, a list is a real PATCH value and can remove existing list entries by sending `[]`.

## Status codes

- `200 OK`: successful retrieval or update
- `201 Created`: successful creation
- `400 Bad Request`: required field missing or invalid
- `404 Not Found`: developer or project not found
- `409 Conflict`: developer email or phone number already in use

## Verification performed

The Maven unit suite passed:

```bash
./mvnw clean test
```

Live API checks passed for:

- Developer and project create, retrieve, and list
- Full and partial updates
- Preserving untouched fields during PATCH
- Matching and nonmatching skill searches
- Projects owned or joined by a developer
- Unknown IDs
- Duplicate developer email or phone conflict
- Persistence across application restart
- DTO JSON without recursive entity relationships or unintended fields

The `devconnect-postman.json` file is included as a Postman collection.

# DevConnect API — Lab 01

**Group:** Group A (`github.com/ayushsharmasst/DevConnect-2` starter)

## Setup & Database Instructions

1. **PostgreSQL**: Ensure PostgreSQL is running locally on port `5432` and create the `devconnect` database:
   ```sql
   CREATE DATABASE devconnect;
   ```
2. **Environment Variables**: Database credentials are not committed to the repository. Set `DB_PASSWORD` before running:
   ```bash
   export DB_PASSWORD=your_postgres_password
   ```
3. **Run the Application** (Java 24):
   ```bash
   ./mvnw spring-boot:run
   ```
   The server starts on `http://localhost:8080`.

---

## API Endpoints

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer | `201 Created`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill name (case-insensitive) | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of a developer | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200 OK`, `404 Not Found`, `409 Conflict` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201 Created`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by tech stack skill name (case-insensitive) | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/developers/{id}` | Retrieve projects owned by or including a developer | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update of a project | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK`, `404 Not Found`, `409 Conflict` |

---

## Request / Response DTO Contracts

### Developer DTOs
- **`CreateDeveloperRequestDTO` / `UpdateDeveloperRequestDTO`**:
  - `name` (String, required), `email` (String, required, unique), `phoneNumber` (String, required E.164, unique), `bio` (String, required), `skills` (`List<String>` skill names, optional), `linkedInURL` (String URL, optional), `gitHubURL` (String URL, optional).
- **`PatchDeveloperRequestDTO`**:
  - All fields optional. **Omitted fields** remain unchanged.
  - **Explicit `null` handling**: Optional fields (`linkedInURL`, `gitHubURL`) are cleared to `null`; `skills: null` clears the skill list; `null` on required non-null fields (`name`, `email`, `phoneNumber`, `bio`) is ignored.
- **`DeveloperResponseDTO`**:
  - `developerId`, `name`, `email`, `phoneNumber`, `bio`, `skills` (`List<String>`), `linkedInURL`, `gitHubURL`, `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequestDTO` / `UpdateProjectRequestDTO`**:
  - `projectTitle` (String, required, unique), `description` (String, required), `techStack` (`List<String>` skill names, optional), `ownerId` (Long, required), `githubUrl` (String URL, optional), `members` (`List<{ developerId, role }>` where `role` is `OWNER | ADMIN | MENTOR | CONTRIBUTOR`, optional).
- **`PatchProjectRequestDTO`**:
  - All fields optional. **Omitted fields** remain unchanged.
  - **Explicit `null` handling**: Optional `githubUrl` is cleared to `null`; `techStack: null` or `members: null` clears the collection; `null` on required non-null fields (`projectTitle`, `description`, `ownerId`) is ignored.
- **`ProjectResponseDTO`**:
  - `projectId`, `projectTitle`, `description`, `techStack` (`List<String>`), `ownerId`, `ownerName`, `githubUrl`, `members` (`List<{ developerId, developerName, role, joinedAt }>`), `createdAt`.

---

## Verification Checks Performed
- `./mvnw test` passed (`DevConnectApplicationTests` context load against PostgreSQL).
- End-to-end HTTP verification against running server + PostgreSQL:
  - Created, listed, and retrieved developers and projects (`201`, `200`).
  - Verified `409 Conflict` on duplicate developer email/phone and duplicate project title.
  - Verified `404 Not Found` on unknown developer/project IDs and non-matching skill searches.
  - Verified case-insensitive skill search for both developers and projects (`200`).
  - Verified projects-by-developer lookup for both project owner and enrolled member (`200`).
  - Verified `PUT` full replacement and `PATCH` partial update (untouched fields preserved; explicit `null` cleared optional `linkedInURL` and `githubUrl`).
- Postman collection included at [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json).

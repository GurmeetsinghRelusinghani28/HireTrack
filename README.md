# HireTrack — Job Application Tracker

Enterprise-style Java 17 application for tracking applicants, jobs, applications, and hiring status workflows. Built with **Maven**, **JDBC**, **MySQL**, **Gson**, and **Java HttpServer** (no Spring Boot).

## Architecture

```
Controller/API (api/)  →  Service (service/)  →  DAO (dao/)  →  MySQL
         CLI (cli/)  ─────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Build | Maven |
| Database | MySQL 8 |
| JDBC | mysql-connector-j |
| JSON | Gson |
| REST | `com.sun.net.httpserver.HttpServer` |

## Project Structure

```
src/main/java/com/hiretrack/
├── api/          REST handlers & DTOs
├── cli/          Interactive menu
├── dao/          DAO interfaces
│   └── impl/     JDBC implementations
├── exception/    Custom exceptions
├── model/        Entities, BaseEntity, Trackable
├── service/      Business logic
│   └── status/   Strategy for status transitions
└── util/         DBConnection, Validator, Config

src/main/resources/
├── schema.sql
└── config.properties
```

## ER Diagram (ASCII)

```
┌─────────────┐       ┌──────────────┐       ┌─────────────┐
│  applicant  │       │ application  │       │     job     │
├─────────────┤       ├──────────────┤       ├─────────────┤
│ id (PK)     │──┐    │ id (PK)      │    ┌──│ id (PK)     │
│ name        │  └───│ applicant_id │    │  │ title       │
│ email (UQ)  │      │ job_id       │────┘  │ company     │
│ phone       │      │ applied_date │       │ location    │
│ created_at  │      │ current_status│       │ status_type │
└─────────────┘      └──────┬───────┘       └─────────────┘
                            │
                            │ 1:N
                            ▼
                     ┌─────────────┐
                     │ status_log  │
                     ├─────────────┤
                     │ id (PK)     │
                     │ application_id (FK)
                     │ status      │
                     │ changed_at  │
                     │ notes       │
                     └─────────────┘
```

## OOP Concepts (Where Used)

| Concept | Location |
|---------|----------|
| **Encapsulation** | Private fields + getters/setters in `Applicant`, `Job`, `Application` |
| **Inheritance** | `Applicant`, `Job`, `Application`, `StatusLog` extend `BaseEntity` |
| **Abstraction** | `BaseEntity` (abstract), `Trackable` (interface), `JobDao` (interface) |
| **Polymorphism** | `Application` implements `Trackable`; `ApplicationService` uses `Trackable` for status updates |

## Design Patterns

| Pattern | Implementation |
|---------|----------------|
| **Singleton** | `DBConnection.getInstance()` — one JDBC config loader |
| **DAO** | `JobDao` / `JobDaoImpl`, `ApplicationDao`, etc. |
| **Layered architecture** | `api` → `service` → `dao` → MySQL |
| **Strategy** | `StatusTransitionStrategy` / `DefaultStatusTransitionStrategy` |

## Status Workflow

```
Applied → Screening → Interview → Offer
                    ↘         ↘
                     Rejected ←┘
```

Every status update:

1. Updates `application.current_status`
2. Inserts a row into `status_log` (audit) in one transaction

## Maven Dependencies

Defined in `pom.xml`:

- `com.mysql:mysql-connector-j` (8.3.0)
- `com.google.code.gson:gson` (2.11.0)

## MySQL Setup

See [docs/MYSQL_SETUP.md](docs/MYSQL_SETUP.md).

Quick start:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

Edit `src/main/resources/config.properties` with your MySQL password.

## Build & Run

```bash
cd c:\HireTrack
mvn clean package
```

### CLI (interactive menu)

```bash
mvn exec:java -Dexec.mainClass=com.hiretrack.cli.HireTrackApp
```

Or:

```bash
java -cp "target/hiretrack-1.0.0-SNAPSHOT.jar;target/lib/*" com.hiretrack.cli.HireTrackApp
```

### REST API + Web UI (recommended)

```powershell
mvn compile
mvn exec:java "-Dexec.mainClass=com.hiretrack.api.ApiServer"
```

Open **http://localhost:8080/** in your browser.

The server serves the `frontend/` folder and exposes `/api/*` on the same port (no CORS issues).

### REST API only (no UI)

Or from CLI menu: option **11**.

Or:

```bash
java -cp "target/hiretrack-1.0.0-SNAPSHOT.jar;target/lib/*" com.hiretrack.cli.HireTrackApp api
```

API docs: [docs/API.md](docs/API.md)  
Postman: [postman/HireTrack.postman_collection.json](postman/HireTrack.postman_collection.json)

## CLI Features

1. Add Job  
2. View Jobs  
3. Update Job  
4. Delete Job  
5. Add Applicant  
6. Apply For Job  
7. View Applications  
8. Filter By Status  
9. Update Status  
10. View Status History  
11. Start REST API Server  

## Resume Bullet Points (ATS)

Use these on resumes targeting **Java Developer**, **Backend Developer**, or companies like **eQ Technologic**:

- Developed **HireTrack**, a full-stack-ready **Java 17** hiring workflow app using **layered architecture** (API/Service/DAO), **JDBC**, and **MySQL**, supporting **5+ REST endpoints** and **10 CLI operations** for applicants, jobs, and applications.
- Implemented **enterprise patterns** including **Singleton** (DB connection), **DAO**, and **Strategy** for validated status transitions (**Applied → Offer/Rejected**), with **transactional audit logging** to `status_log`.
- Designed **normalized MySQL schema** with **foreign keys**, **unique constraints**, and **indexes**, reducing duplicate applications via composite uniqueness on `(applicant_id, job_id)`.
- Built **REST APIs** with **Java HttpServer** and **Gson**, returning consistent `{ success, data }` JSON responses; documented APIs with **Postman collection** for integration testing.
- Applied **OOP principles** (inheritance via `BaseEntity`, polymorphism via `Trackable`) and **custom exceptions** (`ValidationException`, `ResourceNotFoundException`, `DatabaseException`) for maintainable error handling.

## License

Educational / portfolio use.

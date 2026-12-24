# NexusDesk

**A calm, end-to-end service desk for a busy campus.** NexusDesk turns everyday facilities, classroom, access, network and IT issues into owned requests with clear priorities, due times and a visible history.

![NexusDesk campus operations dashboard](docs/dashboard-preview.svg)

## Why this project

NexusDesk demonstrates a practical Java backend and a complete browser-based workflow: a responsive operations dashboard, a validated REST API, a relational data model, database migrations, request assignment, controlled status transitions and an activity timeline. The sample data is fictional and the app is intended as a local portfolio demonstration.

## Highlights

- **Operations snapshot:** open, unassigned, overdue and today's request counts.
- **Request workflow:** submit, search and filter requests; assign an owner; transition a request through its allowed lifecycle.
- **SLA targets:** priority-based targets (4, 8, 24 or 48 hours) with overdue tracking.
- **Audit-friendly timeline:** record request creation, assignment, status changes and team notes.
- **Relational persistence:** MySQL schema managed with Flyway; JPA validates the schema at startup.
- **Responsive frontend:** accessible controls, request detail and creation dialogs, live API-backed data, and mobile layouts.
- **Concurrency awareness:** optimistic version field on tickets to support safe updates as the app grows.

## Technology

| Layer | Tools |
|---|---|
| Backend | Java 8, Spring Boot 2.7, Spring Web, Spring Data JPA, Bean Validation |
| Database | MySQL 8, Flyway migrations |
| Frontend | HTML, CSS, vanilla JavaScript, Fetch API |
| Local environment | Docker Compose |

## Run locally

Requirements: Docker Desktop with Compose enabled.

```bash
docker compose up --build
```

Open **http://localhost:8080**. The app starts with a small fictional campus dataset so the dashboard has something to explore. The database is exposed on port **3307** to avoid colliding with a local MySQL server.

To stop the app:

```bash
docker compose down
```

To reset the demo database and its sample requests:

```bash
docker compose down -v
docker compose up --build
```

The demo seed runs only when the ticket table is empty and `APP_DEMO_SEED=true` (the Compose default). For a persistent non-demo deployment, provide managed database credentials and set `APP_DEMO_SEED=false`.

## Deploy an interactive portfolio demo

NexusDesk can be deployed from its root `Dockerfile` on a container host such as Railway. The repository includes `.env.example` with Railway variable references for a MySQL service named `mysql`.

1. Create a Railway project from this GitHub repository and deploy the app using the root Dockerfile.
2. Add a MySQL service named `mysql` to the same Railway project. Keep the database on Railway's private network.
3. Import the variables from `.env.example` into the app service. Keep `APP_DEMO_SEED=true`, set `APP_DEMO_READ_ONLY=false`, and set `APP_DEMO_PUBLIC_SUBMISSIONS=true`.
4. Generate a public domain for the app service. The first deployment runs the Flyway schema migrations and adds fictional sample requests to an empty database.

Visitors can submit requests. Only signed-in staff can open descriptions and contact details, assign requests, change status or add timeline notes. Public list and dashboard responses omit requester email addresses. Add `APP_STAFF_USERNAME` and a strong `APP_STAFF_PASSWORD` as private Railway variables; never put the password in this repository or a screenshot. Staff credentials are held in browser memory only and are cleared when the page is reloaded. This portfolio setup uses one shared staff account, not individual user accounts.

Request titles and names appear in the public demo list, so use fictional demonstration details and avoid sensitive information in submissions. For a real service desk, add per-user identity, access audit trails and a private requester portal before accepting real campus requests.

## REST API

The API is served from the same origin as the frontend.

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/api/dashboard` | Operations metrics and recently updated requests |
| `GET` | `/api/tickets?q=wifi&status=ASSIGNED` | Search and filter requests |
| `GET` | `/api/tickets/{id}` | Request detail and activity timeline |
| `POST` | `/api/tickets` | Create a validated request |
| `PATCH` | `/api/tickets/{id}/status` | Move a request through the lifecycle |
| `PATCH` | `/api/tickets/{id}/assignment` | Assign or unassign an owner |
| `POST` | `/api/tickets/{id}/activities` | Add a timeline note |

### Example request

```json
{
  "title": "Projector is not connecting",
  "description": "Room B-204 shows no signal on the HDMI input.",
  "category": "CLASSROOM",
  "priority": "HIGH",
  "requester": "Yasmine El Amrani",
  "requesterEmail": "yasmine@example.edu"
}
```

### Request lifecycle

```mermaid
stateDiagram-v2
  [*] --> NEW
  NEW --> ASSIGNED
  NEW --> CANCELLED
  ASSIGNED --> IN_PROGRESS
  ASSIGNED --> NEW
  IN_PROGRESS --> WAITING
  IN_PROGRESS --> RESOLVED
  WAITING --> IN_PROGRESS
  WAITING --> RESOLVED
  RESOLVED --> CLOSED
  RESOLVED --> IN_PROGRESS
```

Invalid transitions return `409 Conflict`; malformed inputs return `400 Bad Request`; unknown request IDs return `404 Not Found`.

## Architecture

```text
Browser (static UI)
        │ same-origin JSON
        ▼
TicketController → TicketService → TicketRepository / ActivityRepository
                                      │
                                      ▼
                                MySQL + Flyway
```

The domain model keeps lifecycle rules inside `Ticket`, while the service layer coordinates persistence and timeline records in transactions. The API uses request models and explicit views instead of exposing JPA entities directly.

## Scope and next steps

This portfolio demo does not include production authentication or personal student records. A real campus deployment would add identity-provider integration, role-based authorization, privacy controls, notification delivery, business-hours calendars, attachment storage, operational telemetry and deployment secrets management.

Possible next iterations include:

1. Role-based technician, requester and coordinator views.
2. Search pagination and report exports.
3. Configurable campus calendars and SLA pause/resume rules.
4. Integration and persistence tests using Testcontainers.

## Project map

```text
src/main/java/.../api          REST controllers, request models, API errors
src/main/java/.../domain       Ticket, activity and lifecycle rules
src/main/java/.../service      Transactional workflow orchestration
src/main/java/.../repository   Spring Data persistence queries
src/main/resources/db          Versioned Flyway schema
src/main/resources/static      Responsive dashboard and browser client
```

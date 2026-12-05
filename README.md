# CampusWorkshop Hub

A small full-stack application where a college publishes **workshops** and students **search, view and register** for them.
Admins add, update, delete and view workshops. Built for the SkillConnect capstone brief:

**React** (frontend) → **REST APIs** → **Spring Boot microservices** → **Spring Data JPA** → **MySQL**

## Architecture

```
React (Vite)  http://localhost:5173
   │   REST + JWT
   ├──► Auth Service          :8081  →  skillconnect_auth          (users)
   ├──► Workshop Service      :8082  →  skillconnect_workshop      (workshops)
   └──► Registration Service  :8083  →  skillconnect_registration  (registrations)
              │
              └── calls the Workshop Service (Spring RestClient) to check that the
                  workshop exists, has a free seat, and to reserve the seat
```

| Brief says | This project |
|---|---|
| Course Service | **Workshop Service** (add, update, delete, get all, get by id, search) |
| Enrollment Service | **Registration Service** (register, my registrations, already-registered check) |
| User/Auth Service (optional) | **Auth Service** (register, login, STUDENT and ADMIN roles, JWT) |
| Course fields | id, title, category, description, duration, trainer, fee (+ seats) |
| Enrollment fields | id, studentId, workshopId, registrationDate, status (+ workshopTitle) |

Each service has its own database and its own code base. Admin-only access to workshop management is enforced in the
backend (JWT role check) and in the frontend (protected routes).

## Prerequisites

- JDK 17
- Maven 3.9+ (or use the Maven bundled with IntelliJ / Eclipse / VS Code)
- Node.js 18+ and npm
- MySQL 8 running on `localhost:3306`

## How to run

### 1. Database

Nothing to do if your MySQL user is `root` with password `root`: the services create their databases and tables automatically.

- Different MySQL username or password? Set environment variables before starting each service:
  `DB_USERNAME=youruser DB_PASSWORD=yourpassword` (or edit `src/main/resources/application.properties`).
- Prefer a manual setup? Run `database/schema.sql` in MySQL Workbench first.

### 2. Backend (three terminals)

```bash
cd auth-service          && mvn spring-boot:run     # http://localhost:8081
cd workshop-service      && mvn spring-boot:run     # http://localhost:8082
cd registration-service  && mvn spring-boot:run     # http://localhost:8083
```

Start the Workshop Service before registering for a workshop (the Registration Service calls it).

### 3. Frontend

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173
```

### 4. Try it

| Role | Login |
|---|---|
| Admin | `admin@campus.com` / `admin123` (created automatically on first start) |
| Student | Click **Register** on the login page and create your own account |

Five sample workshops are added automatically the first time the Workshop Service starts.

**Student flow:** Register/Login → Workshops → Search → View details → Register → My Registrations
**Admin flow:** Login → Manage Workshops → Add → Update → Delete → View all

## Features checklist (from the brief)

**Student:** register and login · view all workshops · search by name or category · view details · register · "My Registrations"
**Admin:** login · add · update · delete · view all workshops
**Frontend:** login/register screen · listing page · details page · register action · My Registrations page · admin management page ·
navigation (React Router) · form validation · API integration (axios) · success and error messages
**Backend:** 3 Spring Boot microservices · Spring Data JPA · REST APIs · MySQL · JWT authentication with STUDENT/ADMIN roles ·
service-to-service REST call · validation and JSON error handling

## Business rules

- A student can register for a workshop only once (409 otherwise, also enforced by a unique key in the database).
- A workshop with 0 seats cannot be registered for (400).
- Registering for a workshop that does not exist gives 404.
- The student id always comes from the JWT, so nobody can register or read registrations for another student.
- Only admins can add, update or delete workshops (403 otherwise).

## Tests

```bash
cd auth-service         && mvn test
cd workshop-service     && mvn test
cd registration-service && mvn test
```

30 JUnit 5 + Mockito tests (login success and failure, workshop creation and retrieval, successful enrollment, duplicate and
full-workshop cases, validation). No database is needed to run them. See `docs/TEST_CASES.md`.

## Project structure

```
campusworkshop-hub/
├── auth-service/            Spring Boot (port 8081)
├── workshop-service/        Spring Boot (port 8082)
├── registration-service/    Spring Boot (port 8083)
├── frontend/                React + Vite (port 5173)
├── database/schema.sql      MySQL script
├── docs/API.md              API list
├── docs/TEST_CASES.md       Test cases
└── docs/screenshots/        Add screenshots of the main screens here
```

Each backend service uses the same layers: `controller` → `service` → `repository` → `entity`, plus `dto`, `exception`,
`security` (JWT) and `config`.

## Configuration

| Setting | Where | Default |
|---|---|---|
| DB user / password | `DB_USERNAME`, `DB_PASSWORD` | root / root |
| JWT secret (same in all 3 services) | `JWT_SECRET` | built-in development secret |
| Workshop Service URL (used by Registration Service) | `WORKSHOP_SERVICE_URL` | http://localhost:8082 |
| Service URLs for the frontend | `frontend/.env` (see `.env.example`) | localhost 8081 / 8082 / 8083 |

## Troubleshooting

- **"Cannot reach the server" in the browser:** one of the three services is not running.
- **Access denied for user 'root':** set `DB_USERNAME` and `DB_PASSWORD` to your MySQL credentials.
- **Port already in use:** change `server.port` in that service's `application.properties` and the matching URL in `frontend/.env`.
- **Logged out suddenly:** the token expires after 24 hours, or the JWT secret differs between services.

## Optional enhancements (not required by the brief)

Spring Cloud Gateway as a single entry point, Docker Compose, Swagger/OpenAPI documentation.

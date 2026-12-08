# Task Management REST API

A RESTful backend built with **Java and Spring Boot** for managing users and their tasks. It uses a layered architecture (Controller, Service, Repository), DTOs so entities are never exposed, input validation, and centralized exception handling.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Request and Response Examples](#request-and-response-examples)
- [Validation Rules](#validation-rules)
- [Error Handling](#error-handling)
- [Business Rules](#business-rules)
- [API Documentation and Testing](#api-documentation-and-testing)
- [Troubleshooting](#troubleshooting)
- [Future Improvements](#future-improvements)

---

## Features

- CRUD operations for **Users** and **Tasks**
- One user can have many tasks; each task belongs to exactly one user
- Filter tasks by **status**, **priority**, **user**, and **overdue**
- Search tasks by **title** (case-insensitive, partial match)
- Dedicated endpoint to update only a task's **status**
- DTO-based requests and responses (entities never leave the service layer)
- Passwords are never returned in any response
- Partial updates: fields that are not sent are left unchanged
- Bean Validation on request DTOs with field-level error messages
- Centralized exception handling with one consistent JSON error format
- Automatic `created_at` and `updated_at` timestamps
- No Lombok: constructors, getters and setters are written manually

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot 3.3.x |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL 8 |
| Validation | Spring Boot Starter Validation |
| API docs | Swagger UI (springdoc-openapi), Postman collection |
| Build tool | Maven |

## Architecture

```
Client (Postman / Frontend)
        |  JSON (Request DTO)
        v
  Controller    Handles HTTP only, no business logic
        |  DTO
        v
  Service       Business rules, DTO <-> Entity conversion, @Transactional
        |  Entity
        v
  Repository    Spring Data JPA interfaces
        |
        v
     MySQL
```

| Layer | Responsibility |
|---|---|
| **Model** | JPA entities (`User`, `Task`) and enums (`TaskStatus`, `TaskPriority`) |
| **DTO** | Request/response objects and validation annotations |
| **Repository** | Database access through derived query methods |
| **Service** | Business logic, existence checks, transactions, mapping |
| **Controller** | REST endpoints that return `ResponseEntity` with DTOs |
| **Exceptions** | Custom exceptions and `GlobalExceptionHandler` |

## Project Structure

```
TaskManager
├── pom.xml
├── README.md
├── postman
│   └── TaskManager.postman_collection.json
└── src/main
    ├── java/com/TaskManagement/TaskManager
    │   ├── TaskManagerApplication.java
    │   ├── Controller      (UserController, TaskController)
    │   ├── DTO             (User*DTO, Task*DTO, ErrorResponse)
    │   ├── Exceptions      (custom exceptions, GlobalExceptionHandler)
    │   ├── Model           (User, Task, TaskStatus, TaskPriority)
    │   ├── Repository      (UserRepository, TaskRepository)
    │   └── Service         (UserService, TaskService)
    └── resources
        └── application.properties
```

## Database Design

Tables are created automatically by Hibernate on first run.

### `users`

| Column | Type | Constraints |
|---|---|---|
| user_id | INT | Primary key, auto increment |
| username | VARCHAR(50) | Not null |
| email | VARCHAR(100) | Unique, not null |
| password | VARCHAR(255) | Not null |
| created_at | DATETIME | Not null, set automatically |
| updated_at | DATETIME | Updated automatically |

### `tasks`

| Column | Type | Constraints |
|---|---|---|
| task_id | INT | Primary key, auto increment |
| title | VARCHAR(100) | Not null |
| description | VARCHAR(500) | Optional |
| status | VARCHAR(15) | Not null (`PENDING`, `IN_PROGRESS`, `COMPLETED`) |
| priority | VARCHAR(15) | Not null (`LOW`, `MEDIUM`, `HIGH`) |
| due_date | DATE | Not null |
| user_id | INT | Foreign key to `users.user_id`, not null |
| created_at | DATETIME | Not null, set automatically |
| updated_at | DATETIME | Updated automatically |

### Relationship

```
users (1) ────────< (many) tasks
```

- `Task` has `@ManyToOne` to `User` and owns the `user_id` foreign key.
- `User` has `@OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)`, so deleting a user also deletes that user's tasks.

---

## Getting Started

### Prerequisites

- JDK 17 or newer
- Maven 3.8+
- MySQL 8 running locally

### 1. Clone the repository

```bash
git clone "repository-url"
cd TaskManager
```

### 2. Configure the database

`src/main/resources/application.properties`:

```properties
spring.application.name=TaskManager
server.port=8083

spring.datasource.url=jdbc:mysql://localhost:3306/task_management_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false
```

The database is created automatically if it does not exist. Credentials are read from **environment variables**, so no password is stored in the repository.

| Variable | Required | Default | Description |
|---|---|---|---|
| `DB_USERNAME` | No | `root` | MySQL username |
| `DB_PASSWORD` | **Yes** | none | MySQL password |

If `DB_PASSWORD` is missing, the app stops at startup with `Could not resolve placeholder 'DB_PASSWORD'`.

### 3. Set the environment variables

**IntelliJ IDEA:** Run → Edit Configurations → Environment variables:
```
DB_USERNAME=root;DB_PASSWORD=your_password
```

**Windows (Command Prompt):**
```cmd
set DB_PASSWORD=your_password
```

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="your_password"
```

**Mac / Linux:**
```bash
export DB_PASSWORD=your_password
```

### 4. Run the application

```bash
mvn spring-boot:run
```

Or run `TaskManagerApplication` from your IDE. When you see `Started TaskManagerApplication`, the API is available at:

```
http://localhost:8083
```

### Build a JAR (optional)

```bash
mvn clean package
java -jar target/TaskManager-0.0.1-SNAPSHOT.jar
```

---

## API Endpoints

Base URL: `http://localhost:8083`

### Users

| # | Operation | Method | URL | Success |
|---|---|---|---|---|
| 1 | Add user | POST | `/api/users` | 201 |
| 2 | Get all users | GET | `/api/users` | 200 |
| 3 | Get user by ID | GET | `/api/users/{id}` | 200 |
| 4 | Update user | PUT | `/api/users/{id}` | 200 |
| 5 | Delete user | DELETE | `/api/users/{id}` | 204 |

### Tasks

| # | Operation | Method | URL | Success |
|---|---|---|---|---|
| 1 | Add task | POST | `/api/tasks` | 201 |
| 2 | Get all tasks | GET | `/api/tasks` | 200 |
| 3 | Get task by ID | GET | `/api/tasks/{id}` | 200 |
| 4 | Update task | PUT | `/api/tasks/{id}` | 200 |
| 5 | Delete task | DELETE | `/api/tasks/{id}` | 204 |
| 6 | Get tasks by status | GET | `/api/tasks/status` | 200 |
| 7 | Get overdue tasks | GET | `/api/tasks/overdue` | 200 |
| 8 | Update task status | PATCH | `/api/tasks/{id}/status` | 200 |
| 9 | Get tasks by user ID | GET | `/api/tasks/user/{userId}` | 200 |
| 10 | Get tasks by priority | GET | `/api/tasks/priority` | 200 |
| 11 | Search tasks by title | GET | `/api/tasks/search?title=report` | 200 |

> `PUT` endpoints support **partial updates**: only the fields you send are changed.

### Allowed values

| Field | Values (case-insensitive) |
|---|---|
| status | `PENDING`, `IN_PROGRESS`, `COMPLETED` |
| priority | `LOW`, `MEDIUM`, `HIGH` |
| dueDate | `dd-MM-yyyy` (for example `20-12-2026`) |

---

## Request and Response Examples

### Create user: `POST /api/users`

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "secret123"
}
```

Response `201 Created`:

```json
{
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

### Update user: `PUT /api/users/1`

```json
{
  "username": "john_updated"
}
```

Response `200 OK`:

```json
{
  "userId": 1,
  "username": "john_updated",
  "email": "john@example.com"
}
```

### Create task: `POST /api/tasks`

```json
{
  "title": "Prepare monthly report",
  "description": "Collect sales numbers and prepare slides",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "20-12-2026",
  "userId": 1
}
```

Response `201 Created`:

```json
{
  "taskId": 1,
  "title": "Prepare monthly report",
  "description": "Collect sales numbers and prepare slides",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "20-12-2026",
  "userId": 1,
  "username": "john_updated"
}
```

### Update task: `PUT /api/tasks/1`

```json
{
  "priority": "MEDIUM",
  "dueDate": "25-12-2026"
}
```

Response `200 OK`: the full task with only `priority` and `dueDate` changed.

### Update task status: `PATCH /api/tasks/1/status`

```json
{
  "status": "IN_PROGRESS"
}
```

Response `200 OK`: the full task with `"status": "IN_PROGRESS"`.

### List and search endpoints

`GET /api/tasks/status/PENDING`, `/api/tasks/priority/HIGH`, `/api/tasks/user/1`, `/api/tasks/overdue` and `/api/tasks/search?title=report` return an array. No matches returns `200 OK` with `[]`.

```json
[
  {
    "taskId": 2,
    "title": "Fix login bug",
    "description": "Bug Ticket - 12345",
    "status": "PENDING",
    "priority": "LOW",
    "dueDate": "01-11-2026",
    "userId": 1,
    "username": "john_updated"
  }
]
```

### Delete

`DELETE /api/users/1` and `DELETE /api/tasks/1` return `204 No Content` with an empty body.

---

## Validation Rules

Validation runs on request DTOs when a controller parameter is marked `@Valid`.

### User

| Field | Rules |
|---|---|
| username | Required, 3 to 50 characters |
| email | Required, valid format, max 100 characters, must be unique |
| password | Required, 6 to 100 characters |

### Task

| Field | Rules |
|---|---|
| title | Required, 3 to 100 characters |
| description | Optional, max 500 characters |
| status | Required, one of `PENDING`, `IN_PROGRESS`, `COMPLETED` |
| priority | Required, one of `LOW`, `MEDIUM`, `HIGH` |
| dueDate | Required, format `dd-MM-yyyy` |
| userId | Required, positive number, user must exist |

For update requests every field is optional, and only the fields that are sent are validated and changed.

---

## Error Handling

All errors are handled in `GlobalExceptionHandler` and returned in one format:

```json
{
  "timestamp": "2026-12-08T10:15:30.123456",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 99"
}
```

`validationErrors` is included only for validation failures.

| Status | Exception | When it happens |
|---|---|---|
| 400 | `MethodArgumentNotValidException` | Request body fails validation |
| 400 | `HttpMessageNotReadableException` | Broken JSON, wrong date format or field type |
| 400 | `InvalidTaskStatusException` | Invalid status, or a blocked status change |
| 400 | `InvalidTaskPriorityException` | Invalid priority |
| 404 | `UserNotFoundException` | User id does not exist |
| 404 | `TaskNotFoundException` | Task id does not exist |
| 404 | `NoResourceFoundException` | URL does not exist |
| 409 | `EmailAlreadyExistsException` | Email already registered |
| 500 | `Exception` | Unexpected error (details are logged, not exposed) |

### Validation error example (400)

`POST /api/users` with `{"username":"ab","email":"not-an-email","password":""}`

```json
{
  "timestamp": "2026-12-08T10:16:05.654321",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "validationErrors": {
    "username": "Username must be between 3 and 50 characters",
    "email": "Email must be a valid email address",
    "password": "Password is required"
  }
}
```

### Duplicate email example (409)

```json
{
  "timestamp": "2026-12-08T10:17:40.111111",
  "status": 409,
  "error": "Conflict",
  "message": "A user with email 'john@example.com' already exists"
}
```

---

## Business Rules

- A task can only be created for, or reassigned to, a user that exists.
- Emails are trimmed and stored in lowercase, so `John@Example.com` and `john@example.com` are the same email.
- A task is **overdue** when its `dueDate` is before today and its status is not `COMPLETED`.
- A `COMPLETED` task cannot be changed back to another status.
- Deleting a user also deletes all of that user's tasks.
- Update requests never overwrite existing values with `null`; missing fields are ignored.
- Responses never include a password. Task responses include only the owner's `userId` and `username`.

---

## API Documentation and Testing

### Postman collection

A ready-to-import collection with **28 requests** is included:

```
postman/TaskManager.postman_collection.json
```

| Folder | Contents |
|---|---|
| Users | user endpoints |
| Tasks | task endpoints |
| Error Cases | requests that trigger 400, 404, 405 and 409 responses |

**How to use it**

1. In Postman, click **Import** and select the JSON file.
2. Start the application.
3. Run **Users > 1. Add User**, then **Tasks > 1. Add Task**. The `userId` and `taskId` are saved into collection variables automatically.
4. Run the other requests in any order. Run **Delete User** last, because it also deletes that user's tasks.
5. To run everything at once, right-click the collection and choose **Run collection**. Each request checks its expected status code.

| Variable | Default | Purpose |
|---|---|---|
| `baseUrl` | `http://localhost:8083` | Change if you use another port |
| `userId` | `1` | Set automatically by Add User |
| `taskId` | `1` | Set automatically by Add Task |

### Suggested manual test order

1. Create a user and note the returned `userId`.
2. Create the same email again and confirm **409**.
3. Create several tasks with different statuses and priorities.
4. Call the filter endpoints: status, priority, user and search.
5. Move a task to `COMPLETED`, then try to set it back to `PENDING` and confirm **400**.
6. Send invalid input (bad status, bad date, empty fields) and confirm clear **400** messages.
7. Delete a user and confirm that user's tasks are removed too.

---

## Troubleshooting

| Problem | Likely cause and fix |
|---|---|
| `Could not resolve placeholder 'DB_PASSWORD'` | The `DB_PASSWORD` environment variable is not set |
| `Access denied for user 'root'` | Wrong MySQL password, or the variable is not reaching the app |
| `Communications link failure` | MySQL is not running or not on port 3306 |
| `release version 17 not supported` | Your JDK is older than 17 |
| `Port 8083 was already in use` | Stop the other app or change `server.port` |
| `Column 'created_at' cannot be null` | Add `@CreationTimestamp` and `@UpdateTimestamp` to the entity timestamp fields |
| `cannot find symbol` on imports | Package names do not match; use one base package everywhere |
| Search returns `[]` | Search checks the **title** only, not the description |
| 400 "Malformed JSON or invalid field value" | Check the JSON syntax and that `dueDate` uses `dd-MM-yyyy` |

## Future Improvements

- Hash passwords with BCrypt (they are currently stored as plain text)
- Add authentication and authorization with Spring Security and JWT
- Add pagination and sorting to list endpoints
- Use Flyway or Liquibase instead of `ddl-auto=update`
- Add unit and integration tests (`@WebMvcTest`, Mockito)
- Add Docker and docker-compose for the app and MySQL

## License

This project is for learning purposes.
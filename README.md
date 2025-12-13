# Task Management API

A production-ready RESTful API built with Spring Boot 3.x featuring JWT authentication, role-based access control (RBAC), Redis caching, and PostgreSQL database. Perfect for managing projects, tasks, and team collaboration with enterprise-grade security.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Tests](https://img.shields.io/badge/Tests-35%2F35%20Passing-success.svg)](docs/TESTING.md)

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Database Schema](#-database-schema)
- [Security & RBAC](#-security--rbac)
- [Testing](#-testing)
- [Configuration](#-configuration)
- [Performance](#-performance)

---

## ✨ Features

### 🔐 Authentication & Authorization
- **JWT-based authentication** with access and refresh tokens
- **Role-based access control (RBAC)** with 3-tier authorization
   - System roles: `ADMIN`, `USER`
   - Project roles: `OWNER`, `MEMBER`, `VIEWER`
- **BCrypt password hashing** for secure credential storage
- **Refresh token mechanism** for extended sessions

### 📊 Project Management
- Create and manage multiple projects
- Project ownership with collaborative features
- Granular permissions (Owner/Member/Viewer)
- Project member management
- Soft delete support

### ✅ Task Management
- Full CRUD operations on tasks
- Task status tracking: `TODO`, `IN_PROGRESS`, `COMPLETED`
- Priority levels: `LOW`, `MEDIUM`, `HIGH`
- Task assignment to team members
- Advanced filtering by status, priority, assignee
- Due date management

### 🚀 Performance & Scalability
- **Redis caching** for frequently accessed data
- Response time < 40ms for cached requests
- Efficient pagination for large datasets
- Optimized database queries with JPA
- Connection pooling with HikariCP

### 🛡️ Security Features
- Method-level security with `@PreAuthorize`
- Global exception handling
- Input validation with Jakarta Validation
- SQL injection prevention via JPA
- CORS configuration
- Proper HTTP status codes (401, 403, 404)

---

## 🛠️ Tech Stack

| Category | Technology | Version |
|----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Spring Boot | 3.2.0 |
| **Security** | Spring Security + JWT | 6.x |
| **Database** | PostgreSQL | 15 |
| **Cache** | Redis | 7.x |
| **ORM** | Hibernate/JPA | 6.3.x |
| **Build Tool** | Maven | 3.8+ |
| **Authentication** | JJWT | 0.12.3 |
| **Password Hashing** | BCrypt | - |

**Additional Libraries:**
- Lombok - Reduce boilerplate code
- Jackson - JSON serialization
- HikariCP - Connection pooling
- Jakarta Validation - Input validation

---

## 🏗️ Architecture

Task Management API uses 3 main components:
1. PostgreSQL Database 🗄️

Purpose: Stores all permanent data (users, projects, tasks)
Port: 5432
Usage:

Every time you create a user, project, or task → saved in PostgreSQL
JPA/Hibernate automatically creates tables and manages data
Data persists even after restarting the app



2. Redis 🚀
   Purpose: Caching layer for better performance
   Port: 6379
   Usage:

Caches frequently accessed data (user profiles, projects, tasks)
When you call GET /api/users/1 → first checks Redis cache
If found in cache → returns immediately (fast!)
If not in cache → queries PostgreSQL → stores in Redis → returns data
Cache expires after 1 hour (configured in application-dev.yml)


3. Docker 🐳
   Purpose: Runs PostgreSQL and Redis containers
   Why: Easy setup without manual installation
   docker-compose.yml defines both services

### System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Client Layer                         │
│          (Postman, Frontend Apps, Mobile)               │
└────────────────────┬────────────────────────────────────┘
                     │ HTTP/REST
                     ▼
┌─────────────────────────────────────────────────────────┐
│              Spring Boot Application                    │
│  ┌───────────────────────────────────────────────────┐  │
│  │  Security Layer (JWT Filter + Authentication)     │  │
│  └────────────────────┬──────────────────────────────┘  │
│                       │                                 │
│  ┌────────────────────▼──────────────────────────────┐  │
│  │         Controllers (API Endpoints)               │  │
│  │  • AuthController  • UserController               │  │
│  │  • ProjectController  • TaskController            │  │
│  └────────────────────┬──────────────────────────────┘  │
│                       │                                 │
│  ┌────────────────────▼──────────────────────────────┐  │
│  │        Service Layer (Business Logic)             │  │
│  │  • AuthService  • UserService                     │  │
│  │  • ProjectService  • TaskService                  │  │
│  │  • AuthorizationService (RBAC)                    │  │
│  └────────────────────┬──────────────────────────────┘  │
│                       │                                 │
│  ┌────────────────────▼──────────────────────────────┐  │
│  │      Repository Layer (Data Access)               │  │
│  │  Spring Data JPA Repositories                     │  │
│  └────────────────────┬──────────────────────────────┘  │
└─────────────────────┬─┴─────────────────────────────────┘
                      │
         ┌────────────┴────────────┐
         ▼                         ▼
┌──────────────────┐      ┌──────────────────┐
│   PostgreSQL     │      │      Redis       │
│   (Database)     │      │     (Cache)      │
│                  │      │                  │
│ • Users          │      │ • User Cache     │
│ • Projects       │      │ • Project Cache  │
│ • Tasks          │      │ • Task Cache     │
│ • Members        │      │ (TTL: 1 hour)    │
└──────────────────┘      └──────────────────┘
```

### Layer Responsibilities

**Controller Layer** → Handle HTTP requests, validate input, return responses  
**Service Layer** → Business logic, transactions, RBAC checks, caching  
**Repository Layer** → Database operations, custom queries  
**Security Layer** → JWT validation, authentication, authorization

---

## 🚀 Getting Started

### Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **PostgreSQL 15**
- **Redis 7**
- **Docker** (Optional)

### Quick Start (5 minutes)

#### 1. Clone the Repository

#### 2. Start Dependencies (Docker - Recommended)

```bash
# Start PostgreSQL and Redis
docker-compose up -d

# Verify services are running
docker ps
```

Expected output:
```
taskmanager-postgres  (port 5432)
taskmanager-redis     (port 6379)
```

#### 3. Configure Application

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskmanager_db
    username: postgres
    password: postgres

  data:
    redis:
      host: localhost
      port: 6379

jwt:
  secret: your-secret-key-min-256-bits  # CHANGE IN PRODUCTION!
  expiration: 86400000  # 24 hours
```

#### 4. Build and Run

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run
```

Or run the JAR:
```bash
java -jar target/task-management-api-1.0.0.jar
```

#### 5. Verify Installation

```bash
# Health check
curl http://localhost:8080/actuator/health

# Expected: {"status":"UP"}
```

#### 6. Create First User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@example.com",
    "password": "admin123",
    "fullName": "Admin User",
    "role": "ADMIN"
  }'
```

✅ **You're ready to go!** Import the [Postman collection] to test all endpoints.

---

## 📡 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| `POST` | `/auth/register` | Register new user | ❌ |
| `POST` | `/auth/login` | Login & get JWT token | ❌ |
| `POST` | `/auth/refresh` | Refresh access token | ❌ |

**Example - Register Admin:**
```bash
POST /api/auth/register
{
  "username": "admin",
  "email": "admin@example.com",
  "password": "admin123",
  "fullName": "Admin User",
  "role": "ADMIN"
}

Response: 200 OK
{
  "user": { "id": 1, "username": "admin", "role": "ADMIN" },
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "tokenType": "Bearer"
}
```

**Example - Login:**
```bash
POST /api/auth/login
{
  "usernameOrEmail": "admin",
  "password": "admin123"
}

Response: 200 OK
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "user": { "id": 1, "username": "admin" }
}
```

### User Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| `GET` | `/users/me` | Get current user | ✅ |
| `GET` | `/users/{id}` | Get user by ID (cached) | ✅ |
| `GET` | `/users` | Get all users (ADMIN only) | ✅ Admin |
| `GET` | `/users/search?query={q}` | Search users | ✅ |

### Project Endpoints

| Method | Endpoint | Description | Role Required |
|--------|----------|-------------|---------------|
| `POST` | `/projects` | Create project | Any authenticated user |
| `GET` | `/projects` | Get accessible projects | Any |
| `GET` | `/projects/{id}` | Get project details | OWNER/MEMBER/VIEWER |
| `PUT` | `/projects/{id}` | Update project | OWNER only |
| `DELETE` | `/projects/{id}` | Delete project | OWNER only |
| `POST` | `/projects/{id}/members` | Add member | OWNER only |
| `GET` | `/projects/{id}/members` | Get members | Any project member |

**Example - Create Project:**
```bash
POST /api/projects
Authorization: Bearer {your-token}
{
  "name": "Mobile App Redesign",
  "description": "Q4 2024 mobile redesign project"
}

Response: 201 Created
{
  "id": 1,
  "name": "Mobile App Redesign",
  "description": "Q4 2024 mobile redesign project",
  "ownerUsername": "admin",
  "createdAt": "2024-12-12T10:30:00"
}
```

### Task Endpoints

| Method | Endpoint | Description | Role Required |
|--------|----------|-------------|---------------|
| `POST` | `/tasks` | Create task | OWNER/MEMBER |
| `GET` | `/tasks/{id}` | Get task details | OWNER/MEMBER/VIEWER |
| `PUT` | `/tasks/{id}` | Update task | OWNER/MEMBER |
| `DELETE` | `/tasks/{id}` | Delete task | OWNER/MEMBER |
| `GET` | `/tasks/project/{id}` | Get project tasks (paginated) | Any project member |
| `POST` | `/tasks/project/{id}/filter` | Filter tasks | Any project member |
| `GET` | `/tasks/my-tasks` | Get assigned tasks | Any |

**Example - Create Task:**
```bash
POST /api/tasks
Authorization: Bearer {your-token}
{
  "title": "Design login screen",
  "description": "Create mockups for new login UI",
  "status": "TODO",
  "priority": "HIGH",
  "projectId": 1,
  "dueDate": "2024-12-20"
}

Response: 201 Created
{
  "id": 1,
  "title": "Design login screen",
  "status": "TODO",
  "priority": "HIGH",
  "projectId": 1,
  "createdAt": "2024-12-12T10:35:00"
}
```

**Example - Filter Tasks:**
```bash
POST /api/tasks/project/1/filter?page=0&size=10
Authorization: Bearer {your-token}
{
  "status": "IN_PROGRESS",
  "priority": "HIGH"
}

Response: 200 OK
{
  "content": [...],
  "totalElements": 5,
  "totalPages": 1,
  "page": 0,
  "size": 10
}
```

### 📥 Postman Collection

Import the complete test collection: [Download Postman Collection](docs/FINAL_CORRECTED_Postman_Collection.json)

**Includes:**
- ✅ 35 automated tests
- ✅ All authentication flows
- ✅ RBAC permission tests
- ✅ Error handling scenarios
- ✅ Redis cache verification

---

## 🗄️ Database Schema

### Entity Relationship Diagram

```
┌──────────────────────────────────────────────────────┐
│                      Users                           │
├──────────────────────────────────────────────────────┤
│ PK  id              BIGINT                           │
│     username        VARCHAR(50)   UNIQUE             │
│     email           VARCHAR(100)  UNIQUE             │
│     password        VARCHAR(255)  (BCrypt hashed)    │
│     full_name       VARCHAR(100)                     │
│     role            ENUM (ADMIN, USER)               │
│     profile_picture VARCHAR(255)                     │
│     is_active       BOOLEAN       DEFAULT true       │
│     created_at      TIMESTAMP                        │
└─────────┬────────────────────────────────────────────┘
          │ 1
          │ owns
          ├──────────────────────┐
          │ *                    │ *
┌─────────▼──────────┐  ┌────────▼──────────────────────┐
│     Projects       │  │     ProjectMembers            │
├────────────────────┤  ├───────────────────────────────┤
│ PK  id             │  │ PK  project_id  → Projects.id │
│     name           │  │ PK  user_id     → Users.id    │
│     description    │  │     role        (OWNER/etc)   │
│ FK  owner_id       │  │     joined_at   TIMESTAMP     │
│     created_at     │  └───────────────────────────────┘
│     updated_at     │
└─────────┬──────────┘
          │ 1
          │ contains
          │ *
┌─────────▼──────────────────────────────────────────┐
│                    Tasks                           │
├────────────────────────────────────────────────────┤
│ PK  id              BIGINT                         │
│     title           VARCHAR(200)                   │
│     description     VARCHAR(1000)                  │
│     status          ENUM (TODO, IN_PROGRESS, etc)  │
│     priority        ENUM (LOW, MEDIUM, HIGH)       │
│ FK  project_id      → Projects.id                  │
│ FK  assigned_to     → Users.id (nullable)          │
│     due_date        DATE                           │
│     completed_at    TIMESTAMP                      │
│     created_at      TIMESTAMP                      │
│     updated_at      TIMESTAMP                      │
└────────────────────────────────────────────────────┘
```

### Key Relationships

1. **User → Projects** (One-to-Many)
   - User can own multiple projects
   - Owner ID stored in Projects table

2. **Project → Tasks** (One-to-Many)
   - Project contains multiple tasks
   - Cascade delete: removing project removes all tasks

3. **User ↔ Project** (Many-to-Many via ProjectMembers)
   - Users can be members of multiple projects
   - Each membership has specific role (OWNER/MEMBER/VIEWER)

4. **User ← Tasks** (Optional Many-to-One)
   - Tasks can be assigned to users
   - `assigned_to` is nullable (unassigned tasks)

---

## 🔐 Security & RBAC

### System Roles

| Role | Description | Capabilities |
|------|-------------|--------------|
| **ADMIN** | System administrator | Full system access, user management, view all users |
| **USER** | Regular user | Can create projects, standard CRUD operations |

### Project Roles & Permissions Matrix

| Action | OWNER | MEMBER | VIEWER |
|--------|:-----:|:------:|:------:|
| View project details | ✅ | ✅ | ✅ |
| View tasks | ✅ | ✅ | ✅ |
| View members | ✅ | ✅ | ✅ |
| Create tasks | ✅ | ✅ | ❌ |
| Update tasks | ✅ | ✅ | ❌ |
| Delete tasks | ✅ | ✅ | ❌ |
| Update project settings | ✅ | ❌ | ❌ |
| Add/remove members | ✅ | ❌ | ❌ |
| Change member roles | ✅ | ❌ | ❌ |
| Delete project | ✅ | ❌ | ❌ |

### Authorization Implementation

**Method-level security:**
```java
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public List<UserDto> getAllUsers() {
    // Only ADMIN can access
}
```

**Service-level RBAC checks:**
```java
// Check if user has OWNER or MEMBER role
authorizationService.requireProjectRole(
    projectId, 
    userId, 
    ProjectRole.OWNER, 
    ProjectRole.MEMBER
);
```

### HTTP Status Codes

| Code | Meaning | When It's Returned |
|------|---------|-------------------|
| `200` | OK | Successful GET/PUT request |
| `201` | Created | Successful POST request |
| `204` | No Content | Successful DELETE request |
| `400` | Bad Request | Invalid input data |
| `401` | Unauthorized | Missing or invalid JWT token |
| `403` | Forbidden | Valid token but insufficient permissions |
| `404` | Not Found | Resource doesn't exist |
| `500` | Server Error | Unexpected server error |

---

## 🧪 Testing

### Test Coverage: 35/35 Passing ✅

**Test Breakdown:**
- ✅ 8 Authentication tests (register, login, tokens)
- ✅ 4 Security tests (invalid token, missing token, etc.)
- ✅ 5 Project management tests
- ✅ 4 Project member RBAC tests
- ✅ 9 Task RBAC tests (permissions validation)
- ✅ 4 Task query tests (filtering, pagination)
- ✅ 3 Admin feature tests
- ✅ 2 Redis cache tests

### Running Tests

**Import Postman Collection:**
1. Download [Postman Collection](docs/FINAL_CORRECTED_Postman_Collection.json)
2. Import into Postman
3. Set base URL variable: `http://localhost:8080`
4. Run collection

**Expected Results:**
```
✅ 35 tests passing
❌ 0 tests failing
⏱️ Total time: ~3-4 seconds
```

### Manual API Testing

```bash
# 1. Register admin user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","email":"admin@test.com","password":"admin123","fullName":"Admin","role":"ADMIN"}'

# 2. Login and get token
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"admin","password":"admin123"}' \
  | jq -r '.accessToken')

# 3. Create project
curl -X POST http://localhost:8080/api/projects \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Project","description":"Testing API"}'

# 4. Create task
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"First Task","projectId":1,"status":"TODO","priority":"HIGH"}'
```

---

## ⚙️ Configuration

### Environment Variables

Create `.env` file in project root:

```properties
# Database Configuration
DB_URL=jdbc:postgresql://localhost:5432/taskmanager_db
DB_USERNAME=postgres
DB_PASSWORD=postgres

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT Configuration
JWT_SECRET=your-very-long-secret-key-at-least-256-bits
JWT_EXPIRATION=86400000

# Application Configuration
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080
```

### Application Profiles

**Development (`application-dev.yml`):**
```yaml
spring:
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update
  cache:
    redis:
      time-to-live: 3600000  # 1 hour

logging:
  level:
    com.taskmanager: DEBUG
```

**Production (`application-prod.yml`):**
```yaml
spring:
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate
  cache:
    redis:
      time-to-live: 3600000

logging:
  level:
    com.taskmanager: INFO
```

### Docker Compose Setup

`docker-compose.yml`:
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: taskmanager-postgres
    environment:
      POSTGRES_DB: taskmanager_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    container_name: taskmanager-redis
    ports:
      - "6379:6379"
    command: redis-server --appendonly yes
    volumes:
      - redis-data:/data

volumes:
  postgres-data:
  redis-data:
```

---

## 🚀 Performance

### Caching Strategy

**Redis Cache Configuration:**
- **User Cache**: TTL 1 hour, Cache-aside pattern
- **Project Cache**: TTL 1 hour, Write-through
- **Task Cache**: TTL 30 minutes, Cache invalidation on updates

**Performance Metrics:**
- **Cached requests**: < 40ms average response time
- **Database queries**: < 100ms average
- **Authentication**: ~100ms (includes BCrypt hashing)
- **Pagination**: Efficient with `LIMIT` and `OFFSET`

### Database Optimization

**Indexed Columns:**
- `users.username` (UNIQUE)
- `users.email` (UNIQUE)
- `projects.owner_id`
- `tasks.project_id`
- `tasks.status`
- `tasks.priority`
- `tasks.assigned_to`

**Connection Pooling (HikariCP):**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
```

---

## 📝 Project Structure

```
task-management-api/
│
├── .gitignore
├── mvnw.cmd
├── pom.xml
├── README.md
│
├── docker/
│   ├── docker-compose.yml
│   └── Dockerfile
│
├── docs/
│   └── Postman_Collection.json
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/taskmanager/
│   │   │       │
│   │   │       ├── TaskManagementApplication.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   ├── CorsConfig.java
│   │   │       │   ├── JwtAuthenticationFilter.java
│   │   │       │   ├── RedisConfig.java
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   └── WebSocketConfig.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── ProjectController.java
│   │   │       │   ├── RedisDebugController.java
│   │   │       │   ├── TaskController.java
│   │   │       │   └── UserController.java
│   │   │       │
│   │   │       ├── dto/
│   │   │       │   ├── AddMemberRequest.java
│   │   │       │   ├── AuthRequest.java
│   │   │       │   ├── AuthResponse.java
│   │   │       │   ├── PageResponse.java
│   │   │       │   ├── ProjectCreateRequest.java
│   │   │       │   ├── ProjectDto.java
│   │   │       │   ├── ProjectMemberDto.java
│   │   │       │   ├── ProjectUpdateRequest.java
│   │   │       │   ├── RefreshTokenRequest.java
│   │   │       │   ├── RegisterRequest.java
│   │   │       │   ├── TaskCreateRequest.java
│   │   │       │   ├── TaskDto.java
│   │   │       │   ├── TaskFilterRequest.java
│   │   │       │   ├── TaskUpdateRequest.java
│   │   │       │   ├── UserDto.java
│   │   │       │   ├── UserSearchDto.java
│   │   │       │   ├── UserUpdateRequest.java
│   │   │       │   └── WebSocketMessage.java
│   │   │       │
│   │   │       ├── entity/
│   │   │       │   ├── Project.java
│   │   │       │   ├── ProjectMember.java
│   │   │       │   ├── ProjectMemberId.java
│   │   │       │   ├── Task.java
│   │   │       │   └── User.java
│   │   │       │
│   │   │       ├── enums/
│   │   │       │   ├── ProjectRole.java
│   │   │       │   ├── Role.java
│   │   │       │   ├── TaskPriority.java
│   │   │       │   └── TaskStatus.java
│   │   │       │
│   │   │       ├── exception/
│   │   │       │   ├── ErrorResponse.java
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── ResourceNotFoundException.java
│   │   │       │   └── UnauthorizedException.java
│   │   │       │
│   │   │       ├── repository/
│   │   │       │   ├── ProjectMemberRepository.java
│   │   │       │   ├── ProjectRepository.java
│   │   │       │   ├── TaskRepository.java
│   │   │       │   └── UserRepository.java
│   │   │       │
│   │   │       ├── security/
│   │   │       │   ├── JwtTokenProvider.java
│   │   │       │   └── UserPrincipal.java
│   │   │       │
│   │   │       ├── service/
│   │   │       │   ├── AuthorizationService.java
│   │   │       │   ├── AuthService.java
│   │   │       │   ├── CustomUserDetailsService.java
│   │   │       │   ├── ProjectService.java
│   │   │       │   ├── TaskService.java
│   │   │       │   ├── UserService.java
│   │   │       │   └── WebSocketService.java
│   │   │       │
│   │   │       └── websocket/
│   │   │           └── TaskUpdateHandler.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   │
│   └── test/
│       └── java/
│           └── com/taskmanager/
│
└── (build directories excluded: target/, generated-sources/)


```

---

## 🔧 Troubleshooting

### Common Issues

**Issue: Port 8080 already in use**
```bash
# Solution: Change port in application.yml
server:
  port: 8081
```

**Issue: Redis connection refused**
```bash
# Verify Redis is running
docker ps | grep redis

# Restart Redis
docker-compose restart redis
```

**Issue: PostgreSQL authentication failed**
```bash
# Check credentials match docker-compose.yml
spring:
  datasource:
    username: postgres
    password: postgres
```

**Issue: JWT token invalid**
```bash
# Ensure JWT secret is at least 256 bits (32 characters)
jwt:
  secret: your-secret-key-min-32-characters
```



## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---



## 📊 Project Stats

- **Lines of Code**: ~2,500
- **API Endpoints**: 20+
- **Test Coverage**: 35/35 passing
- **Response Time**: < 40ms (cached)
- **Database Tables**: 4
- **Docker Services**: 2 (PostgreSQL, Redis)

---


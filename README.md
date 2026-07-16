# Contact Management Assessment

A full-stack contact management application built using **Angular 21** and **Spring Boot 4.1 (Java 17)**. The application allows authenticated users to manage contact records stored in a **PostgreSQL** database. It implements all the requirements for both **Level 1** and **Level 2** of the assessment.

---

# Features

## Level 1 – Contact Management

- Create new contacts
- View all saved contacts
- Reactive form with client-side validation
- Server-side validation using Bean Validation
- Persistent storage using PostgreSQL
- Automatic refresh of the contacts list after creating a record

## Level 2 – Authentication

- User login
- JWT-based authentication
- Protected dashboard
- Route Guard to prevent unauthorized access
- HTTP Interceptor to attach JWT tokens automatically
- Protected REST API endpoints
- Logout functionality

---

# Tech Stack

## Frontend

- Angular 21
- TypeScript
- Angular Router
- Reactive Forms
- Angular HTTP Client

## Backend

- Java 17
- Spring Boot 4.1
- Spring Security
- Spring Data JPA
- JWT Authentication
- Maven

## Database

- PostgreSQL

---

# Project Structure

```
contact-management-assessment
│
├── backend
│   ├── src
│   ├── pom.xml
│   └── ...
│
├── frontend
│   ├── src
│   ├── package.json
│   └── ...
│
└── README.md
```

---

# Prerequisites

Before running the project, ensure the following software is installed:

- Java 17 or later
- Node.js 20 or later
- npm
- PostgreSQL
- Maven (or use the included Maven Wrapper)

---

# Setup Instructions

## 1. Clone the Repository

```bash
git clone <repository-url>

cd contact-management-assessment
```

---

## 2. Configure PostgreSQL

Create the database:

```bash
createdb assesment
```

If your PostgreSQL username or password differs from the defaults, update the database configuration in:

```
backend/src/main/resources/application.properties
```

Example configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/assesment
spring.datasource.username=<your_postgres_username>
spring.datasource.password=<your_postgres_password>
```

The database schema is created automatically when the application starts.

```
spring.jpa.hibernate.ddl-auto=update
```

---

## 3. Run the Backend

Navigate to the backend folder.

```bash
cd backend
```

Run the application.

Mac/Linux

```bash
./mvnw spring-boot:run
```

Windows

```bash
mvnw.cmd spring-boot:run
```

Backend runs on:

```
http://localhost:8080
```

---

## 4. Seed Users

On the first application startup, the backend automatically creates demo users.

| Email             | Password    |
| ----------------- | ----------- |
| test@example.com  | Password123 |
| alice@example.com | Password123 |
| bob@example.com   | Password123 |

The users are seeded only once. Existing users are not overwritten.

---

## 5. Run the Frontend

Open another terminal.

```bash
cd frontend
```

Install dependencies.

```bash
npm install
```

Start Angular.

```bash
npm start
```

The application runs at

```
http://localhost:4200
```

Login using one of the seeded users.

---

# API Endpoints

## Authentication

| Method | Endpoint        | Authentication | Description                      |
| ------ | --------------- | -------------- | -------------------------------- |
| POST   | /api/auth/login | Public         | Authenticate user and return JWT |
| GET    | /api/auth/me    | Bearer Token   | Returns currently logged-in user |

---

## Contacts

| Method | Endpoint      | Authentication | Description           |
| ------ | ------------- | -------------- | --------------------- |
| GET    | /api/contacts | Bearer Token   | Returns all contacts  |
| POST   | /api/contacts | Bearer Token   | Creates a new contact |

---

# Request Examples

## Login

POST

```
/api/auth/login
```

```json
{
  "email": "test@example.com",
  "password": "Password123"
}
```

Response

```json
{
  "token": "<jwt_token>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": 1,
    "email": "test@example.com"
  }
}
```

---

## Create Contact

POST

```
/api/contacts
```

```json
{
  "name": "John Doe",
  "address": "123 Main Street",
  "phone": "1234567890"
}
```

---

# Validation

## Frontend Validation

- Name
  - Required
  - Minimum length of 3 characters

- Address
  - Required

- Phone Number
  - Required
  - Must be a valid 10-digit number

- Submit button remains disabled until the form is valid.

---

## Backend Validation

Validation is implemented using Spring Bean Validation.

- Name is required and must be at least 3 characters
- Address is required
- Phone number is required and must be a valid 10-digit number
- Invalid requests return HTTP 400 with field-level validation errors.

Example:

```json
{
  "status": 400,
  "error": "Validation failed",
  "fieldErrors": {
    "phone": "Phone number must be exactly 10 digits"
  }
}
```

---

# Authentication Flow

1. User logs in with email and password.
2. Backend validates credentials.
3. JWT token is returned.
4. Angular stores the token in Session Storage.
5. HTTP Interceptor automatically attaches the Authorization header.
6. Route Guard prevents unauthenticated users from accessing the dashboard.
7. Spring Security validates the JWT for protected endpoints.

---

# Security

- Passwords are encrypted using BCrypt.
- JWT authentication protects all contact endpoints.
- Passwords are never returned in API responses.
- Protected endpoints require a valid Bearer Token.
- Unauthorized requests return HTTP 401.

---

# Error Handling

The API returns appropriate HTTP status codes.

| Status | Description                        |
| ------ | ---------------------------------- |
| 200    | Success                            |
| 201    | Contact created                    |
| 400    | Validation failed                  |
| 401    | Invalid credentials / Unauthorized |
| 500    | Internal server error              |

---

# Design Decisions

- PostgreSQL was chosen to provide persistent relational storage.
- Spring Data JPA simplifies data access and persistence.
- Reactive Forms were used for scalable client-side validation.
- JWT authentication provides a stateless authentication mechanism.
- Angular HTTP Interceptors automatically attach authentication tokens.
- Session Storage was selected for simplicity during development.

---

# Assumptions & Trade-offs

### Database

PostgreSQL is used as the persistence layer. Hibernate is configured with `ddl-auto=update` to automatically create and update the schema during development.

### Authentication

All contact endpoints require a valid JWT token. Users must authenticate before accessing the dashboard or performing any contact operations.

### Token Storage

JWT tokens are stored in Session Storage. This keeps users logged in only for the current browser session and clears the token when the tab is closed. While this approach is simple for development, an HttpOnly cookie would provide better protection against XSS attacks in production.

### Secrets

Database credentials and the JWT signing secret are stored in the project configuration for demonstration purposes. In production, these values should be supplied through environment variables or a secrets management solution.

### Demo Users

Three demo users are automatically created when the application starts for the first time. Existing users are preserved on subsequent application restarts.

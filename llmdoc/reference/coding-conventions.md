# Coding Conventions

## 1. Core Summary

This document defines the essential coding standards for the physical fitness test management system, covering backend (Java/Spring Boot), frontend (Vue.js), database design, and general practices.

## 2. Java/Spring Boot Backend

### Package Structure
```
com.fitness.test
├── controller    // REST endpoints
├── service       // Business logic
├── repository    // Data access
├── model         // Domain entities
├── dto           // Data transfer objects
├── config        // Configuration classes
└── exception     // Custom exceptions
```

### Naming Conventions
- **Classes**: PascalCase (e.g., `StudentController`, `TestRecordService`)
- **Methods**: camelCase (e.g., `getStudentById`, `calculateScore`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `MAX_RETRY_COUNT`)
- **Packages**: lowercase (e.g., `controller`, `service`)

### REST API Design
- **Base Path**: `/api/v1`
- **Resource Naming**: Plural nouns (e.g., `/api/v1/students`, `/api/v1/test-records`)
- **HTTP Methods**: GET (read), POST (create), PUT (update), DELETE (remove)
- **Response Format**: JSON with consistent structure (`{ "code": 200, "data": {...}, "message": "success" }`)

## 3. Vue.js Frontend

### Component Naming
- **Files**: PascalCase (e.g., `StudentList.vue`, `TestRecordForm.vue`)
- **Component Registration**: PascalCase in script, kebab-case in templates

### File Structure
```
src/
├── components/   // Reusable components
├── views/        // Page-level components
├── router/       // Route definitions
├── store/        // State management (Pinia/Vuex)
├── api/          // API service modules
├── utils/        // Helper functions
└── assets/       // Static resources
```

### State Management
- Use Pinia for centralized state
- Store modules by feature (e.g., `studentStore`, `testRecordStore`)

## 4. Database Conventions

### Table Naming
- **Format**: snake_case, plural (e.g., `students`, `test_records`, `fitness_standards`)

### Column Naming
- **Format**: snake_case (e.g., `student_id`, `test_date`, `created_at`)
- **Primary Key**: `id` (BIGINT, auto-increment)
- **Foreign Key**: `{referenced_table}_id` (e.g., `student_id`, `class_id`)
- **Timestamps**: `created_at`, `updated_at` (DATETIME)

### Constraints
- Always define foreign key constraints
- Use NOT NULL for required fields
- Add indexes on frequently queried columns

## 5. General Practices

### Code Formatting
- **Indentation**: 4 spaces (Java), 2 spaces (Vue/JS)
- **Line Length**: Max 120 characters
- **Braces**: K&R style for Java, consistent formatting for JS

### Comments
- **Principle**: Code should be self-explanatory
- **When to Comment**: Complex algorithms, non-obvious business rules, public API methods
- **Avoid**: Redundant comments that restate code

### Error Handling
- **Backend**: Use custom exception classes, global exception handler (`@ControllerAdvice`)
- **Frontend**: Centralized error interceptor in Axios, user-friendly error messages
- **Logging**: Use SLF4J with appropriate log levels (ERROR for exceptions, INFO for key operations)

## 6. Source of Truth

- **Backend Code**: `src/main/java/com/fitness/test/`
- **Frontend Code**: `src/`
- **Database Schema**: `src/main/resources/db/migration/` (Flyway migrations)
- **API Documentation**: Swagger/OpenAPI spec at `/api/v1/swagger-ui.html`

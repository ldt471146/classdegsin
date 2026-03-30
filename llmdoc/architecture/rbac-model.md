# RBAC Model Architecture

## 1. Identity

- **What it is:** Role-Based Access Control system for the Physical Fitness Test Management System.
- **Purpose:** Enforce differentiated access permissions for students, PE teachers, and administrators.

## 2. Core Components

- `src/main/java/security/RoleEnum.java` (STUDENT, TEACHER, ADMIN): Defines three system roles.
- `src/main/java/security/PermissionMatrix.java` (checkPermission): Maps roles to allowed operations.
- `src/main/java/entity/User.java` (roleId, permissions): User entity with role assignment.
- `src/main/java/security/DataAccessFilter.java` (filterByRole): Implements data-level access control.

## 3. Role Hierarchy

**STUDENT (学生)**
- View own test records
- Query personal historical data
- View personal statistical reports

**TEACHER (体育教师)**
- All STUDENT permissions
- Input/edit test data for assigned classes
- Batch import via Excel
- Query data for assigned classes
- Generate class-level statistical reports

**ADMIN (管理部门)**
- All TEACHER permissions
- Manage user accounts and role assignments
- Access all system data (school-wide)
- Configure validation rules
- Manage smart device integrations
- System monitoring and logs

## 4. Execution Flow (LLM Retrieval Map)

**Authentication & Authorization:**
1. **Login Request:** `src/main/java/controller/AuthController.java:login()` receives credentials.
2. **Validation:** `src/main/java/service/AuthService.java:authenticate()` verifies user against database.
3. **Token Generation:** `src/main/java/security/JwtTokenProvider.java:createToken()` generates JWT with role claims.
4. **Request Interception:** `src/main/java/security/JwtAuthenticationFilter.java:doFilter()` validates token on each request.
5. **Permission Check:** `src/main/java/security/PermissionMatrix.java:checkPermission()` verifies operation against role.
6. **Data Filtering:** `src/main/java/security/DataAccessFilter.java:filterByRole()` applies data-level restrictions.

## 5. Design Rationale

- **Separation of Concerns:** Authentication (identity verification) is decoupled from authorization (permission checking).
- **Data-Level Control:** Beyond operation permissions, data visibility is filtered by role (e.g., students see only their own records).
- **Stateless Security:** JWT tokens enable horizontal scaling without session storage.

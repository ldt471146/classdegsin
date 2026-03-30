# Authentication Flow Architecture

## 1. Identity

- **What it is:** User authentication and session management system.
- **Purpose:** Securely verify user identity and maintain authenticated sessions.

## 2. Core Components

- `src/main/java/controller/AuthController.java` (login, logout): Handles authentication endpoints.
- `src/main/java/service/AuthService.java` (authenticate, validateToken): Core authentication logic.
- `src/main/java/security/JwtTokenProvider.java` (createToken, validateToken, extractClaims): JWT token operations.
- `src/main/java/security/JwtAuthenticationFilter.java` (doFilter): Intercepts and validates requests.
- `src/main/java/security/PasswordEncoder.java` (encode, matches): Password hashing with BCrypt.
- `src/main/java/config/SecurityConfig.java` (configure): Spring Security configuration.

## 3. Execution Flow (LLM Retrieval Map)

**Login Process:**
1. **Request:** Frontend sends POST to `/api/auth/login` with `{username, password}`.
2. **Controller:** `AuthController.java:login()` receives request.
3. **Service:** `AuthService.java:authenticate()` queries user from database.
4. **Password Verification:** `PasswordEncoder.java:matches()` compares hashed passwords.
5. **Token Generation:** `JwtTokenProvider.java:createToken()` creates JWT with user ID, role, expiration (24h).
6. **Response:** Returns `{token, userInfo, role}` to frontend.

**Authenticated Request:**
1. **Request:** Frontend includes `Authorization: Bearer <token>` header.
2. **Filter:** `JwtAuthenticationFilter.java:doFilter()` intercepts request.
3. **Token Validation:** `JwtTokenProvider.java:validateToken()` checks signature and expiration.
4. **Context Setup:** Extracts user info and sets `SecurityContextHolder`.
5. **Controller:** Business logic executes with authenticated user context.

**Logout Process:**
1. **Request:** Frontend sends POST to `/api/auth/logout`.
2. **Token Invalidation:** Add token to blacklist (Redis cache with TTL).
3. **Response:** Returns success status.
4. **Frontend:** Clears local token storage.

## 4. Security Measures

- **Password Storage:** BCrypt hashing with salt (never store plaintext).
- **Token Expiration:** 24-hour validity, requires re-login after expiration.
- **HTTPS Only:** All authentication traffic encrypted in transit.
- **Token Blacklist:** Logout invalidates tokens immediately via Redis.

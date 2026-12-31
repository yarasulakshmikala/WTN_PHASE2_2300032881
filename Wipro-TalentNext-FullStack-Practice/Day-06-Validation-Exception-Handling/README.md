# Secure Employee Management REST API with JWT

A Java 21 Spring Boot REST API demonstrating password-based registration/login, BCrypt hashing, signed expiring JWTs, stateless Spring Security, role-based employee access, input validation, and automated testing with H2.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA
- Spring Security and Spring Security Crypto
- JJWT 0.12.7 for signed JWT creation and validation
- MySQL Connector/J for local development; H2 for tests
- Jakarta Bean Validation
- JUnit 5, Mockito, Spring Boot Test, and MockMvc
- Springdoc OpenAPI / Swagger UI

## Architecture and project structure

```text
src/
|-- main/
|   |-- java/com/example/secureemployeeapi/
|   |   |-- config/       Security chain, clock, and OpenAPI configuration
|   |   |-- controller/  Public auth and protected employee routes
|   |   |-- dto/         Validated request, response, and token records
|   |   |-- entity/      UserAccount, UserRole, and Employee JPA models
|   |   |-- exception/   API errors and global exception handling
|   |   |-- repository/  UserRepository and EmployeeRepository
|   |   |-- security/    JWT service/filter and UserDetails loading
|   |   |-- service/     Registration, login, and employee business rules
|   |   `-- SecureEmployeeApiApplication.java
|   `-- resources/application.properties
`-- test/
    |-- java/com/example/secureemployeeapi/
    |   |-- integration/ Full Spring Security + H2 + MockMvc workflows
    |   |-- repository/  H2 persistence tests
    |   |-- security/    JWT creation/expiry/invalid-token tests
    |   `-- service/     Mockito service tests
    `-- resources/application.properties  Test-only JWT fixture
postman/Secure Employee Management API.postman_collection.json
```

Controllers accept/return DTOs rather than JPA entities, so password hashes never appear in JSON. Constructor injection is used throughout. The `UserAccount` role is persisted as an enum and translated to Spring authorities named `ROLE_USER` and `ROLE_ADMIN`.

## Authentication vs. authorization

- **Authentication** answers “Who are you?” The public login route checks a username/password using Spring Security's `AuthenticationManager`.
- **Authorization** answers “What may you do?” A valid token with `ROLE_USER` can read an individual employee or use department/designation searches. `ROLE_ADMIN` can also list all employees and create, update, or delete employees.
- Public registration always assigns `USER`; clients cannot submit a role to become an administrator.

## JWT workflow

1. A user registers with `POST /api/auth/register`. The server stores only a BCrypt password hash.
2. The user logs in at `POST /api/auth/login`. The authentication manager checks the submitted password against the stored hash.
3. On success, the app signs a JWT with the configured secret. The response includes token type and lifetime.
4. The client sends `Authorization: Bearer <token>` with employee API calls.
5. The JWT filter verifies signature and expiration, loads the current user/role from the database, and sets the request's `SecurityContext`.
6. Spring Security's filter-chain rules and method-level `@PreAuthorize` checks enforce permissions. No HTTP session is used.

The application returns `401 Unauthorized` for missing, invalid, expired, or bad-credential authentication, and `403 Forbidden` when an authenticated user lacks the required role.

## BCrypt password hashing

`BCryptPasswordEncoder` salts and hashes passwords before persistence. Authentication calls `matches` through Spring Security's DAO provider; it never decrypts a stored value. The registration response includes user details and role, but never a password or hash.

## Role permissions and API endpoints

Base URL: `http://localhost:8086`

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new USER |
| POST | `/api/auth/login` | Public | Authenticate and receive JWT |
| GET | `/api/employees` | ADMIN | List all employees |
| GET | `/api/employees/{id}` | USER, ADMIN | Get employee by ID |
| POST | `/api/employees` | ADMIN | Create employee |
| PUT | `/api/employees/{id}` | ADMIN | Update employee |
| DELETE | `/api/employees/{id}` | ADMIN | Delete employee |
| GET | `/api/employees/department/{department}` | USER, ADMIN | Search department |
| GET | `/api/employees/designation/{designation}` | USER, ADMIN | Search designation |

Employee JSON:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": "Engineering",
  "salary": 92000.00,
  "designation": "Developer"
}
```

Registration JSON:

```json
{
  "username": "asha",
  "email": "asha@example.com",
  "password": "UserPass123!"
}
```

Registration returns `201 Created` with a safe user view. Login returns:

```json
{
  "token": "<signed-JWT>",
  "tokenType": "Bearer",
  "expiresInSeconds": 900
}
```

## Security filter chain

`SecurityConfig` disables CSRF for this stateless bearer-token API and disables HTTP Basic, form login, and logout. It sets `SessionCreationPolicy.STATELESS`, permits only registration/login and API documentation, restricts employee routes by HTTP method and role, and installs `JwtAuthenticationFilter` before Spring's username/password filter. Method-level `@PreAuthorize` rules repeat the sensitive service permissions as defense in depth. No permissive CORS policy is enabled; configure a specific trusted origin list if a separate browser frontend needs cross-origin access.

## Database and environment variables

Create a local MySQL database:

```sql
CREATE DATABASE secure_employee_api;
```

PowerShell configuration:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/secure_employee_api?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:JWT_EXPIRATION_MS = "900000"
```

Create a fresh, random Base64-encoded key of at least 32 bytes and set it as `JWT_SECRET`. Do not reuse the example test fixture or commit a real key:

```powershell
$randomBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($randomBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($randomBytes)
$rng.Dispose()
```

The application deliberately has no production JWT-secret default. Startup fails if `JWT_SECRET` is absent, invalid Base64, or decodes to fewer than 32 bytes. The sample `src/test/resources/application.properties` secret is for isolated automated tests only.

### Promoting an administrator

Registration cannot assign admin privileges. After registering a trusted account, use a protected administrative provisioning process or, for this local practice exercise only, update its role directly in MySQL:

```sql
UPDATE app_users SET user_role = 'ADMIN' WHERE username = 'admin';
```

Log in again after promotion; the JWT filter reloads the account's current role from the database on each request.

## Run the application

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: `http://localhost:8086/swagger-ui/index.html`  
OpenAPI JSON: `http://localhost:8086/v3/api-docs`

Use the Swagger **Authorize** control and enter the token value; the UI adds the `Bearer` prefix for protected endpoints.

## Test APIs with Postman

Import `postman/Secure Employee Management API.postman_collection.json`.

1. Run **Register USER**, then **Login as USER**; the login test saves `userToken`.
2. Use USER requests to read a specific employee and observe `403` for list-all or write operations.
3. To exercise ADMIN endpoints, provision/promote a trusted account using the setup above, run **Login as ADMIN**, and use the `adminToken` requests.
4. The collection includes invalid login, missing/invalid token, protected reads, ADMIN CRUD, and role-denial examples.

## Automated tests

Run the complete Maven suite:

```powershell
.\mvnw.cmd clean package
```

- `JwtServiceTest` covers token creation, subject extraction, expiry, and malformed tokens with a controllable clock.
- Service tests use Mockito for registration, duplicate checks, password encoding, login outcomes, employee operations, and repository delegation.
- `@DataJpaTest` tests validate actual H2 persistence, repository finders, unique constraints, role, and creation timestamp.
- `@SpringBootTest` + MockMvc tests exercise the real filter chain, controllers, services, repositories, BCrypt, JWT roles, 401/403 responses, employee CRUD/search, registration/login, and OpenAPI metadata against H2.

The test-only JWT fixture and in-memory datasource are isolated from local MySQL configuration. These tests do not prove that a separate MySQL server is reachable.

## Common security errors

- **401 Unauthorized:** no token, malformed/expired token, unknown token subject, or invalid username/password. Log in again to get a new token.
- **403 Forbidden:** token is valid, but its account lacks the role for that operation.
- **400 Bad Request:** a request field is missing/invalid (for example an invalid email or weak/short password).
- **409 Conflict:** username/email already exists, or an employee email conflicts with an existing record.

## Learning outcomes

- Separate registration/login from protected business routes.
- Hash passwords with BCrypt instead of storing plaintext.
- Create and validate signed, expiring JWTs using a maintained JWT library.
- Add the token subject to Spring's authentication context through a stateless security filter.
- Apply URL and method-level role checks with least privilege.
- Test isolated service rules, JPA persistence, MVC behavior, and complete security workflows at different levels.

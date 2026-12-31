# College Course Enrollment Management System

A Java 21 Spring Boot REST API for managing college departments, students, student profiles, courses, and course enrollments. This project focuses on JPA associations: a one-to-one profile, a one-to-many department roster, and a many-to-many student/course enrollment.

## Technologies

- Java 21 and Maven
- Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA
- Hibernate ORM and MySQL Connector/J
- Jakarta Bean Validation
- H2 for isolated JPA repository tests
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Mockito

## Project structure

```text
src/
|-- main/
|   |-- java/com/example/collegeenrollment/
|   |   |-- controller/   Department, course, and student REST endpoints
|   |   |-- dto/          Validated request and JSON response records
|   |   |-- entity/       Department, Student, StudentProfile, and Course
|   |   |-- exception/    API error model and global exception handling
|   |   |-- repository/   Spring Data JpaRepository interfaces
|   |   |-- service/      Transactions, validation rules, and entity mapping
|   |   `-- CollegeEnrollmentApplication.java
|   `-- resources/application.properties
`-- test/java/com/example/collegeenrollment/
    |-- controller/       MockMvc request, validation, and error tests
    |-- repository/       H2-backed JPA relationship tests
    `-- service/          Service business-rule and enrollment tests
postman/College Course Enrollment Management.postman_collection.json
```

## Database setup

Install/start MySQL and create the schema:

```sql
CREATE DATABASE college_enrollment;
```

The application uses `spring.jpa.hibernate.ddl-auto=update` to create/update tables while learning. For production, use a migration tool and a deliberate schema lifecycle instead.

## Environment variables

Database connection settings come from environment variables, not credentials committed to the project. PowerShell example:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/college_enrollment?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
```

The default server port is `8084`; override it with `SERVER_PORT`. Set `JPA_SHOW_SQL=true` to see Hibernate SQL while exploring queries.

## Run and test

From this directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Run all unit, controller, and H2 relationship tests, then package:

```powershell
.\mvnw.cmd clean package
```

The application requires a running MySQL server and the schema above. Automated repository tests use an isolated in-memory H2 database and do not need MySQL.

## API endpoints

Base URL: `http://localhost:8084`

### Departments

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/departments` | Create department |
| GET | `/api/departments` | List departments |
| GET | `/api/departments/{id}` | Get department |
| PUT | `/api/departments/{id}` | Update department |
| DELETE | `/api/departments/{id}` | Delete department with no students |
| GET | `/api/departments/{id}/students` | List department students |

### Courses

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/courses` | Create course |
| GET | `/api/courses` | List courses |
| GET | `/api/courses/{id}` | Get course |
| PUT | `/api/courses/{id}` | Update course |
| DELETE | `/api/courses/{id}` | Delete course with no enrollments |
| GET | `/api/courses/{id}/students` | List students enrolled in a course |

### Students, profiles, and enrollments

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/students` | Create student (profile optional) |
| GET | `/api/students` | List students with department/profile |
| GET | `/api/students/{id}` | Get student details with department/profile |
| PUT | `/api/students/{id}` | Update student; omitted profile remains unchanged |
| DELETE | `/api/students/{id}` | Delete student and owned profile/enrollment rows |
| GET | `/api/students/{id}/profile` | Get student's profile |
| PUT | `/api/students/{id}/profile` | Create or update student's profile |
| DELETE | `/api/students/{id}/profile` | Remove student's profile |
| POST | `/api/students/{id}/courses/{courseId}` | Enroll in a course (idempotent) |
| DELETE | `/api/students/{id}/courses/{courseId}` | Remove an enrollment |
| GET | `/api/students/{id}/courses` | List the student's courses |

Successful creates return `201 Created` with a `Location` header; reads and updates return `200 OK`; deletes and enrollment changes return `204 No Content`. Invalid data returns `400`, missing resources return `404`, and duplicate values or database relationship conflicts return `409`.

## Sample requests and responses

Create a department:

```json
{
  "name": "Computer Science",
  "code": "CSE"
}
```

Create a course:

```json
{
  "courseName": "Spring Data JPA",
  "courseCode": "JPA101",
  "credits": 4
}
```

Create a student and profile (use an existing department ID):

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "departmentId": 1,
  "profile": {
    "phoneNumber": "555-0101",
    "address": "12 Main Street",
    "dateOfBirth": "2002-05-10"
  }
}
```

Example student response:

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.com",
  "department": {
    "id": 1,
    "name": "Computer Science",
    "code": "CSE"
  },
  "profile": {
    "id": 1,
    "phoneNumber": "555-0101",
    "address": "12 Main Street",
    "dateOfBirth": "2002-05-10"
  }
}
```

## JPA relationships explained

- **One-to-one — Student and StudentProfile:** `Student` owns the association with `@OneToOne` and `@JoinColumn(name = "profile_id")`; the student row points to its unique profile row. `StudentProfile` is the inverse side using `mappedBy = "profile"`.
- **One-to-many / many-to-one — Department and Student:** `Student.department` is the owning `@ManyToOne` side and stores `department_id`. `Department.students` is the inverse `@OneToMany(mappedBy = "department")` collection. The owning side writes the foreign key.
- **Many-to-many — Student and Course:** `Student.courses` is the owning side with `@JoinTable`; Hibernate stores the pair of IDs in `student_course_enrollments`. `Course.students` is the inverse side with `mappedBy = "courses"`.
- **Owning and inverse sides:** Updating only an inverse collection is not enough for JPA to persist the foreign key/join row. The `Student.setDepartment`, `Student.setProfile`, `Student.enrollIn`, and `Student.removeCourse` helper methods update both in-memory sides. Service operations use these helpers before saving the owner.
- **Cascade:** Student-to-profile uses `CascadeType.ALL` and `orphanRemoval=true` because a profile is owned by one student. Department-to-students cascades only persist/merge, not removal. Course enrollment has no cascade, so deleting a student/course never accidentally deletes the other entity.
- **FetchType:** Student-to-department and collections are `LAZY` to avoid loading all related rows automatically. Student-to-profile is explicitly `EAGER` to demonstrate the one-to-one choice. `StudentRepository` uses `@EntityGraph` for student list/detail paths to load their department and profile intentionally and avoid repeated lazy-loading queries.
- **JSON and DTOs:** Controllers return DTO records and never serialize JPA entities or lazy collections. `@JsonIgnore` on association fields is an extra safeguard against accidental recursive JSON if an entity is inspected directly.
- **Transactions:** Service methods are `@Transactional`; read methods use `readOnly=true`. Relationship collections are accessed and mapped while the service transaction is open.

## Validation and OpenAPI

Student names and departments are required; email syntax and email uniqueness are checked. Department codes and course codes are unique, and course credits must be between 1 and 10. Student profile phone, address, and past date of birth are validated.

Swagger UI: `http://localhost:8084/swagger-ui/index.html`  
OpenAPI JSON: `http://localhost:8084/v3/api-docs`

## Postman

Import `postman/College Course Enrollment Management.postman_collection.json`. The create department, course, and student requests update their corresponding collection variables. Create the department and course before creating the student and running enrollment requests. Delete enrollments/students before deleting a course or department.

## Learning outcomes

- Model one-to-one, one-to-many, many-to-one, and many-to-many associations.
- Distinguish the owning and inverse sides and synchronize both sides in helper methods.
- Choose cascade and fetch strategies according to entity ownership and expected API needs.
- Avoid recursive entity serialization by returning DTOs.
- Keep lazy relationship reads inside service transactions and fetch DTO requirements deliberately.
- Validate API inputs, enforce unique fields, and return meaningful HTTP error statuses.
- Verify repository mappings against a real JPA provider using H2.

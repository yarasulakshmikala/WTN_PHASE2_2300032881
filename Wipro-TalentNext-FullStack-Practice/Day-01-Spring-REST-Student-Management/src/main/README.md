# Student Management System

## Overview
A RESTful backend application developed using Java, Spring Boot, Spring Data JPA, and MySQL to manage student records.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- REST API
- Swagger / OpenAPI
- Postman

## Features
- Create student records
- Retrieve all students
- Retrieve a student by ID
- Update student details
- Delete student records
- Input validation
- Global exception handling
- Database integration
- API documentation

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/students` | Get all students |
| GET | `/students/{id}` | Get student by ID |
| POST | `/students` | Add a student |
| PUT | `/students/{id}` | Update a student |
| DELETE | `/students/{id}` | Delete a student |

## Configuration
Configure MySQL database access through environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

## Running the Project

1. Clone the repository.
2. Configure the MySQL database.
3. Set the required environment variables.
4. Run the application:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## API Testing
Use Postman or Swagger UI to test the REST endpoints.

## Project Status
Phase 1 – Student Management REST API completed.

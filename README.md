# Siyansundu School Backend

A comprehensive Spring Boot backend application for the Siyansundu School Management System, providing RESTful APIs for student, teacher, and administrative operations.

## Features

### Authentication & Security
- **JWT-based Authentication** with secure token management
- **Admin-only User Registration** - Only administrators can create accounts
- **Role-based Access Control** (ADMIN, TEACHER, STUDENT, STAFF)
- **Password Encryption** using BCrypt
- **CORS Configuration** for frontend integration
- **Input Validation** with Bean Validation

### Core Functionality
- **Student Management** - CRUD operations for student records
- **Class Management** - Manage Form 1 to Form 6 classes
- **Teacher Management** - Handle teacher profiles and assignments
- **Assignment System** - Create, track, and grade assignments
- **Exam Management** - Schedule and manage examinations
- **Results System** - Record and calculate student results
- **Timetable Management** - Create and manage class schedules

## Tech Stack

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Security** with JWT
- **Spring Data JPA** for database operations
- **MySQL 8.0** database
- **Maven** for dependency management
- **Lombok** for reducing boilerplate code
- **Bean Validation** for input validation

## Getting Started

### Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Database Setup

1. **Create MySQL Database:**
   ```sql
   CREATE DATABASE siyansundu_db;
   ```

2. **Update Database Configuration:**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/siyansundu_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### Running the Application

1. **Navigate to the backend directory:**
   ```bash
   cd siyansundu-backend
   ```

2. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```

   Or on Windows:
   ```bash
   mvnw.cmd spring-boot:run
   ```

3. **The application will start on:** `http://localhost:8080`

## API Documentation

### Authentication Endpoints

#### User Registration (Admin Only)
```http
POST /api/auth/signup
Content-Type: application/json
Authorization: Bearer <admin-jwt-token>

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890",
  "role": "STUDENT"
}
```

#### User Login
```http
POST /api/auth/signin
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

### Admin Endpoints (Requires ADMIN role)

#### Student Management
- `GET /api/admin/students` - Get all students
- `POST /api/admin/students` - Create new student
- `GET /api/admin/students/{id}` - Get student by ID
- `PUT /api/admin/students/{id}` - Update student
- `DELETE /api/admin/students/{id}` - Delete student
- `GET /api/admin/students/search?name={name}` - Search students

#### Class Management
- `GET /api/admin/classes` - Get all classes
- `POST /api/admin/classes` - Create new class
- `GET /api/admin/classes/{id}` - Get class by ID
- `PUT /api/admin/classes/{id}` - Update class
- `DELETE /api/admin/classes/{id}` - Delete class
- `GET /api/admin/classes/level/{level}` - Get classes by level

### Student Endpoints (Requires STUDENT role)

- `GET /api/student/profile/{id}` - Get student profile
- `GET /api/student/assignments/class/{classId}` - Get assignments for class
- `POST /api/student/assignments/{assignmentId}/submit` - Submit assignment
- `GET /api/student/results/{studentId}` - Get student results
- `GET /api/student/timetable/class/{classId}` - Get class timetable

### Teacher Endpoints (Requires TEACHER role)

#### Assignment Management
- `GET /api/teacher/assignments` - Get all assignments
- `POST /api/teacher/assignments` - Create assignment
- `PUT /api/teacher/assignments/{id}` - Update assignment
- `DELETE /api/teacher/assignments/{id}` - Delete assignment
- `GET /api/teacher/assignments/class/{classId}` - Get assignments for class
- `GET /api/teacher/assignments/{assignmentId}/submissions` - Get submissions

#### Grading
- `POST /api/teacher/submissions/{submissionId}/grade` - Grade submission

#### Results Management
- `GET /api/teacher/results/exam/{examId}` - Get results for exam
- `POST /api/teacher/results` - Create result
- `PUT /api/teacher/results/{id}` - Update result
- `DELETE /api/teacher/results/{id}` - Delete result

## Data Models

### User Entity
```java
@Entity
public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Role role;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### Student Entity
```java
@Entity
public class Student {
    private Long id;
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String parentName;
    private String parentPhone;
    private String parentEmail;
    private SchoolClass schoolClass;
    private LocalDate enrollmentDate;
    private Boolean isActive;
}
```

## Security Configuration

The application uses Spring Security with JWT tokens:

- **JWT Token Expiration:** 24 hours
- **Password Encoding:** BCrypt with strength 12
- **CORS:** Configured for frontend integration
- **Authentication:** Stateless JWT-based authentication

## Database Schema

The application automatically creates the database schema on startup. Key tables include:

- `users` - User accounts and authentication
- `students` - Student information
- `teachers` - Teacher information
- `school_classes` - Class information
- `subjects` - Subject information
- `assignments` - Assignment details
- `assignment_submissions` - Student submissions
- `exams` - Exam information
- `results` - Student results
- `timetables` - Class schedules

## Development

### Project Structure
```
src/main/java/zw/siyansundu/
├── config/              # Configuration classes
├── controller/          # REST controllers
├── dto/                 # Data Transfer Objects
├── entity/              # JPA entities
├── repository/          # Data repositories
├── security/            # Security configuration
├── service/             # Business logic
└── SiyansunduApplication.java
```

### Building the Application

```bash
# Compile and package
./mvnw clean package

# Run tests
./mvnw test

# Generate JAR file
./mvnw clean package -DskipTests
```

### Default Admin Account

The application creates a default admin account on startup:
- **Username:** `admin`
- **Password:** `admin123`

## Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/siyansundu_db
spring.datasource.username=root
spring.datasource.password=password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT Configuration
app.jwtSecret=mySecretKey
app.jwtExpirationMs=86400000

# Server Configuration
server.port=8080
```

## Admin Account Creation Flow (Auto-generated Credentials)

When creating Students, Teachers, or Staff via the admin endpoints/UI, username and password are optional. If omitted, the backend will:

- Generate a unique username based on first name, last name, and the provided number (studentNumber, employeeNumber, or staffNumber), ensuring uniqueness.
- Generate a strong random password.
- Return the generated `username` and `password` in the create response so the admin can share them securely with the user.

Notes:
- Passwords are stored hashed; only the initial create response includes the plain password.
- You may still provide explicit credentials if needed; they will be used as provided.

## Testing

### Running Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=AuthControllerTest

# Run with coverage
./mvnw test jacoco:report
```

## Deployment

### Building for Production

```bash
# Create production JAR
./mvnw clean package -DskipTests

# Run production JAR
java -jar target/siyansundu-0.0.1-SNAPSHOT.jar
```

### Environment Variables

For production deployment, use environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/siyansundu_db
export SPRING_DATASOURCE_USERNAME=your-username
export SPRING_DATASOURCE_PASSWORD=your-password
export APP_JWT_SECRET=your-secret-key
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is part of the Siyansundu School Management System.

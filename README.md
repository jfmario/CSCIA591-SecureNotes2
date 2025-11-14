# VibeNotes - Secure Notes Application

A secure web application built with Spring Boot (Java) backend and Vue.js frontend, featuring user registration, authentication, profile management, and user browsing.

## Features

- User registration with unique username validation
- Secure login with JWT token authentication
- Password encryption using BCrypt
- User profile management:
  - Update profile description (up to 500 characters)
  - Upload and manage avatar images (JPEG, PNG, GIF, WebP)
- Browse all users and view their profiles and avatars
- RESTful API with Spring Boot
- Modern Vue.js frontend with navigation
- PostgreSQL database integration
- Secure file upload with validation and path traversal protection

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT (JSON Web Tokens)
- Maven

### Frontend
- Vue.js 3
- Vite
- Axios
- Modern CSS

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Node.js 16+ and npm
- PostgreSQL (running on localhost:5432)
- Database: `securenotes2` (already exists)

## Database Configuration

The application is configured to connect to:
- Host: localhost
- Port: 5432
- Username: postgres
- Password: password
- Database: securenotes2

The database tables will be created automatically by Hibernate on first run.

## Setup Instructions

### Backend Setup

1. Navigate to the project root directory
2. Build the project:
```bash
mvn clean install
```

3. Run the Spring Boot application:
```bash
mvn spring-boot:run
```

The backend will be available at `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The frontend will be available at `http://localhost:5173`

## API Endpoints

### Authentication

#### Register User
- **POST** `/api/auth/register`
- **Body:**
```json
{
  "username": "your_username",
  "password": "your_password"
}
```
- **Response:**
```json
{
  "token": "jwt_token",
  "username": "your_username",
  "message": "User registered successfully"
}
```

#### Login
- **POST** `/api/auth/login`
- **Body:**
```json
{
  "username": "your_username",
  "password": "your_password"
}
```
- **Response:**
```json
{
  "token": "jwt_token",
  "username": "your_username",
  "message": "Login successful"
}
```

### Profile Management

#### Get My Profile
- **GET** `/api/profile/me`
- **Headers:** `Authorization: Bearer {token}`
- **Response:**
```json
{
  "id": 1,
  "username": "your_username",
  "description": "Your description",
  "avatarPath": "avatars/filename.jpg",
  "createdAt": "2024-01-01T00:00:00"
}
```

#### Update Profile
- **PUT** `/api/profile/me`
- **Headers:** `Authorization: Bearer {token}`, `Content-Type: multipart/form-data`
- **Body (form data):**
  - `description` (optional): String
  - `avatar` (optional): File (image)
- **Response:**
```json
{
  "id": 1,
  "username": "your_username",
  "description": "Updated description",
  "avatarPath": "avatars/new_filename.jpg",
  "createdAt": "2024-01-01T00:00:00"
}
```

### Users

#### Get All Users
- **GET** `/api/users`
- **Headers:** `Authorization: Bearer {token}`
- **Response:**
```json
[
  {
    "id": 1,
    "username": "user1",
    "description": "User 1 description",
    "avatarPath": "avatars/avatar1.jpg",
    "createdAt": "2024-01-01T00:00:00"
  },
  {
    "id": 2,
    "username": "user2",
    "description": "User 2 description",
    "avatarPath": null,
    "createdAt": "2024-01-02T00:00:00"
  }
]
```

#### Get User by ID
- **GET** `/api/users/{id}`
- **Headers:** `Authorization: Bearer {token}`
- **Response:**
```json
{
  "id": 1,
  "username": "user1",
  "description": "User 1 description",
  "avatarPath": "avatars/avatar1.jpg",
  "createdAt": "2024-01-01T00:00:00"
}
```

### File Serving

#### Get Avatar
- **GET** `/api/files/avatars/{filename}`
- **Public endpoint** (no authentication required)
- **Response:** Image file

## Security Features

- Passwords are hashed using BCrypt (10 rounds)
- JWT tokens for stateless authentication
- CORS configured for frontend-backend communication
- Input validation on both client and server side
- SQL injection prevention through JPA/Hibernate
- Password requirements: minimum 8 characters
- Username requirements: 3-50 characters, unique
- File upload security:
  - File type validation (only JPEG, PNG, GIF, WebP)
  - File size limit (5MB)
  - Path traversal protection
  - UUID-based filename generation
  - Secure file storage

## File Upload

- **Allowed file types:** JPEG, JPG, PNG, GIF, WebP
- **Maximum file size:** 5MB
- **Storage location:** `uploads/avatars/` (relative to project root)
- **Filename format:** UUID-based to prevent collisions and security issues
- **Database storage:** Relative path (e.g., `avatars/uuid.jpg`)

## Frontend Features

- **Login/Registration:** Secure authentication with JWT tokens
- **Profile Page:** 
  - View and update profile description
  - Upload and change avatar
  - Real-time character count for description
- **Users List:** 
  - Browse all registered users
  - View user profiles with avatars and descriptions
  - Responsive grid layout
- **Navigation:** 
  - Easy navigation between pages
  - Persistent authentication state
  - Logout functionality

## Production Considerations

Before deploying to production, make sure to:

1. **Change JWT Secret**: Update `jwt.secret` in `application.properties` to a strong, random secret key
2. **Use Environment Variables**: Store sensitive configuration (database credentials, JWT secret) in environment variables
3. **Enable HTTPS**: Configure SSL/TLS certificates for secure communication
4. **Database Security**: Use strong database passwords and restrict access
5. **Rate Limiting**: Implement rate limiting to prevent brute force attacks
6. **Logging**: Configure proper logging and monitoring
7. **Error Handling**: Avoid exposing sensitive error information in production
8. **CORS**: Restrict CORS to specific domains in production
9. **File Storage**: 
   - Use cloud storage (AWS S3, Google Cloud Storage) for production
   - Implement file cleanup for deleted avatars
   - Set up proper backup strategies
10. **Image Processing**: Consider adding image resizing/optimization for better performance
11. **Content Security Policy**: Implement CSP headers for additional security
12. **Input Sanitization**: Add HTML sanitization for user descriptions if allowing HTML in the future

## Development

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
# Backend
mvn clean package

# Frontend
cd frontend
npm run build
```

## Project Structure

```
SecureNotes2/
├── src/
│   └── main/
│       ├── java/com/vibenotes/
│       │   ├── controller/     # REST controllers
│       │   │   ├── AuthController.java
│       │   │   ├── ProfileController.java
│       │   │   ├── UsersController.java
│       │   │   └── FileController.java
│       │   ├── dto/            # Data Transfer Objects
│       │   │   ├── RegisterRequest.java
│       │   │   ├── LoginRequest.java
│       │   │   ├── AuthResponse.java
│       │   │   ├── UpdateProfileRequest.java
│       │   │   └── UserProfileResponse.java
│       │   ├── entity/         # JPA entities
│       │   │   └── User.java
│       │   ├── repository/     # Data repositories
│       │   │   └── UserRepository.java
│       │   ├── security/       # Security configuration
│       │   │   ├── SecurityConfig.java
│       │   │   ├── UserDetailsServiceImpl.java
│       │   │   └── jwt/
│       │   │       └── JwtAuthenticationFilter.java
│       │   ├── service/        # Business logic
│       │   │   ├── UserService.java
│       │   │   └── FileStorageService.java
│       │   ├── util/           # Utility classes
│       │   │   └── JwtUtil.java
│       │   └── VibeNotesApplication.java
│       └── resources/
│           └── application.properties
├── frontend/
│   ├── src/
│   │   ├── App.vue
│   │   ├── Profile.vue
│   │   ├── UsersList.vue
│   │   ├── main.js
│   │   └── style.css
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── uploads/
│   └── avatars/                # Avatar storage directory
├── pom.xml
└── README.md
```

## License

This project is for educational purposes.

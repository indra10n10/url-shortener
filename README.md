# URL Shortener

A secure URL shortening application built using Java and Spring Boot. It allows users to create short URLs, manage their links, and track click analytics.

## Features

- **User Authentication:** User registration and login using JWT authentication.
- **URL Shortening:** Convert long URLs into short, shareable links.
- **URL Management:** Create, update, and manage shortened URLs.
- **URL Redirection:** Redirect visitors to the original destination.
- **Click Analytics:** Track URL clicks and view daily click statistics.
- **Role-Based Access Control:** Separate user and administrator permissions.
- **Rate Limiting:** Protect endpoints against excessive requests.
- **Input Validation:** Validate incoming requests and handle errors consistently.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| MySQL | Relational database |
| JWT | Token-based authentication |
| Maven | Dependency management and build |
| JUnit | Testing |

## Project Structure

```text
src/
├── main/
│   ├── java/com/urlshortener/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── interceptor/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── util/
│   └── resources/
│       └── application.properties/
└── test/
    └── java/com/urlshortener/
```

## Prerequisites

- Java (version specified in `pom.xml`)
- MySQL
- Maven (or the included Maven Wrapper)

## Configuration

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL database connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secret key used for JWT signing |
| `JWT_EXPIRATION` | JWT expiration time in milliseconds |

The default database URL is:

```text
jdbc:mysql://localhost:3306/url_shortener
```

Never commit actual database credentials or JWT secrets to version control.

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/indra10n10/url-shortener.git
cd url-shortener
```

2. Configure the required environment variables.

3. Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or on Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application runs on:

```text
http://localhost:8080
```

## Running Tests

On Windows:

```powershell
.\mvnw.cmd test
```

On Linux/macOS:

```bash
./mvnw test
```

## API Documentation

The project includes OpenAPI configuration for API documentation. Check the application's OpenAPI configuration for the documentation endpoints.

## Security

- JWT-based authentication.
- Password hashing.
- Role-based authorization.
- Request validation.
- Rate limiting.
- Environment-based secret configuration.

## Author

**Indra**

GitHub: https://github.com/indra10n10

---

This project is developed as a backend engineering project using Spring Boot and MySQL.

# AGENTS.md - AI Agent Guide for OWASP Library Project

## Project Overview
Spring Boot library management system (University of Cassino - "unicas") with **intentional OWASP Top 10 (2025) vulnerabilities** for educational purposes.

- **Spring Boot**: 3.2.5
- **Java**: 17
- **Build tool**: Maven (via wrapper)
- **Database**: H2 in-memory
- **App name**: `OWASP-Biblioteca`
- **OWASP reference**: [Top 10 – 2025 Edition](https://owasp.org/Top10/)

> **WARNING**: This project contains intentional security vulnerabilities. DO NOT use in production!

## Package Structure
```
src/main/java/it/unicas/spring/owasp/
├── OwaspApplication.java          # Entry point
├── DataInitializer.java           # Test data with weak passwords [A07:2025]
├── controller/
│   ├── AdminController.java       # Admin ops, public access [A01:2025, A02:2025]
│   ├── AuthController.java        # Login/register with backdoor [A02:2025, A07:2025, A09:2025]
│   ├── BookController.java        # SQL Injection endpoint [A01:2025, A03:2025]
│   └── LoanController.java        # IDOR vulnerabilities [A01:2025]
├── dto/                           # Request/Response DTOs
├── model/                         # JPA entities
├── repository/                    # Spring Data JPA repos
├── security/
│   ├── Md5PasswordEncoder.java    # Broken crypto [A02:2025]
│   ├── SecurityConfig.java        # Misconfigured security [A01:2025, A05:2025]
│   ├── TokenAuthFilter.java       # Custom token filter
│   └── TokenStore.java            # Tokens without expiry [A07:2025]
└── service/                       # Business logic with vulnerabilities
```

## Vulnerability Map (OWASP Top 10 – 2025)
| OWASP 2025 | Location | Description |
|------------|----------|-------------|
| A01:2025 | `SecurityConfig`, `AdminController`, `LoanController` | Broken Access Control, IDOR |
| A02:2025 | `Md5PasswordEncoder`, `User.java` | MD5 hashing without salt |
| A03:2025 | `BookService.searchByTitle()` | SQL Injection via concatenation |
| A05:2025 | `application.properties`, `SecurityConfig` | H2 console, Actuator exposed |
| A07:2025 | `AuthController`, `TokenStore`, `RegisterRequest` | Hardcoded backdoor, no expiry |
| A09:2025 | `UserService` | Passwords logged in plaintext |

## Essential Commands
```powershell
# Run application
.\mvnw spring-boot:run

# Build and test
.\mvnw clean verify

# Package
.\mvnw clean package -DskipTests
```

## Test Credentials
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| mario | password1 | USER |
| lucia | lucia123 | USER |
| superadmin | password | ADMIN (backdoor!) |

## Key Endpoints
| Method | Endpoint | Vulnerability (2025) |
|--------|----------|----------------------|
| GET | `/api/admin/users` | A01:2025 Public admin, A02:2025 exposes MD5 hashes |
| GET | `/api/books/search?title=X` | A03:2025 SQL Injection |
| GET | `/api/loans/user/{id}` | A01:2025 IDOR |
| POST | `/api/auth/register` | A07:2025 Client-controlled role |
| GET | `/h2-console` | A05:2025 Database console exposed |
| GET | `/actuator/**` | A05:2025 Env, heapdump exposed |

## Configuration
`application.properties` contains intentionally insecure settings:
- H2 console enabled and open to all IPs
- Full stack traces in error responses
- All Actuator endpoints exposed

## Testing Attacks
See `README.md` for detailed attack tutorials with curl commands.

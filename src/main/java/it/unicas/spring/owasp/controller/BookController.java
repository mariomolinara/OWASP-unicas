package it.unicas.spring.owasp.controller;

import it.unicas.spring.owasp.model.Book;
import it.unicas.spring.owasp.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for book catalog management.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A03 - SQL Injection
 * ============================================================================
 *
 *  The /api/books/search endpoint is vulnerable to SQL Injection.
 *  User input is concatenated directly into the SQL query.
 *
 *  WARNING: VULNERABILITY A01 - Broken Access Control
 * ============================================================================
 *
 *  POST and DELETE endpoints do not require authentication or ADMIN role.
 *  Any user (or anonymous) can add/delete books.
 *
 * ============================================================================
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    /**
     * Get all books in the catalog.
     */
    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.findAll();
    }

    /**
     * Get only books available for loan.
     */
    @GetMapping("/available")
    public List<Book> getAvailableBooks() {
        return bookService.findAvailable();
    }

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - SQL INJECTION (A03)
     * ========================================================================
     *
     *  The 'title' parameter is passed directly to BookService which
     *  concatenates it into a native SQL query without sanitization.
     *
     *  ------------------------------------------------------------------------
     *  ATTACK EXAMPLES (test with curl or Postman):
     *  ------------------------------------------------------------------------
     *
     *  1. FILTER BYPASS (get all books):
     *     GET /api/books/search?title=' OR '1'='1
     *     URL encoded: ?title=%27%20OR%20%271%27%3D%271
     *
     *  2. DUMP USERS AND PASSWORDS:
     *     GET /api/books/search?title=' UNION SELECT id,username,password,email,true FROM users--
     *     URL encoded: ?title=%27%20UNION%20SELECT%20id%2Cusername%2C
     *         password%2Cemail%2Ctrue%20FROM%20users--%20
     *
     *  3. ENUMERATE TABLES:
     *     GET /api/books/search?title=' UNION SELECT 1,TABLE_NAME,
     *         COLUMN_NAME,'x',true FROM INFORMATION_SCHEMA.COLUMNS--
     *
     * ========================================================================
     */
    @GetMapping("/search")
    public List<Map<String, Object>> searchBooks(@RequestParam String title) {
        // WARNING: Calls VULNERABLE method in BookService
        return bookService.searchByTitle(title);
    }

    /**
     * SECURE endpoint for search (for comparison).
     * Uses JPA parameterized query.
     */
    @GetMapping("/search-safe")
    public List<Book> searchBooksSafe(@RequestParam String title) {
        // SECURE: Calls SECURE method in BookService
        return bookService.searchByTitleSafe(title);
    }

    /**
     * Get a specific book by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return bookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - BROKEN ACCESS CONTROL (A01)
     * ========================================================================
     *
     *  PROBLEM: No authentication or authorization check!
     *  Any anonymous user can add books to the catalog.
     *
     *  SOLUTION: Verify user is authenticated and has ADMIN role
     *  before allowing book creation.
     *
     *  @PreAuthorize("hasRole('ADMIN')")
     *  public Book createBook(@RequestBody Book book) { ... }
     *
     * ========================================================================
     */
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        // [VULN A01:2025] No role check!
        Book saved = bookService.save(book);
        return ResponseEntity.ok(saved);
    }

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - BROKEN ACCESS CONTROL (A01)
     * ========================================================================
     *
     *  PROBLEM: Anyone can delete any book!
     *  An attacker can delete the entire catalog.
     *
     * ========================================================================
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        // [VULN A01:2025] No role check!
        if (bookService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        bookService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Book deleted with ID: " + id));
    }
}

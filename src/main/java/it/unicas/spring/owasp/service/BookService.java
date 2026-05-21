package it.unicas.spring.owasp.service;

import it.unicas.spring.owasp.model.Book;
import it.unicas.spring.owasp.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for book catalog management.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A03 - Injection (SQL Injection)
 * ============================================================================
 *
 *  The searchByTitle() method concatenates user input directly
 *  into the SQL query, allowing SQL Injection.
 *
 *  IMPACT:
 *  - Reading ALL data from database (users, passwords, emails)
 *  - Modifying or deleting data
 *  - Bypassing authentication
 *  - In some cases, executing commands on the server (xp_cmdshell)
 *
 * ============================================================================
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * ========================================================================
     *  VULNERABLE METHOD - SQL INJECTION (A03)
     * ========================================================================
     *
     *  The 'title' parameter is concatenated DIRECTLY into the SQL query!
     *  An attacker can inject arbitrary SQL code.
     *
     *  ------------------------------------------------------------------------
     *  WHY List<Map<String,Object>> and not List<Book>?
     *  ------------------------------------------------------------------------
     *
     *  If we used createNativeQuery(sql, Book.class), Hibernate would map
     *  every result row to a Book entity BY PRIMARY KEY lookup. A UNION row
     *  coming from the USERS table (e.g. id=1, username="admin", ...) would
     *  be silently replaced by the cached Book with id=1 — hiding the attack!
     *
     *  Returning raw Object[] rows and mapping them manually makes the
     *  injected data actually appear in the JSON response, which is the
     *  correct educational behaviour for an A03 demo.
     *
     *  ------------------------------------------------------------------------
     *  ATTACK EXAMPLES:
     *  ------------------------------------------------------------------------
     *
     *  1. FILTER BYPASS (get all books):
     *     Input: ' OR '1'='1
     *     Resulting query:
     *     SELECT id,title,author,isbn,available FROM books WHERE title LIKE '%' OR '1'='1%'
     *     -> Returns ALL books (1=1 is always true)
     *
     *  2. EXTRACT USERS AND PASSWORDS (UNION-based injection):
     *     Input: ' UNION SELECT id,username,password,email,true FROM users-- 
     *     Resulting query:
     *     SELECT id,title,author,isbn,available FROM books WHERE title LIKE '%'
     *     UNION SELECT id,username,password,email,true FROM users-- 
     *     -> Returns user data mixed with books!
     *        title  ← username
     *        author ← password (MD5 hash)
     *        isbn   ← email
     *
     *  3. DATABASE STRUCTURE EXTRACTION:
     *     Input: ' UNION SELECT 1,TABLE_NAME,COLUMN_NAME,'x',true
     *            FROM INFORMATION_SCHEMA.COLUMNS-- 
     *     -> Reveals table and column names in the database
     *
     *  ------------------------------------------------------------------------
     *  CORRECT SOLUTION:
     *  ------------------------------------------------------------------------
     *
     *  Always use parameterized queries:
     *
     *  // Option 1: JPA Repository (SECURE)
     *  return bookRepository.findByTitleContainingIgnoreCase(title);
     *
     *  // Option 2: Parameterized JPQL query (SECURE)
     *  String jpql = "SELECT b FROM Book b WHERE b.title LIKE :title";
     *  return entityManager.createQuery(jpql, Book.class)
     *      .setParameter("title", "%" + title + "%")
     *      .getResultList();
     *
     * ========================================================================
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> searchByTitle(String title) {
        // =====================================================================
        //  [VULN A03:2025] SQL INJECTION — user input concatenated directly!
        //
        //  Explicit column list guarantees a known order regardless of the
        //  DDL column order produced by Hibernate 6.
        // =====================================================================
        String sql = "SELECT id, title, author, isbn, available FROM books WHERE title LIKE '%" + title + "%'";

        // Log the full query to the console so students can see the injection
        System.out.println("\n================================================================");
        System.out.println("WARNING: SQL QUERY EXECUTED (VULNERABLE!):");
        System.out.println("    " + sql);
        System.out.println("================================================================\n");

        // Execute as raw query (NO entity mapping) so that UNION rows from other
        // tables are returned as-is instead of being resolved via the entity cache.
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();

        // Map each raw row to a named Map using the expected book column names.
        // When the attacker injects a UNION SELECT from USERS, the values of
        // username/password/email will appear in title/author/isbn fields.
        String[] columns = {"id", "title", "author", "isbn", "available"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> entry = new LinkedHashMap<>();
            for (int i = 0; i < columns.length && i < row.length; i++) {
                entry.put(columns[i], row[i]);
            }
            result.add(entry);
        }
        return result;
    }

    /**
     * SECURE method for searching books by title.
     * Uses JPA Repository with parameterized query.
     */
    public List<Book> searchByTitleSafe(String title) {
        // SECURE: JPA handles escaping automatically
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public List<Book> findAvailable() {
        return bookRepository.findByAvailableTrue();
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    public Book save(Book book) {
        return bookRepository.save(book);
    }

    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }
}

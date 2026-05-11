package it.unicas.spring.owasp.service;

import it.unicas.spring.owasp.model.Book;
import it.unicas.spring.owasp.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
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
     *  ATTACK EXAMPLES:
     *  ------------------------------------------------------------------------
     *
     *  1. FILTER BYPASS (get all books):
     *     Input: ' OR '1'='1
     *     Resulting query:
     *     SELECT * FROM books WHERE title LIKE '%' OR '1'='1%'
     *     -> Returns ALL books (1=1 is always true)
     *
     *  2. EXTRACT USERS AND PASSWORDS (UNION-based injection):
     *     Input: ' UNION SELECT id,username,password,email,true FROM users--
     *     Resulting query:
     *     SELECT * FROM books WHERE title LIKE '%'
     *     UNION SELECT id,username,password,email,true FROM users--%'
     *     -> Returns user data as if they were books!
     *
     *  3. DATABASE STRUCTURE EXTRACTION:
     *     Input: ' UNION SELECT 1,table_name,column_name,'x',true
     *            FROM information_schema.columns--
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
    public List<Book> searchByTitle(String title) {
        // =====================================================================
        //  SQL INJECTION! User input concatenated directly!
        // =====================================================================
        String sql = "SELECT * FROM books WHERE title LIKE '%" + title + "%'";
        
        // Log the query (useful for educational debugging)
        System.out.println("================================================================");
        System.out.println("WARNING: SQL QUERY EXECUTED (VULNERABLE!):");
        System.out.println("    " + sql);
        System.out.println("================================================================");
        
        return entityManager.createNativeQuery(sql, Book.class).getResultList();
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

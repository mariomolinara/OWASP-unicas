package it.unicas.spring.owasp.repository;

import it.unicas.spring.owasp.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for book data access operations.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    List<Book> findByAvailableTrue();
    
    List<Book> findByTitleContainingIgnoreCase(String title);
}


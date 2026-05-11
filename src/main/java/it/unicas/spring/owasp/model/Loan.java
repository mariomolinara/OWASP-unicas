package it.unicas.spring.owasp.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Loan Entity that links a user to a borrowed book.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A01 - Broken Access Control (IDOR)
 * ============================================================================
 *  The system does NOT verify that the authenticated user is the owner
 *  of the loan when:
 *  1. Viewing loan details
 *  2. Returning a book
 *
 *  An attacker can manipulate the loan ID in the URL to access
 *  or modify other users' loans.
 *
 *  SOLUTION: Always verify loan.getUser().getId() == currentUser.getId()
 * ============================================================================
 */
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id")
    private Book book;

    private LocalDate loanDate;
    
    private LocalDate returnDate;
    
    private boolean active = true;

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    public Loan() {}

    public Loan(User user, Book book) {
        this.user = user;
        this.book = book;
        this.loanDate = LocalDate.now();
        this.active = true;
    }

    // =========================================================================
    // GETTERS AND SETTERS
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

package it.unicas.spring.owasp.service;

import it.unicas.spring.owasp.model.Book;
import it.unicas.spring.owasp.model.Loan;
import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.repository.BookRepository;
import it.unicas.spring.owasp.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for library loan management.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A01 - Broken Access Control (IDOR)
 * ============================================================================
 *
 *  IDOR = Insecure Direct Object Reference
 *
 *  The system does NOT verify that the authenticated user is the owner
 *  of the loan when performing operations.
 *
 *  IMPACT:
 *  - A user can view other users' loans
 *  - A user can return books for other users
 *  - Privacy and data integrity violation
 *
 * ============================================================================
 */
@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository;

    /**
     * Creates a new loan.
     */
    public Loan createLoan(User user, Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        if (!book.isAvailable()) {
            throw new RuntimeException("Book '" + book.getTitle() + "' is not available");
        }

        // Mark book as unavailable
        book.setAvailable(false);
        bookRepository.save(book);

        // Create the loan
        Loan loan = new Loan(user, book);
        return loanRepository.save(loan);
    }

    /**
     * ========================================================================
     *  VULNERABLE METHOD - IDOR (A01)
     * ========================================================================
     *
     *  PROBLEM: Anyone can return ANY user's loan!
     *
     *  ATTACK EXAMPLE:
     *  1. Mario (userId=2) logs in and gets a token
     *  2. Mario calls PUT /api/loans/3/return (where loanId=3 belongs to Lucia)
     *  3. The system returns Lucia's book without verification!
     *
     *  CORRECT SOLUTION:
     *
     *  public Loan returnBook(Long loanId, User currentUser) {
     *      Loan loan = loanRepository.findById(loanId)
     *          .orElseThrow(() -> new RuntimeException("..."));
     *
     *      // VERIFY OWNERSHIP
     *      if (!loan.getUser().getId().equals(currentUser.getId())
     *          && currentUser.getRole() != Role.ADMIN) {
     *          throw new AccessDeniedException("Not authorized");
     *      }
     *
     *      // Proceed with return...
     *  }
     * ========================================================================
     */
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with ID: " + loanId));

        // =====================================================================
        //  [VULN A01:2025] MISSING OWNERSHIP VERIFICATION!
        //
        //  Should have:
        //  if (!loan.getUser().getId().equals(currentUser.getId())) {
        //      throw new AccessDeniedException("Cannot return other users' loans");
        //  }
        // =====================================================================

        if (!loan.isActive()) {
            throw new RuntimeException("This loan has already been returned");
        }

        // Mark loan as returned
        loan.setActive(false);
        loan.setReturnDate(LocalDate.now());

        // Make book available again
        loan.getBook().setAvailable(true);
        bookRepository.save(loan.getBook());

        return loanRepository.save(loan);
    }

    /**
     * Find all loans (admin only).
     */
    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    /**
     * ========================================================================
     *  VULNERABLE METHOD - IDOR (A01)
     * ========================================================================
     *
     *  PROBLEM: Anyone can view ANY user's loans!
     *
     *  ATTACK EXAMPLE:
     *  1. Mario logs in
     *  2. Mario calls GET /api/loans/user/1 (where userId=1 is admin)
     *  3. Mario sees all of admin's loans!
     *
     *  CORRECT SOLUTION:
     *  Verify that userId == currentUser.getId() OR user has ADMIN role
     * ========================================================================
     */
    public List<Loan> findByUserId(Long userId) {
        // [VULN A01:2025] No verification that userId belongs to authenticated user
        return loanRepository.findByUserId(userId);
    }

    public Optional<Loan> findById(Long id) {
        return loanRepository.findById(id);
    }

    public List<Loan> findActiveLoans() {
        return loanRepository.findByActiveTrue();
    }
}

package it.unicas.spring.owasp.repository;

import it.unicas.spring.owasp.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for loan data access operations.
 */
@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    
    List<Loan> findByUserId(Long userId);
    
    List<Loan> findByActiveTrue();
    
    List<Loan> findByUserIdAndActiveTrue(Long userId);
}

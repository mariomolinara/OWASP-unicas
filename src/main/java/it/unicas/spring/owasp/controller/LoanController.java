package it.unicas.spring.owasp.controller;

import it.unicas.spring.owasp.dto.LoanRequest;
import it.unicas.spring.owasp.model.Loan;
import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for library loan management.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A01 - Broken Access Control (IDOR)
 * ============================================================================
 *
 *  IDOR = Insecure Direct Object Reference
 *
 *  This controller does NOT verify that the authenticated user is the
 *  owner of the resources they access. A user can:
 *
 *  - View loans of ANY other user
 *  - Return books for ANY other user
 *
 *  Just by modifying the ID in the URL!
 *
 * ============================================================================
 */
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - BROKEN ACCESS CONTROL (A01)
     * ========================================================================
     *
     *  PROBLEM: Any user (even unauthenticated, since anyRequest().permitAll())
     *  can see ALL loans of ALL users!
     *
     *  This should be restricted to ADMIN only.
     *
     * ========================================================================
     */
    @GetMapping
    public List<Loan> getAllLoans() {
        // [VULN A01:2025] No access control! Everyone sees all loans
        return loanService.findAll();
    }

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - IDOR (A01)
     * ========================================================================
     *
     *  PROBLEM: A user can view loans of ANY other user!
     *
     *  ATTACK EXAMPLE:
     *  1. Mario (id=2) logs in and gets a token
     *  2. Mario calls GET /api/loans/user/1
     *  3. Mario sees admin's (id=1) loans!
     *
     *  SOLUTION:
     *  - Verify that userId == currentUser.getId()
     *  - OR that currentUser has ADMIN role
     *
     * ========================================================================
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserLoans(@PathVariable Long userId, 
                                          Authentication authentication) {
        // =====================================================================
        //  [VULN A01:2025] MISSING OWNERSHIP VERIFICATION!
        //
        //  Should have:
        //
        //  User currentUser = (User) authentication.getPrincipal();
        //  if (!userId.equals(currentUser.getId())
        //      && currentUser.getRole() != Role.ADMIN) {
        //      return ResponseEntity.status(HttpStatus.FORBIDDEN)
        //          .body("Cannot view other users' loans");
        //  }
        // =====================================================================
        
        List<Loan> loans = loanService.findByUserId(userId);
        return ResponseEntity.ok(loans);
    }

    /**
     * Create a new loan for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<?> createLoan(@RequestBody LoanRequest request,
                                        Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "You must login to request a loan"));
        }

        try {
            User user = (User) authentication.getPrincipal();
            Loan loan = loanService.createLoan(user, request.getBookId());
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * ========================================================================
     *  VULNERABLE ENDPOINT - IDOR (A01)
     * ========================================================================
     *
     *  PROBLEM: A user can return loans for ANY other user!
     *  Simply by knowing (or guessing) the loan ID.
     *
     *  ATTACK EXAMPLE:
     *  1. Mario (id=2) logs in
     *  2. Mario discovers Lucia has loan with id=3
     *  3. Mario calls PUT /api/loans/3/return
     *  4. Lucia's book is returned without her consent!
     *
     *  SOLUTION:
     *  - Retrieve loan from DB
     *  - Verify that loan.getUser().getId() == currentUser.getId()
     *  - If not matching, return 403 Forbidden
     *
     * ========================================================================
     */
    @PutMapping("/{loanId}/return")
    public ResponseEntity<?> returnBook(@PathVariable Long loanId,
                                        Authentication authentication) {
        // =====================================================================
        //  [VULN A01:2025] MISSING OWNERSHIP VERIFICATION!
        //
        //  The code does NOT verify that the loan belongs to the user
        //  making the request!
        // =====================================================================
        
        try {
            Loan loan = loanService.returnBook(loanId);
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get active loans (not yet returned).
     */
    @GetMapping("/active")
    public List<Loan> getActiveLoans() {
        return loanService.findActiveLoans();
    }
}


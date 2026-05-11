package it.unicas.spring.owasp;

import it.unicas.spring.owasp.model.Book;
import it.unicas.spring.owasp.model.Role;
import it.unicas.spring.owasp.service.BookService;
import it.unicas.spring.owasp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initializes the database with sample data on application startup.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A07 - Identification and Authentication Failures
 * ============================================================================
 *
 *  Default passwords are EXTREMELY WEAK and PREDICTABLE:
 *  - admin -> admin123
 *  - mario -> password1
 *  - lucia -> lucia123
 *  - guest -> guest
 *
 *  These passwords:
 *  - Are in ALL common password dictionaries
 *  - Would be cracked in SECONDS with a dictionary attack
 *  - Use obvious patterns (username + numbers)
 *
 *  SOLUTION:
 *  - Generate random complex passwords on first startup
 *  - Force password change on first login
 *  - Implement password complexity policy
 *
 * ============================================================================
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    @Override
    public void run(String... args) {
        log.info("================================================================");
        log.info(" DATABASE INITIALIZATION WITH SAMPLE DATA");
        log.info("================================================================");

        initializeUsers();
        initializeBooks();

        log.info("================================================================");
        log.info(" INITIALIZATION COMPLETE");
        log.info("================================================================");
        log.info(" Users created: admin, mario, lucia, guest");
        log.info(" Books created: 4");
        log.info("");
        log.info(" WARNING: Weak passwords for educational purposes!");
        log.info("     admin:admin123, mario:password1, lucia:lucia123, guest:guest");
        log.info("");
        log.info(" WARNING: BACKDOOR: superadmin/password (hardcoded in AuthController)");
        log.info("================================================================");
    }

    private void initializeUsers() {
        // =====================================================================
        //  [VULN A07:2025] WEAK AND PREDICTABLE PASSWORDS!
        // =====================================================================
        
        // Administrator with weak password
        userService.register("admin", "admin123", "admin@biblioteca.it", Role.ADMIN);
        
        // Normal users with even weaker passwords
        userService.register("mario", "password1", "mario.rossi@email.it", Role.USER);
        userService.register("lucia", "lucia123", "lucia.verdi@email.it", Role.USER);
        userService.register("guest", "guest", "guest@email.it", Role.USER);
        
        log.info("Users created: admin (ADMIN), mario, lucia, guest (USER)");
    }

    private void initializeBooks() {
        // Sample book catalog
        bookService.save(new Book(
            "The Name of the Rose", 
            "Umberto Eco", 
            "978-88-452-9212-1"
        ));
        
        bookService.save(new Book(
            "1984", 
            "George Orwell", 
            "978-88-04-66865-5"
        ));
        
        bookService.save(new Book(
            "The Lord of the Rings", 
            "J.R.R. Tolkien", 
            "978-88-452-5269-9"
        ));
        
        bookService.save(new Book(
            "Clean Code", 
            "Robert C. Martin", 
            "978-0-13-235088-4"
        ));

        log.info("Books created: 4 titles in catalog");
    }
}

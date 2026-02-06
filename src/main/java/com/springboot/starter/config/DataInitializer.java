package com.springboot.starter.config;

import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.service.BookService;
import com.springboot.starter.service.InventoryService;
import com.springboot.starter.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserService userService;
    private final BookService bookService;
    private final InventoryService inventoryService;

    public DataInitializer(UserService userService, BookService bookService, InventoryService inventoryService) {
        this.userService = userService;
        this.bookService = bookService;
        this.inventoryService = inventoryService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // SECURITY NOTE: These are default credentials for DEVELOPMENT ONLY
        // In production, use environment variables and enforce strong passwords
        String adminPassword = System.getenv("ADMIN_DEFAULT_PASSWORD") != null 
            ? System.getenv("ADMIN_DEFAULT_PASSWORD") : "adminpass";
        String userPassword = System.getenv("USER_DEFAULT_PASSWORD") != null 
            ? System.getenv("USER_DEFAULT_PASSWORD") : "userpass";
            
        // seed admin and user if not present (dev profile only)
        try {
            userService.createAdmin(new RegisterRequest() {{ 
                setUsername("admin"); 
                setPassword(adminPassword); 
            }});
            log.info("Seeded admin user 'admin' (dev profile)");
            log.warn("SECURITY WARNING: Using default admin credentials. Change in production!");
        } catch (Exception ex) {
            log.debug("Admin user seeding skipped or failed: {}", ex.getMessage());
        }

        try {
            userService.register(new RegisterRequest() {{ 
                setUsername("user"); 
                setPassword(userPassword); 
            }});
            log.info("Seeded user 'user' (dev profile)");
            log.warn("SECURITY WARNING: Using default user credentials. Change in production!");
        } catch (Exception ex) {
            log.debug("User seeding skipped or failed: {}", ex.getMessage());
        }

        // sample books
        try {
            bookService.create(new CreateBookRequest() {{ setIsbn("9780306406157"); setTitle("Sample Book 1"); setAuthor("Author A"); setPublisher("Publisher X"); }});
            log.info("Seeded sample book 9780306406157 (dev profile)");
            // create inventory for seeded book
            try {
                inventoryService.createInventoryForBook("9780306406157", 10);
                log.info("Created inventory for 9780306406157 with quantity 10");
            } catch (Exception ex) {
                log.debug("Inventory creation skipped or failed: {}", ex.getMessage());
            }
        } catch (Exception ex) {
            log.debug("Sample book seeding skipped or failed: {}", ex.getMessage());
        }

        try {
            bookService.create(new CreateBookRequest() {{ setIsbn("9783161484100"); setTitle("Sample Book 2"); setAuthor("Author B"); setPublisher("Publisher Y"); }});
            log.info("Seeded sample book 9783161484100 (dev profile)");
            // create inventory for seeded book
            try {
                inventoryService.createInventoryForBook("9783161484100", 10);
                log.info("Created inventory for 9783161484100 with quantity 10");
            } catch (Exception ex) {
                log.debug("Inventory creation skipped or failed: {}", ex.getMessage());
            }
        } catch (Exception ex) {
            log.debug("Sample book seeding skipped or failed: {}", ex.getMessage());
        }
    }
}

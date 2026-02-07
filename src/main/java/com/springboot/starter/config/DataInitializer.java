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
import org.springframework.core.env.Environment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

@Component
@Profile("dev")
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserService userService;
    private final BookService bookService;
    private final InventoryService inventoryService;
    private final Environment env;

    public DataInitializer(UserService userService, BookService bookService, InventoryService inventoryService, Environment env) {
        this.userService = userService;
        this.bookService = bookService;
        this.inventoryService = inventoryService;
        this.env = env;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // SECURITY NOTE: This initializer runs only in the 'dev' profile.
        // It avoids hardcoded secrets: if an ADMIN_DEFAULT_PASSWORD/USER_DEFAULT_PASSWORD
        // environment property is present it will be used; otherwise the initializer
        // will generate strong random passwords and persist them to build/dev-credentials.txt
        // (build/ is ignored and not committed).

        String adminPassword = env.getProperty("ADMIN_DEFAULT_PASSWORD");
        String userPassword = env.getProperty("USER_DEFAULT_PASSWORD");

        if (adminPassword == null || adminPassword.isBlank() || userPassword == null || userPassword.isBlank()) {
            // generate secure random passwords for dev if none provided
            SecureRandom rnd = new SecureRandom();
            byte[] a = new byte[12];
            rnd.nextBytes(a);
            String generatedAdmin = Base64.getUrlEncoder().withoutPadding().encodeToString(a);
            rnd.nextBytes(a);
            String generatedUser = Base64.getUrlEncoder().withoutPadding().encodeToString(a);
            if (adminPassword == null || adminPassword.isBlank()) {
                adminPassword = "admin-" + generatedAdmin;
            }
            if (userPassword == null || userPassword.isBlank()) {
                userPassword = "user-" + generatedUser;
            }

            // write credentials to build/dev-credentials.txt for the developer to inspect
            try {
                Path outDir = Path.of("build");
                if (!Files.exists(outDir)) {
                    Files.createDirectories(outDir);
                }
                Path credsFile = outDir.resolve("dev-credentials.txt");
                String content = "DEV CREDENTIALS (auto-generated)\n" +
                        "admin=" + "admin" + ":" + adminPassword + "\n" +
                        "user=" + "user" + ":" + userPassword + "\n" +
                        "NOTE: This file is created under build/ and is not committed.\n";
                Files.writeString(credsFile, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                log.info("Dev credentials written to {}", credsFile.toAbsolutePath());
            } catch (Exception ex) {
                log.warn("Failed to write dev credentials file: {}", ex.getMessage());
            }
        }

        // Make final copies for use within anonymous inner-classes below
        final String finalAdminPassword = adminPassword;
        final String finalUserPassword = userPassword;

        // seed admin and user if not present (dev profile only)
        try {
            userService.createAdmin(new RegisterRequest() {{
                setUsername("admin");
                setPassword(finalAdminPassword);
            }});
            log.info("Seeded admin user 'admin' (dev profile)");
            log.warn("SECURITY WARNING: Using dev admin credentials. Do not use in production.");
        } catch (Exception ex) {
            log.debug("Admin user seeding skipped or failed: {}", ex.getMessage());
        }

        try {
            userService.register(new RegisterRequest() {{
                setUsername("user");
                setPassword(finalUserPassword);
            }});
            log.info("Seeded user 'user' (dev profile)");
            log.warn("SECURITY WARNING: Using dev user credentials. Do not use in production.");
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

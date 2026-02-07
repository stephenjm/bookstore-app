package com.springboot.starter.integration;

import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BookstoreE2ETest {

    @Container
    public static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("bookstore")
            .withUsername("test")
            .withPassword("testpass");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    private static final String BASE_URL = "http://localhost:9090";
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private String resolveAdminAuth() {
        // 1) Prefer explicit env var
        String adminPass = System.getenv("ADMIN_DEFAULT_PASSWORD");
        if (adminPass != null && !adminPass.isBlank()) {
            return "admin:" + adminPass;
        }
        // 2) Try to read build/dev-credentials.txt created by DataInitializer in dev runs
        Path creds = Path.of("build", "dev-credentials.txt");
        if (Files.exists(creds)) {
            try {
                for (String line : Files.readAllLines(creds)) {
                    if (line.startsWith("admin=")) {
                        String[] parts = line.split("=", 2)[1].split(":", 2);
                        if (parts.length == 2) {
                            return parts[0] + ":" + parts[1];
                        }
                    }
                }
            } catch (IOException ignored) {
                // ignore and fallback
            }
        }
        // 3) Fallback for CI/Testcontainers runs - create admin user programmatically would be better
        // Keep a safe default for legacy tests, but prefer to set ADMIN_DEFAULT_PASSWORD in CI
        return "admin:adminpass";
    }

    @Test
    public void anonymousCanListBooks() throws Exception {
        ResponseEntity<String> resp = restTemplate.getForEntity(BASE_URL + "/books", String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    public void adminCanCreateBook() throws Exception {
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("9781234567897");
        req.setTitle("E2E Book");
        req.setAuthor("E2E Author");
        req.setPublisher("E2E Publisher");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String auth = resolveAdminAuth();
        String encoded = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encoded);

        HttpEntity<CreateBookRequest> entity = new HttpEntity<>(req, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(BASE_URL + "/books", entity, String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}

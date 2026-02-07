package com.springboot.starter.integration;

import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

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

    @LocalServerPort
    private int port;

    private String baseUrl;

    @Autowired
    private UserService userService;

    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private String adminAuthHeader;
    private String userAuthHeader;

    @BeforeEach
    public void setup() {
        this.baseUrl = "http://localhost:" + port;

        // Determine passwords: prefer env vars, otherwise use defaults for CI/test
        String adminPass = System.getenv("ADMIN_DEFAULT_PASSWORD");
        if (adminPass == null || adminPass.isBlank()) {
            adminPass = "adminpass";
        }
        String userPass = System.getenv("USER_DEFAULT_PASSWORD");
        if (userPass == null || userPass.isBlank()) {
            userPass = "userpass";
        }

        // Programmatically create users for tests (idempotent in userService)
        try {
            RegisterRequest adminReq = new RegisterRequest();
            adminReq.setUsername("admin");
            adminReq.setPassword(adminPass);
            userService.createAdmin(adminReq);
        } catch (Exception ignored) {
            // user may already exist
        }

        try {
            RegisterRequest userReq = new RegisterRequest();
            userReq.setUsername("user");
            userReq.setPassword(userPass);
            userService.register(userReq);
        } catch (Exception ignored) {
            // user may already exist
        }

        String adminAuth = "admin:" + adminPass;
        this.adminAuthHeader = "Basic " + Base64.getEncoder().encodeToString(adminAuth.getBytes());
        String userAuth = "user:" + userPass;
        this.userAuthHeader = "Basic " + Base64.getEncoder().encodeToString(userAuth.getBytes());
    }

    @Test
    public void anonymousCanListBooks() throws Exception {
        ResponseEntity<String> resp = restTemplate.getForEntity(baseUrl + "/books", String.class);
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
        headers.set("Authorization", adminAuthHeader);

        HttpEntity<CreateBookRequest> entity = new HttpEntity<>(req, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(baseUrl + "/books", entity, String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}

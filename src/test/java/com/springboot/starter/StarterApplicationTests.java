package com.springboot.starter;

import org.junit.jupiter.api.Disabled;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires Docker/Testcontainers - run as integration test with -PrunIntegrationTests=true")
class StarterApplicationTests {

    // contextLoads test removed - use as integration test instead
    // Run with: ./gradlew integrationTest

}

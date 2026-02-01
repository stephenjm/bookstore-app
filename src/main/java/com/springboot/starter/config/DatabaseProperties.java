package com.springboot.starter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Database configuration properties for primary and replica instances.
 * Configure via environment variables or application.properties:
 *
 * SPRING_DATABASE_PRIMARY_URL=jdbc:mysql://primary-host:3306/bookstore
 * SPRING_DATABASE_PRIMARY_USERNAME=root
 * SPRING_DATABASE_PRIMARY_PASSWORD=password
 * SPRING_DATABASE_REPLICA_URL=jdbc:mysql://replica-host:3306/bookstore
 * SPRING_DATABASE_REPLICA_USERNAME=root
 * SPRING_DATABASE_REPLICA_PASSWORD=password
 */
@Component
@ConfigurationProperties(prefix = "spring.database")
public class DatabaseProperties {

    private Database primary = new Database();
    private Database replica = new Database();

    public Database getPrimary() {
        return primary;
    }

    public void setPrimary(Database primary) {
        this.primary = primary;
    }

    public Database getReplica() {
        return replica;
    }

    public void setReplica(Database replica) {
        this.replica = replica;
    }

    public static class Database {
        private String url;
        private String username;
        private String password;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}

package com.springboot.starter.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Database read/write routing configuration.
 * Routes read-only transactions to replica, read-write to primary.
 */
@Configuration
@EnableConfigurationProperties(DatabaseProperties.class)
public class DatabaseRoutingConfig {

    @Bean
    public DataSource routingDataSource(DatabaseProperties dbProps) {
        Map<Object, Object> targetDataSources = new HashMap<>();

        // Primary (write) datasource
        DataSource primaryDataSource = createDataSource(
            dbProps.getPrimary().getUrl(),
            dbProps.getPrimary().getUsername(),
            dbProps.getPrimary().getPassword()
        );
        targetDataSources.put(DatabaseContextHolder.PRIMARY, primaryDataSource);

        // Replica (read) datasource - falls back to primary if not configured
        DataSource replicaDataSource = (dbProps.getReplica().getUrl() != null && !dbProps.getReplica().getUrl().isEmpty())
            ? createDataSource(
                dbProps.getReplica().getUrl(),
                dbProps.getReplica().getUsername(),
                dbProps.getReplica().getPassword()
            ) : primaryDataSource;
        targetDataSources.put(DatabaseContextHolder.REPLICA, replicaDataSource);

        RoutingDataSource routingDataSource = new RoutingDataSource();
        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);
        return routingDataSource;
    }

    private DataSource createDataSource(String url, String username, String password) {
        com.zaxxer.hikari.HikariConfig config = new com.zaxxer.hikari.HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(10000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(1200000);
        config.setAutoCommit(true);
        return new com.zaxxer.hikari.HikariDataSource(config);
    }

    /**
     * Custom RoutingDataSource that determines which database to use
     * based on whether the current transaction is read-only.
     */
    public static class RoutingDataSource extends AbstractRoutingDataSource {
        @Override
        protected Object determineCurrentLookupKey() {
            boolean isReadOnly = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
            return isReadOnly ? DatabaseContextHolder.REPLICA : DatabaseContextHolder.PRIMARY;
        }
    }
}

package com.example.demo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
@ConditionalOnBean(DataSource.class)
@Slf4j
public class DatabaseConfig {
    
    @Autowired
    private DataSource dataSource;
    
    @EventListener(ApplicationReadyEvent.class)
    public void checkDatabaseConnection() {
        try (Connection connection = dataSource.getConnection()) {
            log.info("✅ Database connection successful!");
            log.info("📊 Database URL: {}", connection.getMetaData().getURL());
            log.info("🗄️  Database Product: {}", connection.getMetaData().getDatabaseProductName());
            log.info("📌 Database Version: {}", connection.getMetaData().getDatabaseProductVersion());
        } catch (Exception e) {
            log.error("❌ Failed to connect to database", e);
        }
    }
}

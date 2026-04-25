package com.example.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Class - Entry point for Spring Boot
 * 
 * @SpringBootApplication combines:
 * - @Configuration: Indicates this is a configuration class
 * - @ComponentScan: Scans for components/beans
 * - @EnableAutoConfiguration: Auto-configures Spring Boot
 */
@SpringBootApplication
public class UserManagementApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserManagementApiApplication.class, args);
    }
}

package com.starci.statusservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot entry point for the status service (Java).
@SpringBootApplication
public class StatusServiceApplication {

    // main bootstraps the whole Spring context and starts the embedded Tomcat.
    public static void main(String[] args) {
        SpringApplication.run(StatusServiceApplication.class, args);
    }
}

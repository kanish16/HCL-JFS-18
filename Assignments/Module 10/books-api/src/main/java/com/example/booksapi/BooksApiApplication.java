package com.example.booksapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class BooksApiApplication {

    private static final Logger logger = LoggerFactory.getLogger(BooksApiApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(BooksApiApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logApplicationReady(ApplicationReadyEvent event) {
        Environment environment = event.getApplicationContext().getEnvironment();
        String[] activeProfiles = environment.getActiveProfiles();
        String profile = activeProfiles.length == 0 ? "default" : String.join(",", activeProfiles);
        int port = event.getApplicationContext() instanceof WebServerApplicationContext webContext
                ? webContext.getWebServer().getPort()
                : environment.getProperty("server.port", Integer.class, 8080);
        logger.info("Application started name={} profile={} port={}",
                environment.getProperty("spring.application.name", "books-api"), profile, port);
    }
}
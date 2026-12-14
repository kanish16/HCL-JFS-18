
package com.example.notificationlab.sender;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class EmailNotificationSender implements NotificationSender {

    public EmailNotificationSender() {
        System.out.println("EmailNotificationSender constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("EmailNotificationSender initialized");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("EMAIL SENT: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("EmailNotificationSender destroyed");
    }
}

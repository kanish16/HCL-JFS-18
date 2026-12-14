
package com.example.notificationlab.sender;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component("smsNotificationSender")
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("SmsNotificationSender constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("SmsNotificationSender initialized");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("SMS SENT: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SmsNotificationSender destroyed");
    }
}

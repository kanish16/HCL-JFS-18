
package com.example.notificationlab.service;

import com.example.notificationlab.sender.NotificationSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;

    // Constructor injection only
    public NotificationService(
            NotificationSender primarySender,
            @Qualifier("smsNotificationSender")
            NotificationSender smsSender) {

        this.primarySender = primarySender;
        this.smsSender = smsSender;

        System.out.println("NotificationService constructor called");
    }

    public void sendNotifications() {

        System.out.println("\n--- PRIMARY SENDER ---");
        primarySender.sendNotification(
                "Your registration was successful."
        );

        System.out.println("\n--- QUALIFIER: SMS SENDER ---");
        smsSender.sendNotification(
                "Your OTP is 123456."
        );
    }
}

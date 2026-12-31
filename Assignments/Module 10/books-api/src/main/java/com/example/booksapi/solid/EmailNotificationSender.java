package com.example.booksapi.solid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailNotificationSender implements NotificationSender {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationSender.class);

    @Override
    public void sendRegistrationConfirmation(String recipientRef, String title) {
        logger.info("Book registration email sent (simulated)");
    }
}

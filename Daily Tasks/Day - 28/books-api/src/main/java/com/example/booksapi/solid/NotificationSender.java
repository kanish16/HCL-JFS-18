package com.example.booksapi.solid;

public interface NotificationSender {

    void sendRegistrationConfirmation(String recipientRef, String title);
}

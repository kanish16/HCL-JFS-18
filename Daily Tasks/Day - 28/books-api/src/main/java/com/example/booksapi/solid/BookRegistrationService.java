package com.example.booksapi.solid;

public class BookRegistrationService {

    private final BookValidator bookValidator;
    private final BookStore bookStore;
    private final NotificationSender notificationSender;
    private final LateFeeStrategy lateFeeStrategy;

    public BookRegistrationService(
            BookValidator bookValidator,
            BookStore bookStore,
            NotificationSender notificationSender,
            LateFeeStrategy lateFeeStrategy) {
        this.bookValidator = bookValidator;
        this.bookStore = bookStore;
        this.notificationSender = notificationSender;
        this.lateFeeStrategy = lateFeeStrategy;
    }

    public void registerBook(String isbn, String title, String recipientRef) {
        bookValidator.validate(isbn, title);
        bookStore.save(isbn, title);
        notificationSender.sendRegistrationConfirmation(recipientRef, title);
    }

    public double computeLateFee(int overdueDays) {
        return lateFeeStrategy.calculateFee(overdueDays);
    }
}

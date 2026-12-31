package com.example.booksapi.solid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;

class BookRegistrationServiceTest {

    private final BookStore bookStore = mock(BookStore.class);
    private final NotificationSender notificationSender = mock(NotificationSender.class);

    @Test
    void registerBookPersistsAndNotifiesWhenInputIsValid() {
        BookRegistrationService service = new BookRegistrationService(
                new DefaultBookValidator(),
                bookStore,
                notificationSender,
                new StandardLateFeeStrategy());

        service.registerBook("978-0132350884", "Clean Code", "recipient-reference");

        verify(bookStore).save("978-0132350884", "Clean Code");
        verify(notificationSender).sendRegistrationConfirmation("recipient-reference", "Clean Code");
    }

    @Test
    void registerBookRejectsBlankIsbn() {
        BookRegistrationService service = new BookRegistrationService(
                new DefaultBookValidator(),
                bookStore,
                notificationSender,
                new StandardLateFeeStrategy());

        assertThrows(IllegalArgumentException.class,
                () -> service.registerBook(" ", "Clean Code", "recipient-reference"));
        verifyNoInteractions(bookStore, notificationSender);
    }

    @Test
    void registerBookRejectsBlankTitle() {
        BookRegistrationService service = new BookRegistrationService(
                new DefaultBookValidator(),
                bookStore,
                notificationSender,
                new StandardLateFeeStrategy());

        assertThrows(IllegalArgumentException.class,
                () -> service.registerBook("978-0132350884", " ", "recipient-reference"));
        verifyNoInteractions(bookStore, notificationSender);
    }

    @Test
    void lateFeeStrategyCanBeSwappedWithoutChangingService() {
        BookRegistrationService standardService = new BookRegistrationService(
                new DefaultBookValidator(),
                bookStore,
                notificationSender,
                new StandardLateFeeStrategy());
        BookRegistrationService studentService = new BookRegistrationService(
                new DefaultBookValidator(),
                bookStore,
                notificationSender,
                new StudentLateFeeStrategy());

        assertEquals(20.0, standardService.computeLateFee(4));
        assertEquals(8.0, studentService.computeLateFee(4));
    }
}

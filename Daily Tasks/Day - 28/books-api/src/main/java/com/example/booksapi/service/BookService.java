package com.example.booksapi.service;

import com.example.booksapi.exception.BookNotFoundException;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BookRequest;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @PostConstruct
    public void seedInitialBooks() {
        create(new BookRequest("978-0132350884", "Clean Code", "Robert C. Martin", "Software Engineering", 5));
        create(new BookRequest("978-0134685991", "Effective Java", "Joshua Bloch", "Java", 3));
        create(new BookRequest("978-1617294945", "Spring in Action", "Craig Walls", "Spring Boot", 4));
        create(new BookRequest("978-0201616224", "The Pragmatic Programmer", "Andrew Hunt", "Software Engineering", 0));
    }

    public List<Book> searchBooks(String title, String author, String category, Boolean available) {
        return store.values().stream()
                .filter(book -> title == null || title.isBlank()
                        || book.title().toLowerCase(Locale.ROOT).contains(title.trim().toLowerCase(Locale.ROOT)))
                .filter(book -> author == null || author.isBlank()
                        || book.author().toLowerCase(Locale.ROOT).contains(author.trim().toLowerCase(Locale.ROOT)))
                .filter(book -> category == null || category.isBlank()
                        || book.category().equalsIgnoreCase(category.trim()))
                .filter(book -> available == null
                        || (available ? book.availableCopies() > 0 : book.availableCopies() == 0))
                .sorted(Comparator.comparingLong(Book::id))
                .toList();
    }

    public Book getById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(BookRequest request) {
        Long id = idGenerator.incrementAndGet();
        Book book = new Book(
                id,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.availableCopies()
        );
        store.put(id, book);
        return book;
    }

    public Book update(Long id, BookRequest request) {
        if (!store.containsKey(id)) {
            throw new BookNotFoundException(id);
        }
        Book updated = new Book(
                id,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.availableCopies()
        );
        store.put(id, updated);
        return updated;
    }

    public Book patch(Long id, Map<String, Object> updates) {
        Book existing = getById(id);

        String isbn = patchString(updates, "isbn", existing.isbn(), "ISBN is required");
        String title = patchString(updates, "title", existing.title(), "Title is required");
        String author = patchString(updates, "author", existing.author(), "Author is required");
        String category = patchString(updates, "category", existing.category(), "Category is required");

        int copies = existing.availableCopies();
        if (updates.containsKey("availableCopies")) {
            Object value = updates.get("availableCopies");
            if (value == null) {
                throw new IllegalArgumentException("Available copies is required");
            }
            try {
                copies = Integer.parseInt(value.toString().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Available copies must be an integer", ex);
            }
            if (copies < 0) {
                throw new IllegalArgumentException("Available copies cannot be negative");
            }
        }

        Book patched = new Book(id, isbn, title, author, category, copies);
        store.put(id, patched);
        return patched;
    }

    private String patchString(Map<String, Object> updates, String field,
                               String existingValue, String errorMessage) {
        if (!updates.containsKey(field)) {
            return existingValue;
        }

        Object value = updates.get(field);
        if (value == null) {
            throw new IllegalArgumentException(errorMessage);
        }

        String patchedValue = String.valueOf(value).trim();
        if (patchedValue.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return patchedValue;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }
}
package com.example.booksapi.service;

import com.example.booksapi.exception.AuthorNotFoundException;
import com.example.booksapi.exception.BookNotFoundException;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BookPatchRequest;
import com.example.booksapi.model.BookRequest;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {

    private final Map<Long, Book> bookStore = new ConcurrentHashMap<>();
    private final Map<Long, Author> authorStore = new ConcurrentHashMap<>();
    private final AtomicLong bookIdGenerator = new AtomicLong(0);
    private final AtomicLong authorIdGenerator = new AtomicLong(0);

    @PostConstruct
    public void seedInitialData() {
        Author martin = createAuthor("Robert C. Martin", "USA");
        Author bloch = createAuthor("Joshua Bloch", "USA");
        Author walls = createAuthor("Craig Walls", "USA");
        Author hunt = createAuthor("Andrew Hunt", "USA");

        create(new BookRequest(martin.id(), "978-0132350884", "Clean Code", martin.name(), "Software Engineering", 5));
        create(new BookRequest(martin.id(), "978-0134494166", "Clean Architecture", martin.name(), "Software Architecture", 4));
        create(new BookRequest(bloch.id(), "978-0134685991", "Effective Java", bloch.name(), "Java", 3));
        create(new BookRequest(walls.id(), "978-1617294945", "Spring in Action", walls.name(), "Spring Boot", 4));
        create(new BookRequest(hunt.id(), "978-0201616224", "The Pragmatic Programmer", hunt.name(), "Software Engineering", 0));
    }

    public Author createAuthor(String name, String country) {
        Long id = authorIdGenerator.incrementAndGet();
        Author author = new Author(id, name, country);
        authorStore.put(id, author);
        return author;
    }

    public List<Author> getAllAuthors() {
        return authorStore.values().stream()
                .sorted(Comparator.comparingLong(Author::id))
                .toList();
    }

    public Author getAuthorById(Long authorId) {
        Author author = authorStore.get(authorId);
        if (author == null) {
            throw new AuthorNotFoundException(authorId);
        }
        return author;
    }

    public List<Book> getBooksByAuthorId(Long authorId) {
        getAuthorById(authorId); // Validates author exists -> throws 404 if missing
        return bookStore.values().stream()
                .filter(book -> authorId.equals(book.authorId()))
                .sorted(Comparator.comparingLong(Book::id))
                .toList();
    }

    public Book createBookForAuthor(Long authorId, BookRequest request) {
        Author author = getAuthorById(authorId);
        Long id = bookIdGenerator.incrementAndGet();
        Book book = new Book(
                id,
                author.id(),
                request.isbn().trim(),
                request.title().trim(),
                author.name(),
                request.category().trim(),
                request.availableCopies()
        );
        bookStore.put(id, book);
        return book;
    }

    public List<Book> searchBooks(String title, String author, String category, Boolean available) {
        return bookStore.values().stream()
                .filter(book -> title == null || title.isBlank()
                        || book.title().toLowerCase().contains(title.trim().toLowerCase()))
                .filter(book -> author == null || author.isBlank()
                        || book.author().toLowerCase().contains(author.trim().toLowerCase()))
                .filter(book -> category == null || category.isBlank()
                        || book.category().equalsIgnoreCase(category.trim()))
                .filter(book -> available == null
                        || (available ? book.availableCopies() > 0 : book.availableCopies() == 0))
                .sorted(Comparator.comparingLong(Book::id))
                .toList();
    }

    public Book getById(Long id) {
        Book book = bookStore.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(BookRequest request) {
        if (request.authorId() != null && !authorStore.containsKey(request.authorId())) {
            throw new AuthorNotFoundException(request.authorId());
        }
        Long id = bookIdGenerator.incrementAndGet();
        Book book = new Book(
                id,
                request.authorId(),
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.availableCopies()
        );
        bookStore.put(id, book);
        return book;
    }

    public Book update(Long id, BookRequest request) {
        Book existing = getById(id);
        Long resolvedAuthorId = request.authorId() != null ? request.authorId() : existing.authorId();
        if (resolvedAuthorId != null && !authorStore.containsKey(resolvedAuthorId)) {
            throw new AuthorNotFoundException(resolvedAuthorId);
        }
        Book updated = new Book(
                id,
                resolvedAuthorId,
                request.isbn().trim(),
                request.title().trim(),
                request.author().trim(),
                request.category().trim(),
                request.availableCopies()
        );
        bookStore.put(id, updated);
        return updated;
    }

    public Book patch(Long id, BookPatchRequest patchRequest) {
        Book existing = getById(id);

        Long authorId = patchRequest.authorId() != null ? patchRequest.authorId() : existing.authorId();
        if (authorId != null && !authorStore.containsKey(authorId)) {
            throw new AuthorNotFoundException(authorId);
        }

        String isbn = (patchRequest.isbn() != null && !patchRequest.isbn().isBlank())
                ? patchRequest.isbn().trim() : existing.isbn();
        String title = (patchRequest.title() != null && !patchRequest.title().isBlank())
                ? patchRequest.title().trim() : existing.title();
        String author = (patchRequest.author() != null && !patchRequest.author().isBlank())
                ? patchRequest.author().trim() : existing.author();
        String category = (patchRequest.category() != null && !patchRequest.category().isBlank())
                ? patchRequest.category().trim() : existing.category();
        int copies = patchRequest.availableCopies() != null
                ? patchRequest.availableCopies() : existing.availableCopies();

        Book patched = new Book(id, authorId, isbn, title, author, category, copies);
        bookStore.put(id, patched);
        return patched;
    }

    public void delete(Long id) {
        if (bookStore.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }
}
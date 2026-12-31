package com.example.booksapi.controller;

import com.example.booksapi.model.Author;
import com.example.booksapi.model.AuthorWithBooksResponse;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.BookRequest;
import com.example.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(
        value = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
)
@Tag(name = "Authors", description = "Author lookup and nested /authors/{id}/books endpoints")
public class AuthorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthorController.class);
    private final BookService bookService;

    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "List all authors", description = "Retrieves all registered authors.")
    @ApiResponse(responseCode = "200", description = "Authors retrieved successfully")
    @GetMapping
    public ResponseEntity<List<Author>> getAllAuthors() {
        List<Author> authors = bookService.getAllAuthors();
        logger.info("HTTP GET /api/v1/authors completed status=200");
        return ResponseEntity.ok(authors);
    }

    @Operation(summary = "Get an author by ID", description = "Retrieves a single author by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Author found"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Author not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<Author> getAuthorById(
            @Parameter(description = "Author ID", example = "1") @PathVariable Long id
    ) {
        Author author = bookService.getAuthorById(id);
        logger.info("HTTP GET /api/v1/authors/{} completed status=200", id);
        return ResponseEntity.ok(author);
    }

    @Operation(summary = "List all books by a specific author", description = "Nested resource endpoint returning all books written by the given author.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books for author retrieved"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Author not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @GetMapping("/{id}/books")
    public ResponseEntity<List<Book>> getBooksByAuthor(
            @Parameter(description = "Author ID", example = "1") @PathVariable Long id
    ) {
        List<Book> books = bookService.getBooksByAuthorId(id);
        logger.info("HTTP GET /api/v1/authors/{}/books completed status=200", id);
        return ResponseEntity.ok(books);
    }

    @Operation(summary = "Create a book under a specific author", description = "Creates a new book linked to the given author ID and returns 201 Created.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Book created under author",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the created book",
                            schema = @Schema(type = "string", example = "http://localhost:8080/api/v1/books/6")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Author not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PostMapping(value = "/{id}/books", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> addBookForAuthor(
            @Parameter(description = "Author ID", example = "2") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book details to add for this author",
                    required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "isbn": "978-0321349606",
                              "title": "Java Concurrency in Practice",
                              "author": "Joshua Bloch",
                              "category": "Java",
                              "availableCopies": 5
                            }
                            """))
            )
            @Valid @RequestBody BookRequest request
    ) {
        Book created = bookService.createBookForAuthor(id, request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/books/{bookId}")
                .buildAndExpand(created.id())
                .toUri();
        logger.info("HTTP POST /api/v1/authors/{}/books completed status=201 bookId={}", id, created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/with-books")
    public ResponseEntity<List<AuthorWithBooksResponse>> getAuthorsWithBooks() {
        List<AuthorWithBooksResponse> authors = bookService.getAuthorsWithBooks();
        logger.info("HTTP GET /api/v1/authors/with-books completed status=200");
        return ResponseEntity.ok(authors);
    }
}
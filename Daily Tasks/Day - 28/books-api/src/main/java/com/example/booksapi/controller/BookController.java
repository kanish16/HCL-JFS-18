package com.example.booksapi.controller;

import com.example.booksapi.model.*;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(
        value = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
)
@Tag(name = "Books", description = "CRUD, search, and partial-update endpoints for library books")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(
            summary = "Search or list all books",
            description = "Retrieves all books or filters them by title, author, category, and availability. Supports JSON and XML via Accept header."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid query parameter type",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<Book>> getBooks(
            @Parameter(description = "Filter by partial case-insensitive title", example = "Clean")
            @RequestParam(required = false) String title,
            @Parameter(description = "Filter by partial case-insensitive author name", example = "Martin")
            @RequestParam(required = false) String author,
            @Parameter(description = "Filter by exact category", example = "Java")
            @RequestParam(required = false) String category,
            @Parameter(description = "Filter by stock availability (true = availableCopies > 0)", example = "true")
            @RequestParam(required = false) Boolean available
    ) {
        List<Book> books = bookService.searchBooks(title, author, category, available);
        logger.info("HTTP GET /api/v1/books completed status=200");
        return ResponseEntity.ok(books);
    }

    @Operation(summary = "Get a book by ID", description = "Returns a single book by its unique identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID format",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "https://api.books.example.com/errors/not-found",
                                      "title": "Resource Not Found",
                                      "status": 404,
                                      "detail": "Book not found with ID: 99",
                                      "instance": "/api/v1/books/99"
                                    }
                                    """)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id
    ) {
        Book book = bookService.getById(id);
        logger.info("HTTP GET /api/v1/books/{} completed status=200", id);
        return ResponseEntity.ok(book);
    }

    @Operation(
            summary = "Create a new book",
            description = "Validates the book payload (including @ValidIsbn checksum) and returns 201 Created with a Location header."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Book created successfully",
                    headers = @Header(name = "Location", description = "URI of the newly created book", schema = @Schema(type = "string", example = "http://localhost:8080/api/v1/books/6"))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed or malformed payload",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "https://api.books.example.com/errors/validation-failed",
                                      "title": "Validation Failed",
                                      "status": 400,
                                      "detail": "Request validation failed for 1 field(s)",
                                      "instance": "/api/v1/books",
                                      "errors": [
                                        {
                                          "field": "isbn",
                                          "rejectedValue": "12345",
                                          "message": "Invalid ISBN format. Must be a valid 10-digit or 13-digit ISBN (e.g., 978-0132350884)"
                                        }
                                      ]
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Referenced authorId does not exist",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book details to create",
                    required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "authorId": 1,
                              "isbn": "978-0441172719",
                              "title": "Dune",
                              "author": "Frank Herbert",
                              "category": "Sci-Fi",
                              "availableCopies": 4
                            }
                            """))
            )
            @Valid @RequestBody BookRequest request
    ) {
        Book created = bookService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        logger.info("HTTP POST /api/v1/books completed status=201 bookId={}", created.id());
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Fully replace an existing book", description = "Replaces all fields of an existing book by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book or Author not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> updateBook(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody BookRequest request
    ) {
        Book updated = bookService.update(id, request);
        logger.info("HTTP PUT /api/v1/books/{} completed status=200", id);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Partially update an existing book", description = "Updates only the non-null fields provided in the request body.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book partially updated"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed on patched field",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> patchBook(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Fields to partially update",
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "availableCopies": 9
                            }
                            """))
            )
            @Valid @RequestBody BookPatchRequest patchRequest
    ) {
        Book updated = bookService.patch(id, patchRequest);
        logger.info("HTTP PATCH /api/v1/books/{} completed status=200", id);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a book", description = "Deletes a book by ID and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id
    ) {
        bookService.delete(id);
        logger.info("HTTP DELETE /api/v1/books/{} completed status=204", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<Book>> getBooksPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Page<Book> books = bookService.getBooksPaged(PageRequest.of(page, size, sort));
        logger.info("HTTP GET /api/v1/books/paged completed status=200");
        logger.debug("Book page requested page={} size={} direction={}",
                page, size, direction.equalsIgnoreCase("desc") ? "desc" : "asc");
        return ResponseEntity.ok(books);
    }

    @PostMapping("/{id}/borrow")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BorrowResponse> borrowBook(
            @PathVariable Long id,
            @Valid @RequestBody BorrowRequest request
    ) {
        BorrowResponse borrowed = bookService.borrowBook(id, request);
        logger.info("HTTP POST /api/v1/books/{}/borrow completed status=200", id);
        return ResponseEntity.ok(borrowed);
    }
}
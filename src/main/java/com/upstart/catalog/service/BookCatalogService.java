package com.upstart.catalog.service;

import com.upstart.catalog.dto.BookResponse;
import com.upstart.catalog.dto.BorrowBookRequest;
import com.upstart.catalog.dto.BorrowReceiptResponse;
import com.upstart.catalog.dto.CreateBookRequest;
import com.upstart.catalog.exception.BookNotFoundException;
import com.upstart.catalog.model.Book;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/**
 * Manages the in-memory book catalog, enforces business rules via CatalogPolicyService,
 * and maps internal Book entities to public DTOs.
 */
@Service
public class BookCatalogService {

    private final CatalogPolicyService policyService;
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public BookCatalogService(CatalogPolicyService policyService) {
        this.policyService = policyService;
        seedInitialCatalog();
    }

    private void seedInitialCatalog() {
        saveInternal("Clean Code", "Robert C. Martin", "978-0132350884", 2008, true, 2200, "Distributor A");
        saveInternal(
                "Designing Data-Intensive Applications",
                "Martin Kleppmann",
                "978-1449373320",
                2017,
                true,
                3100,
                "Distributor B");
        saveInternal("Spring in Action", "Craig Walls", "978-1617297571", 2022, false, 2750, "Restock pending");
    }

    public List<BookResponse> findAll(String authorFilter) {
        return books.values().stream()
                .filter(book -> matchesAuthor(book, authorFilter))
                .sorted(Comparator.comparing(Book::getId))
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse findById(Long id) {
        return BookResponse.from(findBookOrThrow(id));
    }

    public synchronized BookResponse create(CreateBookRequest request) {
        String normalizedIsbn = policyService.normalizeIsbn(request.isbn());
        policyService.ensureIsbnUnique(normalizedIsbn, books.values());

        boolean isAvailable = request.available() == null || request.available();
        Book saved = saveInternal(
                request.title().trim(),
                request.author().trim(),
                normalizedIsbn,
                request.publishedYear(),
                isAvailable,
                0,
                "Added via API");
        return BookResponse.from(saved);
    }

    public BorrowReceiptResponse borrowBook(Long id, BorrowBookRequest request) {
        Book book = findBookOrThrow(id);
        synchronized (book) {
            policyService.ensureCanBorrow(book);
            book.markBorrowed(request.borrowerEmail().trim());
        }
        LocalDate dueDate = policyService.calculateDueDate(request.days());
        return new BorrowReceiptResponse(
                book.getId(),
                book.getTitle(),
                request.borrowerEmail().trim(),
                request.days(),
                dueDate);
    }

    public BookResponse returnBook(Long id) {
        Book book = findBookOrThrow(id);
        synchronized (book) {
            policyService.ensureCanReturn(book);
            book.markReturned();
        }
        return BookResponse.from(book);
    }

    private Book findBookOrThrow(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    private Book saveInternal(
            String title,
            String author,
            String isbn,
            int publishedYear,
            boolean available,
            int internalCostCents,
            String supplierNotes) {
        Long id = idSequence.incrementAndGet();
        Book book = new Book(
                id,
                title,
                author,
                isbn,
                publishedYear,
                available,
                internalCostCents,
                supplierNotes,
                Instant.now());
        books.put(id, book);
        return book;
    }

    private static boolean matchesAuthor(Book book, String authorFilter) {
        if (authorFilter == null || authorFilter.isBlank()) {
            return true;
        }
        String normalizedFilter = authorFilter.trim().toLowerCase(Locale.ROOT);
        return book.getAuthor().toLowerCase(Locale.ROOT).contains(normalizedFilter);
    }
}

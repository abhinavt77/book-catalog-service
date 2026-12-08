package com.upstart.catalog.controller;

import com.upstart.catalog.dto.BookResponse;
import com.upstart.catalog.dto.CreateBookRequest;
import com.upstart.catalog.service.BookCatalogService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller exposing JSON endpoints for querying and adding books.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookCatalogService catalogService;

    public BookController(BookCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<BookResponse> listBooks(@RequestParam(required = false) String author) {
        return catalogService.findAll(author);
    }

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return catalogService.findById(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = catalogService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}

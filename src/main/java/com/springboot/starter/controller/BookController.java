package com.springboot.starter.controller;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.UpdateBookRequest;
import com.springboot.starter.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
public class BookController {

    private static final int MAX_PAGE_SIZE = 50;

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<?> listAll(Pageable pageable) {
        Pageable effective = pageable;
        int size = pageable.getPageSize();
        if (size <= 0) {
            effective = PageRequest.of(pageable.getPageNumber(), 20, pageable.getSort());
        } else if (size > MAX_PAGE_SIZE) {
            effective = PageRequest.of(pageable.getPageNumber(), MAX_PAGE_SIZE, pageable.getSort());
        }
        var page = bookService.listAll(effective);
        Map<String, Object> body = new HashMap<>();
        body.put("content", page.getContent());
        Map<String, Object> pageMeta = new HashMap<>();
        pageMeta.put("size", page.getSize());
        pageMeta.put("totalElements", page.getTotalElements());
        pageMeta.put("totalPages", page.getTotalPages());
        pageMeta.put("number", page.getNumber());
        body.put("page", pageMeta);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam Optional<String> title,
                                    @RequestParam Optional<String> author,
                                    @RequestParam Optional<String> publisher,
                                    @RequestParam Optional<String> isbn,
                                    Pageable pageable) {
        Pageable effective = pageable;
        int size = pageable.getPageSize();
        if (size <= 0) {
            effective = PageRequest.of(pageable.getPageNumber(), 20, pageable.getSort());
        } else if (size > MAX_PAGE_SIZE) {
            effective = PageRequest.of(pageable.getPageNumber(), MAX_PAGE_SIZE, pageable.getSort());
        }
        var page = bookService.search(title, author, publisher, isbn, effective);
        Map<String, Object> body = new HashMap<>();
        body.put("content", page.getContent());
        Map<String, Object> pageMeta = new HashMap<>();
        pageMeta.put("size", page.getSize());
        pageMeta.put("totalElements", page.getTotalElements());
        pageMeta.put("totalPages", page.getTotalPages());
        pageMeta.put("number", page.getNumber());
        body.put("page", pageMeta);
        return ResponseEntity.ok(body);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
        BookDto created = bookService.create(req);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{isbn}")
    @PreAuthorize("hasRole('ADMIN')")
    public BookDto update(@PathVariable String isbn, @Valid @RequestBody UpdateBookRequest req) {
        return bookService.update(isbn, req);
    }

    @DeleteMapping("/{isbn}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String isbn) {
        bookService.delete(isbn);
        return ResponseEntity.noContent().build();
    }
}

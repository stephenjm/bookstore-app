package com.springboot.starter.service.impl;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.UpdateBookRequest;
import com.springboot.starter.exception.ConflictException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.model.Book;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.service.BookService;
import com.springboot.starter.util.IsbnUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDto> listAll(Pageable pageable) {
        return bookRepository.findAll(pageable).map(b -> new BookDto(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDto> search(Optional<String> title, Optional<String> author, Optional<String> publisher, Optional<String> isbn, Pageable pageable) {
        Specification<Book> spec = Specification.where((Specification<Book>) null);
        if (title.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + title.get().toLowerCase() + "%"));
        }
        if (author.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("author")), "%" + author.get().toLowerCase() + "%"));
        }
        if (publisher.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("publisher")), "%" + publisher.get().toLowerCase() + "%"));
        }
        if (isbn.isPresent()) {
            String norm = IsbnUtils.normalize(isbn.get());
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isbn"), norm));
        }
        var page = bookRepository.findAll(spec, pageable);
        return page.map(b -> new BookDto(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher()));
    }

    @Override
    public BookDto create(CreateBookRequest req) {
        String norm = IsbnUtils.normalize(req.getIsbn());
        if (!IsbnUtils.isValidIsbn13(norm)) throw new BadRequestException("Invalid ISBN-13");
        if (bookRepository.existsById(norm)) throw new ConflictException("ISBN already exists");
        Book b = new Book(norm, req.getTitle(), req.getAuthor(), req.getPublisher());
        b = bookRepository.save(b);
        return new BookDto(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher());
    }

    @Override
    public BookDto update(String isbn, UpdateBookRequest req) {
        String norm = IsbnUtils.normalize(isbn);
        if (!IsbnUtils.isValidIsbn13(norm)) throw new BadRequestException("Invalid ISBN-13");
        Book b = bookRepository.findById(norm).orElseThrow(() -> new NotFoundException("Book not found"));
        b.setTitle(req.getTitle());
        b.setAuthor(req.getAuthor());
        b.setPublisher(req.getPublisher());
        b = bookRepository.save(b);
        return new BookDto(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher());
    }

    @Override
    public void delete(String isbn) {
        String norm = IsbnUtils.normalize(isbn);
        Book b = bookRepository.findById(norm).orElseThrow(() -> new NotFoundException("Book not found"));
        bookRepository.delete(b);
    }
}

package com.springboot.starter.service;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.UpdateBookRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Page<BookDto> listAll(Pageable pageable);
    Page<BookDto> search(Optional<String> title, Optional<String> author, Optional<String> publisher, Optional<String> isbn, Pageable pageable);
    BookDto create(CreateBookRequest req);
    BookDto update(String isbn, UpdateBookRequest req);
    void delete(String isbn);
}

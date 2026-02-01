package com.springboot.starter.service;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.dto.UpdateBookRequest;
import com.springboot.starter.exception.ConflictException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class BookServiceTest {

    private BookRepository bookRepository;
    private BookServiceImpl bookService;

    @BeforeEach
    public void setup() {
        bookRepository = mock(BookRepository.class);
        bookService = new BookServiceImpl(bookRepository);
        when(bookRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    public void listAll_returnsPage() {
        Pageable p = PageRequest.of(0, 10);
        when(bookRepository.findAll(p)).thenReturn(new PageImpl<>(List.of(new Book("9780306406157","T","A","P"))));
        var page = bookService.listAll(p);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    public void create_duplicateIsbn_throwsConflict() {
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("9780306406157"); req.setTitle("T"); req.setAuthor("A"); req.setPublisher("P");
        when(bookRepository.existsById("9780306406157")).thenReturn(true);
        assertThrows(ConflictException.class, () -> bookService.create(req));
    }

    @Test
    public void update_nonexistent_throwsNotFound() {
        UpdateBookRequest req = new UpdateBookRequest();
        req.setTitle("T"); req.setAuthor("A"); req.setPublisher("P");
        when(bookRepository.findById("9780306406157")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> bookService.update("9780306406157", req));
    }

    @Test
    public void create_invalidIsbn_throwsBadRequest() {
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("invalid-isbn"); req.setTitle("T"); req.setAuthor("A"); req.setPublisher("P");
        assertThrows(com.springboot.starter.exception.BadRequestException.class, () -> bookService.create(req));
    }
}

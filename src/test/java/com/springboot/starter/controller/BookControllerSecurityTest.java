package com.springboot.starter.controller;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BookControllerSecurityTest {

    private BookService bookService;
    private BookController bookController;

    @BeforeEach
    public void setup() {
        bookService = mock(BookService.class);
        bookController = new BookController(bookService);
    }

    @Test
    public void listAll_returns200() {
        when(bookService.listAll(any())).thenReturn(new PageImpl<>(List.of(new BookDto("9780306406157","T","A","P")), PageRequest.of(0,10),1));

        var resp = bookController.listAll(PageRequest.of(0, 10));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    public void search_returns200() {
        when(bookService.search(any(), any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of(new BookDto("9780306406157","T","A","P")), PageRequest.of(0,10),1));

        var resp = bookController.search(java.util.Optional.of("T"), java.util.Optional.empty(), java.util.Optional.empty(), java.util.Optional.empty(), PageRequest.of(0, 10));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    public void create_returns201() {
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("9781234567897");
        req.setTitle("t");
        req.setAuthor("a");
        req.setPublisher("p");

        BookDto created = new BookDto("9781234567897","t","a","p");
        when(bookService.create(any())).thenReturn(created);

        var resp = bookController.create(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}

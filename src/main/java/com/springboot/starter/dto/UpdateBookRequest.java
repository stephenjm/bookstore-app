package com.springboot.starter.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateBookRequest {

    @NotBlank
    private String title;
    @NotBlank
    private String author;
    @NotBlank
    private String publisher;

    public UpdateBookRequest() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
}

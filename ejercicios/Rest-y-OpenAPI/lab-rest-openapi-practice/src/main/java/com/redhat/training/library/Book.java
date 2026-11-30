package com.redhat.training.library;

public class Book {

    public Long id;
    public String title;
    public String author;
    public int pages;

    public Book() {
    }

    public Book(Long id, String title, String author, int pages) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.pages = pages;
    }
}

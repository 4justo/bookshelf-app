package com.example.library_manager;

public class Book {
    private final long id;
    private final String title;
    private final String author;
    private final int yearPublished;
    private final boolean available;

    public Book(long id, String title, String author, int yearPublished, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.yearPublished = yearPublished;
        this.available = available;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public boolean isAvailable() {
        return available;
    }
}

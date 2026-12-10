package com.datheon.library;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private int year;
    private int copiesAvailable;

    public Book(String isbn, String title, String author,
                String genre, int year, int copiesAvailable) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.copiesAvailable = copiesAvailable;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public int getYear() {
        return year;
    }

    public int getCopiesAvailable() {
        return copiesAvailable;
    }

    public boolean isAvailable() {
        return copiesAvailable > 0;
    }

    public void borrowCopy() {
        if (copiesAvailable <= 0) {
            throw new IllegalStateException("No copies available.");
        }
        copiesAvailable--;
    }

    public void returnCopy() {
        copiesAvailable++;
    }

    @Override
    public String toString() {
        return String.format(
            "%-15s %-30s %-25s %-15s %-6d %-8d",
            isbn, title, author, genre, year, copiesAvailable
        );
    }
}
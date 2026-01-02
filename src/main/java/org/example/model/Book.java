package org.example.model;

import java.util.Date;

/**
 * 图书实体类
 */
public class Book {
    private String bookId;
    private String bookName;
    private String author;
    private String publisher;
    private String isbn;
    private Integer stockQuantity;
    private Date storageDate;
    private String categoryId;
    
    public Book() {
    }
    
    public Book(String bookId, String bookName, String author, String publisher, String isbn, Integer stockQuantity, Date storageDate, String categoryId) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.publisher = publisher;
        this.isbn = isbn;
        this.stockQuantity = stockQuantity;
        this.storageDate = storageDate;
        this.categoryId = categoryId;
    }
    
    public String getBookId() {
        return bookId;
    }
    
    public void setBookId(String bookId) {
        this.bookId = bookId;
    }
    
    public String getBookName() {
        return bookName;
    }
    
    public void setBookName(String bookName) {
        this.bookName = bookName;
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
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public Integer getStockQuantity() {
        return stockQuantity;
    }
    
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    public Date getStorageDate() {
        return storageDate;
    }
    
    public void setStorageDate(Date storageDate) {
        this.storageDate = storageDate;
    }
    
    public String getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "bookId='" + bookId + '\'' +
                ", bookName='" + bookName + '\'' +
                ", author='" + author + '\'' +
                ", publisher='" + publisher + '\'' +
                ", isbn='" + isbn + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", storageDate=" + storageDate +
                ", categoryId='" + categoryId + '\'' +
                '}';
    }
}


package org.example.service;

import org.example.dao.BookDAO;
import org.example.model.Book;

import java.util.List;

/**
 * 图书业务逻辑层
 */
public class BookService {
    private BookDAO bookDAO = new BookDAO();
    
    /**
     * 添加图书
     */
    public boolean addBook(Book book) {
        return bookDAO.add(book);
    }
    
    /**
     * 根据ID查询图书
     */
    public Book findBookById(String bookId) {
        return bookDAO.findById(bookId);
    }
    
    /**
     * 根据书名查询图书
     */
    public List<Book> findBooksByName(String bookName) {
        return bookDAO.findByBookName(bookName);
    }
    
    /**
     * 根据类别查询图书
     */
    public List<Book> findBooksByCategory(String categoryId) {
        return bookDAO.findByCategoryId(categoryId);
    }
    
    /**
     * 查询所有图书
     */
    public List<Book> findAllBooks() {
        return bookDAO.findAll();
    }
    
    /**
     * 更新图书信息
     */
    public boolean updateBook(Book book) {
        return bookDAO.update(book);
    }
    
    /**
     * 删除图书
     */
    public boolean deleteBook(String bookId) {
        return bookDAO.delete(bookId);
    }
    
    /**
     * 更新库存
     */
    public boolean updateStock(String bookId, int quantity) {
        return bookDAO.updateStock(bookId, quantity);
    }
}


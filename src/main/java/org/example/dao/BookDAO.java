package org.example.dao;

import org.example.model.Book;
import org.example.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书数据访问层
 */
public class BookDAO {
    
    /**
     * 添加图书
     */
    public boolean add(Book book) {
        String sql = "INSERT INTO Book (book_id, book_name, author, publisher, isbn, stock_quantity, storage_date, category_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getBookId());
            pstmt.setString(2, book.getBookName());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setString(5, book.getIsbn());
            pstmt.setInt(6, book.getStockQuantity() != null ? book.getStockQuantity() : 0);
            pstmt.setDate(7, book.getStorageDate() != null ? new Date(book.getStorageDate().getTime()) : null);
            // 如果categoryId为空字符串或null，设置为null以避免外键约束错误
            String categoryId = book.getCategoryId();
            if (categoryId != null && categoryId.trim().isEmpty()) {
                categoryId = null;
            }
            pstmt.setString(8, categoryId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加图书失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询图书
     */
    public Book findById(String bookId) {
        String sql = "SELECT * FROM Book WHERE book_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询图书失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 根据书名模糊查询
     */
    public List<Book> findByBookName(String bookName) {
        String sql = "SELECT * FROM Book WHERE book_name LIKE ?";
        List<Book> books = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return books;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + bookName + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("根据书名查询图书失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return books;
    }
    
    /**
     * 根据类别ID查询
     */
    public List<Book> findByCategoryId(String categoryId) {
        String sql = "SELECT * FROM Book WHERE category_id = ?";
        List<Book> books = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return books;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("根据类别查询图书失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return books;
    }
    
    /**
     * 查询所有图书
     */
    public List<Book> findAll() {
        String sql = "SELECT * FROM Book";
        List<Book> books = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return books;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有图书失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return books;
    }
    
    /**
     * 更新图书信息
     */
    public boolean update(Book book) {
        String sql = "UPDATE Book SET book_name = ?, author = ?, publisher = ?, isbn = ?, stock_quantity = ?, storage_date = ?, category_id = ? WHERE book_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getBookName());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getPublisher());
            pstmt.setString(4, book.getIsbn());
            pstmt.setInt(5, book.getStockQuantity() != null ? book.getStockQuantity() : 0);
            pstmt.setDate(6, book.getStorageDate() != null ? new Date(book.getStorageDate().getTime()) : null);
            // 如果categoryId为空字符串或null，设置为null以避免外键约束错误
            String categoryId = book.getCategoryId();
            if (categoryId != null && categoryId.trim().isEmpty()) {
                categoryId = null;
            }
            pstmt.setString(7, categoryId);
            pstmt.setString(8, book.getBookId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新图书失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 更新库存
     */
    public boolean updateStock(String bookId, int quantity) {
        String sql = "UPDATE Book SET stock_quantity = ? WHERE book_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setString(2, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新图书库存失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除图书
     */
    public boolean delete(String bookId) {
        String sql = "DELETE FROM Book WHERE book_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除图书失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getString("book_id"));
        book.setBookName(rs.getString("book_name"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setIsbn(rs.getString("isbn"));
        book.setStockQuantity(rs.getInt("stock_quantity"));
        Date storageDate = rs.getDate("storage_date");
        book.setStorageDate(storageDate != null ? new java.util.Date(storageDate.getTime()) : null);
        book.setCategoryId(rs.getString("category_id"));
        return book;
    }
}


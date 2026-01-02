package org.example.dao;

import org.example.model.BorrowRecord;
import org.example.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录数据访问层
 */
public class BorrowRecordDAO {
    
    /**
     * 添加借阅记录
     */
    public boolean add(BorrowRecord record) {
        String sql = "INSERT INTO BorrowRecord (record_id, reader_id, book_id, borrow_date, due_date, actual_return_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getRecordId());
            pstmt.setString(2, record.getReaderId());
            pstmt.setString(3, record.getBookId());
            pstmt.setDate(4, record.getBorrowDate() != null ? new Date(record.getBorrowDate().getTime()) : null);
            pstmt.setDate(5, record.getDueDate() != null ? new Date(record.getDueDate().getTime()) : null);
            pstmt.setDate(6, record.getActualReturnDate() != null ? new Date(record.getActualReturnDate().getTime()) : null);
            pstmt.setString(7, record.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加借阅记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询借阅记录
     */
    public BorrowRecord findById(String recordId) {
        String sql = "SELECT * FROM BorrowRecord WHERE record_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, recordId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToRecord(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询借阅记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 根据读者ID查询借阅记录
     */
    public List<BorrowRecord> findByReaderId(String readerId) {
        String sql = "SELECT * FROM BorrowRecord WHERE reader_id = ? ORDER BY borrow_date DESC";
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("根据读者ID查询借阅记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 根据读者ID查询借阅记录（包含图书ISBN和书名）- 返回Map格式
     */
    public List<java.util.Map<String, Object>> findByReaderIdWithBookInfo(String readerId) {
        String sql = "SELECT br.record_id, br.reader_id, br.book_id, br.borrow_date, br.due_date, " +
                     "br.actual_return_date, br.status, b.isbn, b.book_name " +
                     "FROM BorrowRecord br " +
                     "LEFT JOIN Book b ON br.book_id = b.book_id " +
                     "WHERE br.reader_id = ? ORDER BY br.borrow_date DESC";
        List<java.util.Map<String, Object>> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> record = new java.util.HashMap<>();
                record.put("recordId", rs.getString("record_id"));
                record.put("readerId", rs.getString("reader_id"));
                record.put("bookId", rs.getString("book_id"));
                // 将java.sql.Date转换为java.util.Date
                Date borrowDate = rs.getDate("borrow_date");
                record.put("borrowDate", borrowDate != null ? new java.util.Date(borrowDate.getTime()) : null);
                Date dueDate = rs.getDate("due_date");
                record.put("dueDate", dueDate != null ? new java.util.Date(dueDate.getTime()) : null);
                Date actualReturnDate = rs.getDate("actual_return_date");
                record.put("actualReturnDate", actualReturnDate != null ? new java.util.Date(actualReturnDate.getTime()) : null);
                record.put("status", rs.getString("status"));
                String isbn = rs.getString("isbn");
                String bookName = rs.getString("book_name");
                record.put("isbn", isbn);
                record.put("bookName", bookName);
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("根据读者ID查询借阅记录失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 查询当前在借的记录（包含图书ISBN和类别名称）
     */
    public List<BorrowRecord> findCurrentBorrows(String readerId) {
        String sql = "SELECT br.*, b.isbn, bc.category_name " +
                     "FROM BorrowRecord br " +
                     "LEFT JOIN Book b ON br.book_id = b.book_id " +
                     "LEFT JOIN BookCategory bc ON b.category_id = bc.category_id " +
                     "WHERE br.reader_id = ? AND br.status = '在借'";
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                BorrowRecord record = mapResultSetToRecord(rs);
                // 将ISBN和类别名称存储为临时属性（通过反射或扩展字段）
                // 由于BorrowRecord没有这些字段，我们需要在Service层处理
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("查询当前借阅记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 查询当前在借的记录（包含图书ISBN和书名）- 返回Map格式
     */
    public List<java.util.Map<String, Object>> findCurrentBorrowsWithBookInfo(String readerId) {
        String sql = "SELECT br.record_id, br.reader_id, br.book_id, br.borrow_date, br.due_date, " +
                     "br.actual_return_date, br.status, b.isbn, b.book_name " +
                     "FROM BorrowRecord br " +
                     "LEFT JOIN Book b ON br.book_id = b.book_id " +
                     "WHERE br.reader_id = ? AND br.status = '在借'";
        List<java.util.Map<String, Object>> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> record = new java.util.HashMap<>();
                record.put("recordId", rs.getString("record_id"));
                record.put("readerId", rs.getString("reader_id"));
                record.put("bookId", rs.getString("book_id"));
                // 将java.sql.Date转换为java.util.Date
                Date borrowDate = rs.getDate("borrow_date");
                record.put("borrowDate", borrowDate != null ? new java.util.Date(borrowDate.getTime()) : null);
                Date dueDate = rs.getDate("due_date");
                record.put("dueDate", dueDate != null ? new java.util.Date(dueDate.getTime()) : null);
                Date actualReturnDate = rs.getDate("actual_return_date");
                record.put("actualReturnDate", actualReturnDate != null ? new java.util.Date(actualReturnDate.getTime()) : null);
                record.put("status", rs.getString("status"));
                String isbn = rs.getString("isbn");
                String bookName = rs.getString("book_name");
                record.put("isbn", isbn);
                record.put("bookName", bookName);
                records.add(record);
            }
        } catch (SQLException e) {
            System.err.println("查询当前借阅记录失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 查询所有逾期未还的记录
     */
    public List<BorrowRecord> findOverdueRecords() {
        String sql = "SELECT * FROM BorrowRecord WHERE status = '逾期' OR (status = '在借' AND due_date < CURDATE())";
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询逾期记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 查询所有借阅记录
     */
    public List<BorrowRecord> findAll() {
        String sql = "SELECT * FROM BorrowRecord ORDER BY borrow_date DESC";
        List<BorrowRecord> records = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return records;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有借阅记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return records;
    }
    
    /**
     * 更新借阅记录
     */
    public boolean update(BorrowRecord record) {
        String sql = "UPDATE BorrowRecord SET reader_id = ?, book_id = ?, borrow_date = ?, due_date = ?, actual_return_date = ?, status = ? WHERE record_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getReaderId());
            pstmt.setString(2, record.getBookId());
            pstmt.setDate(3, record.getBorrowDate() != null ? new Date(record.getBorrowDate().getTime()) : null);
            pstmt.setDate(4, record.getDueDate() != null ? new Date(record.getDueDate().getTime()) : null);
            pstmt.setDate(5, record.getActualReturnDate() != null ? new Date(record.getActualReturnDate().getTime()) : null);
            pstmt.setString(6, record.getStatus());
            pstmt.setString(7, record.getRecordId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新借阅记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除借阅记录
     */
    public boolean delete(String recordId) {
        String sql = "DELETE FROM BorrowRecord WHERE record_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, recordId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除借阅记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private BorrowRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(rs.getString("record_id"));
        record.setReaderId(rs.getString("reader_id"));
        record.setBookId(rs.getString("book_id"));
        Date borrowDate = rs.getDate("borrow_date");
        record.setBorrowDate(borrowDate != null ? new java.util.Date(borrowDate.getTime()) : null);
        Date dueDate = rs.getDate("due_date");
        record.setDueDate(dueDate != null ? new java.util.Date(dueDate.getTime()) : null);
        Date actualReturnDate = rs.getDate("actual_return_date");
        record.setActualReturnDate(actualReturnDate != null ? new java.util.Date(actualReturnDate.getTime()) : null);
        record.setStatus(rs.getString("status"));
        return record;
    }
}


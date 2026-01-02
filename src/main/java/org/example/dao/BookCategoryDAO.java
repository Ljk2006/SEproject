package org.example.dao;

import org.example.model.BookCategory;
import org.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书类别数据访问层
 */
public class BookCategoryDAO {
    
    /**
     * 添加图书类别
     */
    public boolean add(BookCategory category) {
        String sql = "INSERT INTO BookCategory (category_id, category_name, category_desc, status) VALUES (?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category.getCategoryId());
            pstmt.setString(2, category.getCategoryName());
            pstmt.setString(3, category.getCategoryDesc());
            pstmt.setString(4, category.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加图书类别失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询图书类别
     */
    public BookCategory findById(String categoryId) {
        String sql = "SELECT * FROM BookCategory WHERE category_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCategory(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询图书类别失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 查询所有图书类别
     */
    public List<BookCategory> findAll() {
        String sql = "SELECT * FROM BookCategory";
        List<BookCategory> categories = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return categories;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有图书类别失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return categories;
    }
    
    /**
     * 更新图书类别
     */
    public boolean update(BookCategory category) {
        String sql = "UPDATE BookCategory SET category_name = ?, category_desc = ?, status = ? WHERE category_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category.getCategoryName());
            pstmt.setString(2, category.getCategoryDesc());
            pstmt.setString(3, category.getStatus());
            pstmt.setString(4, category.getCategoryId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新图书类别失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除图书类别
     */
    public boolean delete(String categoryId) {
        String sql = "DELETE FROM BookCategory WHERE category_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除图书类别失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private BookCategory mapResultSetToCategory(ResultSet rs) throws SQLException {
        BookCategory category = new BookCategory();
        category.setCategoryId(rs.getString("category_id"));
        category.setCategoryName(rs.getString("category_name"));
        category.setCategoryDesc(rs.getString("category_desc"));
        category.setStatus(rs.getString("status"));
        return category;
    }
}


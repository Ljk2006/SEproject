package org.example.dao;

import org.example.model.Reader;
import org.example.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 读者数据访问层
 */
public class ReaderDAO {
    
    /**
     * 添加读者
     */
    public boolean add(Reader reader) {
        String sql = "INSERT INTO Reader (reader_id, name, age, gender, id_card, phone, register_date, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reader.getReaderId());
            pstmt.setString(2, reader.getName());
            pstmt.setObject(3, reader.getAge());
            pstmt.setString(4, reader.getGender());
            pstmt.setString(5, reader.getIdCard());
            pstmt.setString(6, reader.getPhone());
            pstmt.setDate(7, reader.getRegisterDate() != null ? new Date(reader.getRegisterDate().getTime()) : null);
            pstmt.setString(8, reader.getPassword());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加读者失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询读者
     */
    public Reader findById(String readerId) {
        String sql = "SELECT * FROM Reader WHERE reader_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToReader(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询读者失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 根据ID和密码验证登录
     */
    public Reader login(String readerId, String password) {
        String sql = "SELECT * FROM Reader WHERE reader_id = ? AND password = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToReader(rs);
            }
        } catch (SQLException e) {
            System.err.println("读者登录验证失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 查询所有读者
     */
    public List<Reader> findAll() {
        String sql = "SELECT * FROM Reader";
        List<Reader> readers = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return readers;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                readers.add(mapResultSetToReader(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有读者失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return readers;
    }
    
    /**
     * 更新读者信息
     */
    public boolean update(Reader reader) {
        String sql = "UPDATE Reader SET name = ?, age = ?, gender = ?, id_card = ?, phone = ?, register_date = ?, password = ? WHERE reader_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reader.getName());
            pstmt.setObject(2, reader.getAge());
            pstmt.setString(3, reader.getGender());
            pstmt.setString(4, reader.getIdCard());
            pstmt.setString(5, reader.getPhone());
            pstmt.setDate(6, reader.getRegisterDate() != null ? new Date(reader.getRegisterDate().getTime()) : null);
            pstmt.setString(7, reader.getPassword());
            pstmt.setString(8, reader.getReaderId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新读者失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 更新密码
     */
    public boolean updatePassword(String readerId, String newPassword) {
        String sql = "UPDATE Reader SET password = ? WHERE reader_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, readerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新读者密码失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除读者
     */
    public boolean delete(String readerId) {
        String sql = "DELETE FROM Reader WHERE reader_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除读者失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private Reader mapResultSetToReader(ResultSet rs) throws SQLException {
        Reader reader = new Reader();
        reader.setReaderId(rs.getString("reader_id"));
        reader.setName(rs.getString("name"));
        reader.setAge(rs.getInt("age"));
        reader.setGender(rs.getString("gender"));
        reader.setIdCard(rs.getString("id_card"));
        reader.setPhone(rs.getString("phone"));
        Date registerDate = rs.getDate("register_date");
        reader.setRegisterDate(registerDate != null ? new java.util.Date(registerDate.getTime()) : null);
        reader.setPassword(rs.getString("password"));
        return reader;
    }
}


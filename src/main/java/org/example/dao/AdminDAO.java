package org.example.dao;

import org.example.model.Admin;
import org.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员数据访问层
 */
public class AdminDAO {
    
    /**
     * 添加管理员
     */
    public boolean add(Admin admin) {
        String sql = "INSERT INTO Admin (admin_id, name, job_number, phone, password, permission_level) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, admin.getAdminId());
            pstmt.setString(2, admin.getName());
            pstmt.setString(3, admin.getJobNumber());
            pstmt.setString(4, admin.getPhone());
            pstmt.setString(5, admin.getPassword());
            pstmt.setString(6, admin.getPermissionLevel());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加管理员失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询管理员
     */
    public Admin findById(String adminId) {
        String sql = "SELECT * FROM Admin WHERE admin_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询管理员失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 根据ID和密码验证登录
     */
    public Admin login(String adminId, String password) {
        String sql = "SELECT * FROM Admin WHERE admin_id = ? AND password = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminId);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        } catch (SQLException e) {
            System.err.println("管理员登录验证失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 查询所有管理员
     */
    public List<Admin> findAll() {
        String sql = "SELECT * FROM Admin";
        List<Admin> admins = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return admins;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                admins.add(mapResultSetToAdmin(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有管理员失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return admins;
    }
    
    /**
     * 更新管理员信息
     */
    public boolean update(Admin admin) {
        String sql = "UPDATE Admin SET name = ?, job_number = ?, phone = ?, password = ?, permission_level = ? WHERE admin_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, admin.getName());
            pstmt.setString(2, admin.getJobNumber());
            pstmt.setString(3, admin.getPhone());
            pstmt.setString(4, admin.getPassword());
            pstmt.setString(5, admin.getPermissionLevel());
            pstmt.setString(6, admin.getAdminId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新管理员失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 更新密码
     */
    public boolean updatePassword(String adminId, String newPassword) {
        String sql = "UPDATE Admin SET password = ? WHERE admin_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, adminId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新管理员密码失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除管理员
     */
    public boolean delete(String adminId) {
        String sql = "DELETE FROM Admin WHERE admin_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除管理员失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setAdminId(rs.getString("admin_id"));
        admin.setName(rs.getString("name"));
        admin.setJobNumber(rs.getString("job_number"));
        admin.setPhone(rs.getString("phone"));
        admin.setPassword(rs.getString("password"));
        admin.setPermissionLevel(rs.getString("permission_level"));
        return admin;
    }
}


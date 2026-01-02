package org.example.dao;

import org.example.model.PenaltyRecord;
import org.example.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 罚款记录数据访问层
 */
public class PenaltyRecordDAO {
    
    /**
     * 添加罚款记录
     */
    public boolean add(PenaltyRecord penalty) {
        String sql = "INSERT INTO PenaltyRecord (penalty_id, record_id, reader_id, penalty_amount, overdue_days, generate_date, pay_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, penalty.getPenaltyId());
            pstmt.setString(2, penalty.getRecordId());
            pstmt.setString(3, penalty.getReaderId());
            pstmt.setBigDecimal(4, penalty.getPenaltyAmount());
            pstmt.setInt(5, penalty.getOverdueDays());
            pstmt.setDate(6, penalty.getGenerateDate() != null ? new Date(penalty.getGenerateDate().getTime()) : null);
            pstmt.setDate(7, penalty.getPayDate() != null ? new Date(penalty.getPayDate().getTime()) : null);
            pstmt.setString(8, penalty.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("添加罚款记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 根据ID查询罚款记录
     */
    public PenaltyRecord findById(String penaltyId) {
        String sql = "SELECT * FROM PenaltyRecord WHERE penalty_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return null;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, penaltyId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToPenalty(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询罚款记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return null;
    }
    
    /**
     * 根据读者ID查询罚款记录
     */
    public List<PenaltyRecord> findByReaderId(String readerId) {
        String sql = "SELECT * FROM PenaltyRecord WHERE reader_id = ? ORDER BY generate_date DESC";
        List<PenaltyRecord> penalties = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return penalties;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                penalties.add(mapResultSetToPenalty(rs));
            }
        } catch (SQLException e) {
            System.err.println("根据读者ID查询罚款记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return penalties;
    }
    
    /**
     * 查询未缴纳的罚款
     */
    public List<PenaltyRecord> findUnpaidPenalties(String readerId) {
        String sql = "SELECT * FROM PenaltyRecord WHERE reader_id = ? AND status = '未缴纳'";
        List<PenaltyRecord> penalties = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return penalties;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, readerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                penalties.add(mapResultSetToPenalty(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询未缴纳罚款失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return penalties;
    }
    
    /**
     * 查询所有罚款记录
     */
    public List<PenaltyRecord> findAll() {
        String sql = "SELECT * FROM PenaltyRecord ORDER BY generate_date DESC";
        List<PenaltyRecord> penalties = new ArrayList<>();
        Connection conn = DBUtil.getConnection();
        if (conn == null) return penalties;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                penalties.add(mapResultSetToPenalty(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询所有罚款记录失败: " + e.getMessage());
        } finally {
            DBUtil.closeConnection(conn);
        }
        return penalties;
    }
    
    /**
     * 更新罚款记录
     */
    public boolean update(PenaltyRecord penalty) {
        String sql = "UPDATE PenaltyRecord SET record_id = ?, reader_id = ?, penalty_amount = ?, overdue_days = ?, generate_date = ?, pay_date = ?, status = ? WHERE penalty_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, penalty.getRecordId());
            pstmt.setString(2, penalty.getReaderId());
            pstmt.setBigDecimal(3, penalty.getPenaltyAmount());
            pstmt.setInt(4, penalty.getOverdueDays());
            pstmt.setDate(5, penalty.getGenerateDate() != null ? new Date(penalty.getGenerateDate().getTime()) : null);
            pstmt.setDate(6, penalty.getPayDate() != null ? new Date(penalty.getPayDate().getTime()) : null);
            pstmt.setString(7, penalty.getStatus());
            pstmt.setString(8, penalty.getPenaltyId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("更新罚款记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 更新罚款状态为已缴纳
     */
    public boolean payPenalty(String penaltyId) {
        String sql = "UPDATE PenaltyRecord SET status = '已缴纳', pay_date = CURDATE() WHERE penalty_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, penaltyId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("缴纳罚款失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 删除罚款记录
     */
    public boolean delete(String penaltyId) {
        String sql = "DELETE FROM PenaltyRecord WHERE penalty_id = ?";
        Connection conn = DBUtil.getConnection();
        if (conn == null) return false;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, penaltyId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("删除罚款记录失败: " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    private PenaltyRecord mapResultSetToPenalty(ResultSet rs) throws SQLException {
        PenaltyRecord penalty = new PenaltyRecord();
        penalty.setPenaltyId(rs.getString("penalty_id"));
        penalty.setRecordId(rs.getString("record_id"));
        penalty.setReaderId(rs.getString("reader_id"));
        penalty.setPenaltyAmount(rs.getBigDecimal("penalty_amount"));
        penalty.setOverdueDays(rs.getInt("overdue_days"));
        Date generateDate = rs.getDate("generate_date");
        penalty.setGenerateDate(generateDate != null ? new java.util.Date(generateDate.getTime()) : null);
        Date payDate = rs.getDate("pay_date");
        penalty.setPayDate(payDate != null ? new java.util.Date(payDate.getTime()) : null);
        penalty.setStatus(rs.getString("status"));
        return penalty;
    }
}


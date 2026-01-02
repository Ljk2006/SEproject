package org.example.service;

import org.example.dao.PenaltyRecordDAO;
import org.example.model.PenaltyRecord;

import java.math.BigDecimal;
import java.util.List;

/**
 * 罚款业务逻辑层
 */
public class PenaltyService {
    private PenaltyRecordDAO penaltyRecordDAO = new PenaltyRecordDAO();
    
    /**
     * 查询读者的罚款记录
     */
    public List<PenaltyRecord> getPenaltiesByReader(String readerId) {
        return penaltyRecordDAO.findByReaderId(readerId);
    }
    
    /**
     * 查询未缴纳的罚款
     */
    public List<PenaltyRecord> getUnpaidPenalties(String readerId) {
        return penaltyRecordDAO.findUnpaidPenalties(readerId);
    }
    
    /**
     * 缴纳罚款
     */
    public boolean payPenalty(String penaltyId) {
        return penaltyRecordDAO.payPenalty(penaltyId);
    }
    
    /**
     * 计算总未缴纳罚款金额
     */
    public BigDecimal calculateTotalUnpaidAmount(String readerId) {
        List<PenaltyRecord> unpaidPenalties = penaltyRecordDAO.findUnpaidPenalties(readerId);
        BigDecimal total = BigDecimal.ZERO;
        for (PenaltyRecord penalty : unpaidPenalties) {
            total = total.add(penalty.getPenaltyAmount());
        }
        return total;
    }
}


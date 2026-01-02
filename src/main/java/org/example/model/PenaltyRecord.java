package org.example.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 罚款记录实体类
 */
public class PenaltyRecord {
    private String penaltyId;
    private String recordId;
    private String readerId;
    private BigDecimal penaltyAmount;
    private Integer overdueDays;
    private Date generateDate;
    private Date payDate;
    private String status; // 未缴纳、已缴纳
    
    public PenaltyRecord() {
    }
    
    public PenaltyRecord(String penaltyId, String recordId, String readerId, BigDecimal penaltyAmount, Integer overdueDays, Date generateDate, Date payDate, String status) {
        this.penaltyId = penaltyId;
        this.recordId = recordId;
        this.readerId = readerId;
        this.penaltyAmount = penaltyAmount;
        this.overdueDays = overdueDays;
        this.generateDate = generateDate;
        this.payDate = payDate;
        this.status = status;
    }
    
    public String getPenaltyId() {
        return penaltyId;
    }
    
    public void setPenaltyId(String penaltyId) {
        this.penaltyId = penaltyId;
    }
    
    public String getRecordId() {
        return recordId;
    }
    
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
    
    public String getReaderId() {
        return readerId;
    }
    
    public void setReaderId(String readerId) {
        this.readerId = readerId;
    }
    
    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }
    
    public void setPenaltyAmount(BigDecimal penaltyAmount) {
        this.penaltyAmount = penaltyAmount;
    }
    
    public Integer getOverdueDays() {
        return overdueDays;
    }
    
    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }
    
    public Date getGenerateDate() {
        return generateDate;
    }
    
    public void setGenerateDate(Date generateDate) {
        this.generateDate = generateDate;
    }
    
    public Date getPayDate() {
        return payDate;
    }
    
    public void setPayDate(Date payDate) {
        this.payDate = payDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "PenaltyRecord{" +
                "penaltyId='" + penaltyId + '\'' +
                ", recordId='" + recordId + '\'' +
                ", readerId='" + readerId + '\'' +
                ", penaltyAmount=" + penaltyAmount +
                ", overdueDays=" + overdueDays +
                ", generateDate=" + generateDate +
                ", payDate=" + payDate +
                ", status='" + status + '\'' +
                '}';
    }
}


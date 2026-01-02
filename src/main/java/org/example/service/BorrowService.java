package org.example.service;

import org.example.dao.BookDAO;
import org.example.dao.BorrowRecordDAO;
import org.example.dao.PenaltyRecordDAO;
import org.example.model.Book;
import org.example.model.BorrowRecord;
import org.example.model.PenaltyRecord;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 借阅业务逻辑层
 * 实现借书、还书等核心业务逻辑
 */
public class BorrowService {
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private BookDAO bookDAO = new BookDAO();
    private PenaltyRecordDAO penaltyRecordDAO = new PenaltyRecordDAO();
    
    // 借阅期限（天）
    private static final int BORROW_DAYS = 30;
    // 每日罚款金额（元）
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("0.5");
    
    /**
     * 借书业务逻辑
     * 1. 检查读者是否有未支付罚款
     * 2. 检查读者是否有逾期未还图书
     * 3. 检查图书库存
     * 4. 执行借书操作（事务处理）
     */
    public String borrowBook(String readerId, String bookId) {
        // 1. 检查是否有未支付罚款
        List<PenaltyRecord> unpaidPenalties = penaltyRecordDAO.findUnpaidPenalties(readerId);
        if (!unpaidPenalties.isEmpty()) {
            return "借书失败：您有未支付的罚款，请先缴纳罚款后再借书";
        }
        
        // 2. 检查是否有逾期未还图书
        List<BorrowRecord> currentBorrows = borrowRecordDAO.findCurrentBorrows(readerId);
        Date today = new Date();
        for (BorrowRecord record : currentBorrows) {
            if (record.getDueDate().before(today)) {
                return "借书失败：您有逾期未还的图书，请先归还后再借书";
            }
        }
        
        // 3. 检查图书库存
        Book book = bookDAO.findById(bookId);
        if (book == null) {
            return "借书失败：图书不存在";
        }
        if (book.getStockQuantity() <= 0) {
            return "借书失败：图书库存不足";
        }
        
        // 4. 执行借书操作
        try {
            // 创建借阅记录
            BorrowRecord record = new BorrowRecord();
            record.setRecordId(generateRecordId());
            record.setReaderId(readerId);
            record.setBookId(bookId);
            record.setBorrowDate(today);
            
            // 计算应还日期（30天后）
            Calendar cal = Calendar.getInstance();
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, BORROW_DAYS);
            record.setDueDate(cal.getTime());
            
            record.setStatus("在借");
            
            // 插入借阅记录
            if (!borrowRecordDAO.add(record)) {
                return "借书失败：创建借阅记录失败";
            }
            
            // 更新库存（减1）
            int newStock = book.getStockQuantity() - 1;
            if (!bookDAO.updateStock(bookId, newStock)) {
                return "借书失败：更新库存失败";
            }
            
            return "借书成功！应还日期：" + formatDate(cal.getTime());
        } catch (Exception e) {
            return "借书失败：" + e.getMessage();
        }
    }
    
    /**
     * 还书业务逻辑
     * 1. 计算是否逾期
     * 2. 如果逾期，生成罚款记录
     * 3. 更新借阅记录状态
     * 4. 恢复图书库存
     */
    public String returnBook(String recordId) {
        BorrowRecord record = borrowRecordDAO.findById(recordId);
        if (record == null) {
            return "还书失败：借阅记录不存在";
        }
        
        if ("已还".equals(record.getStatus())) {
            return "还书失败：该图书已经归还";
        }
        
        Date today = new Date();
        Date dueDate = record.getDueDate();
        
        try {
            // 更新借阅记录
            record.setActualReturnDate(today);
            
            // 计算是否逾期
            long daysDiff = (today.getTime() - dueDate.getTime()) / (1000 * 60 * 60 * 24);
            
            if (daysDiff > 0) {
                // 逾期，生成罚款记录
                record.setStatus("逾期");
                
                PenaltyRecord penalty = new PenaltyRecord();
                penalty.setPenaltyId(generatePenaltyId());
                penalty.setRecordId(recordId);
                penalty.setReaderId(record.getReaderId());
                penalty.setOverdueDays((int) daysDiff);
                penalty.setPenaltyAmount(DAILY_PENALTY.multiply(new BigDecimal(daysDiff)));
                penalty.setGenerateDate(today);
                penalty.setStatus("未缴纳");
                
                if (!penaltyRecordDAO.add(penalty)) {
                    return "还书失败：生成罚款记录失败";
                }
            } else {
                record.setStatus("已还");
            }
            
            // 更新借阅记录
            if (!borrowRecordDAO.update(record)) {
                return "还书失败：更新借阅记录失败";
            }
            
            // 恢复库存（加1）
            Book book = bookDAO.findById(record.getBookId());
            if (book != null) {
                int newStock = book.getStockQuantity() + 1;
                bookDAO.updateStock(record.getBookId(), newStock);
            }
            
            if (daysDiff > 0) {
                return "还书成功！但已逾期" + daysDiff + "天，需缴纳罚款：" + 
                       DAILY_PENALTY.multiply(new BigDecimal(daysDiff)) + "元";
            } else {
                return "还书成功！";
            }
        } catch (Exception e) {
            return "还书失败：" + e.getMessage();
        }
    }
    
    /**
     * 查询读者的当前借阅
     */
    public List<BorrowRecord> getCurrentBorrows(String readerId) {
        return borrowRecordDAO.findCurrentBorrows(readerId);
    }
    
    /**
     * 查询读者的当前借阅（包含图书信息）
     */
    public List<java.util.Map<String, Object>> getCurrentBorrowsWithBookInfo(String readerId) {
        return borrowRecordDAO.findCurrentBorrowsWithBookInfo(readerId);
    }
    
    /**
     * 查询读者的历史借阅
     */
    public List<BorrowRecord> getHistoryBorrows(String readerId) {
        return borrowRecordDAO.findByReaderId(readerId);
    }
    
    /**
     * 查询读者的历史借阅（包含图书信息）
     */
    public List<java.util.Map<String, Object>> getHistoryBorrowsWithBookInfo(String readerId) {
        return borrowRecordDAO.findByReaderIdWithBookInfo(readerId);
    }
    
    /**
     * 查询所有逾期记录
     */
    public List<BorrowRecord> getOverdueRecords() {
        return borrowRecordDAO.findOverdueRecords();
    }
    
    /**
     * 生成借阅记录ID
     */
    private String generateRecordId() {
        return "BR" + System.currentTimeMillis();
    }
    
    /**
     * 生成罚款记录ID
     */
    private String generatePenaltyId() {
        return "PN" + System.currentTimeMillis();
    }
    
    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return String.format("%d-%02d-%02d", 
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH));
    }
}


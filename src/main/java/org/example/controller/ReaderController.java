package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.model.Book;
import org.example.model.BookCategory;
import org.example.model.PenaltyRecord;
import org.example.model.Reader;
import org.example.service.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 读者功能控制器
 */
@RestController
@RequestMapping("/api/reader")
public class ReaderController {
    
    private BookService bookService = new BookService();
    private BorrowService borrowService = new BorrowService();
    private PenaltyService penaltyService = new PenaltyService();
    private ReaderService readerService = new ReaderService();
    
    // 检查读者登录状态
    private boolean checkReader(HttpSession session) {
        return session.getAttribute("reader") != null;
    }
    
    // ========== 借还书 ==========
    @PostMapping("/borrow")
    public Map<String, Object> borrowBook(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        
        // 参数验证
        if (params == null) {
            result.put("success", false);
            result.put("message", "请求参数不能为空");
            return result;
        }
        
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            String bookId = params.get("bookId");
            
            // 验证参数
            if (bookId == null || bookId.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择要借阅的图书");
                return result;
            }
            
            String message = borrowService.borrowBook(reader.getReaderId(), bookId);
            result.put("success", message.contains("成功"));
            result.put("message", message);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "借书失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    @PostMapping("/return")
    public Map<String, Object> returnBook(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        
        // 参数验证
        if (params == null) {
            result.put("success", false);
            result.put("message", "请求参数不能为空");
            return result;
        }
        
        try {
            String recordId = params.get("recordId");
            
            // 验证参数
            if (recordId == null || recordId.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择要归还的借阅记录");
                return result;
            }
            
            String message = borrowService.returnBook(recordId);
            result.put("success", message.contains("成功"));
            result.put("message", message);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "还书失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    @GetMapping("/borrows/current")
    public Map<String, Object> getCurrentBorrows(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            List<java.util.Map<String, Object>> records = borrowService.getCurrentBorrowsWithBookInfo(reader.getReaderId());
            result.put("success", true);
            result.put("data", records != null ? records : new ArrayList<>());
            if (records == null || records.isEmpty()) {
                result.put("message", "您当前没有在借的图书");
            } else {
                result.put("message", "查询成功，共找到 " + records.size() + " 本在借图书");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    @GetMapping("/borrows/history")
    public Map<String, Object> getHistoryBorrows(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            List<java.util.Map<String, Object>> records = borrowService.getHistoryBorrowsWithBookInfo(reader.getReaderId());
            result.put("success", true);
            result.put("data", records != null ? records : new ArrayList<>());
            if (records == null || records.isEmpty()) {
                result.put("message", "您还没有借阅记录");
            } else {
                result.put("message", "查询成功，共找到 " + records.size() + " 条借阅记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    // ========== 图书查询 ==========
    @GetMapping("/books")
    public Map<String, Object> getAllBooks(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        try {
            List<Book> books = bookService.findAllBooks();
            
            if (books == null) {
                result.put("success", false);
                result.put("message", "查询图书失败，数据为空");
                return result;
            }
            
            // 为每本书添加类别名称
            BookCategoryService categoryService = new BookCategoryService();
            List<Map<String, Object>> booksWithCategory = new ArrayList<>();
            for (Book book : books) {
                Map<String, Object> bookMap = new HashMap<>();
                bookMap.put("bookId", book.getBookId());
                bookMap.put("bookName", book.getBookName());
                bookMap.put("author", book.getAuthor());
                bookMap.put("publisher", book.getPublisher());
                bookMap.put("isbn", book.getIsbn());
                bookMap.put("stockQuantity", book.getStockQuantity());
                bookMap.put("storageDate", book.getStorageDate());
                bookMap.put("categoryId", book.getCategoryId());
                // 查询类别名称
                if (book.getCategoryId() != null && !book.getCategoryId().trim().isEmpty()) {
                    BookCategory category = categoryService.getCategoryById(book.getCategoryId());
                    bookMap.put("categoryName", category != null ? category.getCategoryName() : null);
                } else {
                    bookMap.put("categoryName", null);
                }
                booksWithCategory.add(bookMap);
            }
            
            result.put("success", true);
            result.put("data", booksWithCategory);
            if (booksWithCategory.isEmpty()) {
                result.put("message", "当前没有可借阅的图书");
            } else {
                result.put("message", "查询成功，共找到 " + booksWithCategory.size() + " 本图书");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    @GetMapping("/books/search")
    public Map<String, Object> searchBooks(@RequestParam(value = "bookName", required = false) String bookName,
                                           @RequestParam(value = "categoryId", required = false) String categoryId,
                                           HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "您尚未登录，请先登录");
            return result;
        }
        try {
            List<Book> books;
            if (bookName != null && !bookName.trim().isEmpty()) {
                books = bookService.findBooksByName(bookName.trim());
            } else if (categoryId != null && !categoryId.trim().isEmpty()) {
                books = bookService.findBooksByCategory(categoryId.trim());
            } else {
                books = bookService.findAllBooks();
            }
            
            if (books == null) {
                result.put("success", false);
                result.put("message", "查询图书失败，数据为空");
                return result;
            }
            
            // 为每本书添加类别名称
            BookCategoryService categoryService = new BookCategoryService();
            List<Map<String, Object>> booksWithCategory = new ArrayList<>();
            for (Book book : books) {
                Map<String, Object> bookMap = new HashMap<>();
                bookMap.put("bookId", book.getBookId());
                bookMap.put("bookName", book.getBookName());
                bookMap.put("author", book.getAuthor());
                bookMap.put("publisher", book.getPublisher());
                bookMap.put("isbn", book.getIsbn());
                bookMap.put("stockQuantity", book.getStockQuantity());
                bookMap.put("storageDate", book.getStorageDate());
                bookMap.put("categoryId", book.getCategoryId());
                // 查询类别名称
                if (book.getCategoryId() != null && !book.getCategoryId().trim().isEmpty()) {
                    BookCategory category = categoryService.getCategoryById(book.getCategoryId());
                    bookMap.put("categoryName", category != null ? category.getCategoryName() : null);
                } else {
                    bookMap.put("categoryName", null);
                }
                booksWithCategory.add(bookMap);
            }
            
            result.put("success", true);
            result.put("data", booksWithCategory);
            if (booksWithCategory.isEmpty()) {
                if (bookName != null && !bookName.trim().isEmpty()) {
                    result.put("message", "未找到包含 \"" + bookName + "\" 的图书，请尝试其他关键词");
                } else if (categoryId != null && !categoryId.trim().isEmpty()) {
                    result.put("message", "该类别下暂无图书");
                } else {
                    result.put("message", "当前没有可借阅的图书");
                }
            } else {
                result.put("message", "查询成功，共找到 " + booksWithCategory.size() + " 本图书");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        return result;
    }
    
    // ========== 个人信息 ==========
    @GetMapping("/info")
    public Map<String, Object> getReaderInfo(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            Reader readerInfo = readerService.getReaderById(reader.getReaderId());
            result.put("success", true);
            result.put("data", readerInfo);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            boolean success = readerService.updatePassword(reader.getReaderId(), oldPassword, newPassword);
            result.put("success", success);
            result.put("message", success ? "修改密码成功" : "旧密码错误");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 罚款管理 ==========
    @GetMapping("/penalties")
    public Map<String, Object> getPenalties(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Reader reader = (Reader) session.getAttribute("reader");
            List<PenaltyRecord> penalties = penaltyService.getPenaltiesByReader(reader.getReaderId());
            BigDecimal totalUnpaid = penaltyService.calculateTotalUnpaidAmount(reader.getReaderId());
            result.put("success", true);
            result.put("data", penalties);
            result.put("totalUnpaid", totalUnpaid);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/penalties/pay")
    public Map<String, Object> payPenalty(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            String penaltyId = params.get("penaltyId");
            boolean success = penaltyService.payPenalty(penaltyId);
            result.put("success", success);
            result.put("message", success ? "缴纳罚款成功" : "缴纳罚款失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 图书类别查询 ==========
    @GetMapping("/categories")
    public Map<String, Object> getAllCategories(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkReader(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            BookCategoryService categoryService = new BookCategoryService();
            List<BookCategory> categories = categoryService.getAllCategories();
            result.put("success", true);
            result.put("data", categories);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}


package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.model.Admin;
import org.example.model.Book;
import org.example.model.BookCategory;
import org.example.model.BorrowRecord;
import org.example.model.Reader;
import org.example.service.*;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员功能控制器
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private BookService bookService = new BookService();
    private ReaderService readerService = new ReaderService();
    private BorrowService borrowService = new BorrowService();
    private AdminService adminService = new AdminService();
    
    // 检查管理员登录状态
    private boolean checkAdmin(HttpSession session) {
        return session.getAttribute("admin") != null;
    }
    
    // ========== 图书管理 ==========
    @GetMapping("/books")
    public Map<String, Object> getAllBooks(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            List<Book> books = bookService.findAllBooks();
            result.put("success", true);
            result.put("data", books);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/books")
    public Map<String, Object> addBook(@RequestBody Book book, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = bookService.addBook(book);
            result.put("success", success);
            result.put("message", success ? "添加成功" : "添加失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PutMapping("/books")
    public Map<String, Object> updateBook(@RequestBody Book book, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = bookService.updateBook(book);
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/books/{bookId}")
    public Map<String, Object> getBookById(@PathVariable("bookId") String bookId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Book book = bookService.findBookById(bookId);
            if (book != null) {
                result.put("success", true);
                result.put("data", book);
            } else {
                result.put("success", false);
                result.put("message", "图书不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @DeleteMapping("/books/{bookId}")
    public Map<String, Object> deleteBook(@PathVariable("bookId") String bookId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = bookService.deleteBook(bookId);
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 读者管理 ==========
    @GetMapping("/readers")
    public Map<String, Object> getAllReaders(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            List<Reader> readers = readerService.getAllReaders();
            result.put("success", true);
            result.put("data", readers);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/readers")
    public Map<String, Object> addReader(@RequestBody Reader reader, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = readerService.addReader(reader);
            result.put("success", success);
            result.put("message", success ? "添加成功" : "添加失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PutMapping("/readers")
    public Map<String, Object> updateReader(@RequestBody Reader reader, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = readerService.updateReader(reader);
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @DeleteMapping("/readers/{readerId}")
    public Map<String, Object> deleteReader(@PathVariable("readerId") String readerId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            boolean success = readerService.deleteReader(readerId);
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/readers/reset-password")
    public Map<String, Object> resetReaderPassword(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            String readerId = params.get("readerId");
            String newPassword = params.get("newPassword");
            boolean success = adminService.resetReaderPassword(readerId, newPassword);
            result.put("success", success);
            result.put("message", success ? "重置密码成功" : "重置密码失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 借阅管理 ==========
    @GetMapping("/borrows/{readerId}")
    public Map<String, Object> getBorrowRecords(@PathVariable("readerId") String readerId, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            List<BorrowRecord> records = borrowService.getHistoryBorrows(readerId);
            result.put("success", true);
            result.put("data", records);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/overdue")
    public Map<String, Object> getOverdueRecords(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            List<BorrowRecord> records = borrowService.getOverdueRecords();
            result.put("success", true);
            result.put("data", records);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 个人信息 ==========
    @GetMapping("/info")
    public Map<String, Object> getAdminInfo(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Admin admin = (Admin) session.getAttribute("admin");
            Admin adminInfo = adminService.getAdminById(admin.getAdminId());
            result.put("success", true);
            result.put("data", adminInfo);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            Admin admin = (Admin) session.getAttribute("admin");
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            boolean success = adminService.updatePassword(admin.getAdminId(), oldPassword, newPassword);
            result.put("success", success);
            result.put("message", success ? "修改密码成功" : "旧密码错误");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    // ========== 图书类别管理 ==========
    @GetMapping("/categories")
    public Map<String, Object> getAllCategories(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        if (!checkAdmin(session)) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            BookCategoryService categoryService = new BookCategoryService();
            List<BookCategory> categories = categoryService.getAllCategories();
            result.put("success", true);
            result.put("data", categories);
            // 添加调试信息
            System.out.println("返回类别数量: " + (categories != null ? categories.size() : 0));
            if (categories != null && !categories.isEmpty()) {
                System.out.println("第一个类别: " + categories.get(0).getCategoryId() + " - " + categories.get(0).getCategoryName());
            }
        } catch (Exception e) {
            System.err.println("获取类别失败: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}


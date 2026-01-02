package org.example.ui;

import org.example.model.Admin;
import org.example.model.Book;
import org.example.model.BorrowRecord;
import org.example.model.Reader;
import org.example.service.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * 管理员界面
 */
public class AdminUI {
    private Scanner scanner = new Scanner(System.in);
    private Admin currentAdmin;
    private BookService bookService = new BookService();
    private ReaderService readerService = new ReaderService();
    private BorrowService borrowService = new BorrowService();
    private AdminService adminService = new AdminService();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    
    public AdminUI(Admin admin) {
        this.currentAdmin = admin;
    }
    
    /**
     * 显示管理员主菜单
     */
    public void showAdminMenu() {
        while (true) {
            System.out.println("\n========== 管理员功能菜单 ==========");
            System.out.println("1. 图书管理");
            System.out.println("2. 读者管理");
            System.out.println("3. 查询借阅状态");
            System.out.println("4. 查询逾期信息");
            System.out.println("5. 重置读者密码");
            System.out.println("6. 修改个人密码");
            System.out.println("7. 查询个人信息");
            System.out.println("0. 退出登录");
            System.out.print("请选择：");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    bookManagement();
                    break;
                case "2":
                    readerManagement();
                    break;
                case "3":
                    queryBorrowStatus();
                    break;
                case "4":
                    queryOverdueInfo();
                    break;
                case "5":
                    resetReaderPassword();
                    break;
                case "6":
                    changePassword();
                    break;
                case "7":
                    queryPersonalInfo();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }
    
    /**
     * 图书管理
     */
    private void bookManagement() {
        while (true) {
            System.out.println("\n========== 图书管理 ==========");
            System.out.println("1. 添加图书");
            System.out.println("2. 修改图书");
            System.out.println("3. 删除图书");
            System.out.println("4. 查询图书");
            System.out.println("0. 返回");
            System.out.print("请选择：");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    addBook();
                    break;
                case "2":
                    updateBook();
                    break;
                case "3":
                    deleteBook();
                    break;
                case "4":
                    queryBooks();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }
    
    /**
     * 添加图书
     */
    private void addBook() {
        System.out.println("\n========== 添加图书 ==========");
        Book book = new Book();
        
        System.out.print("图书ID：");
        book.setBookId(scanner.nextLine());
        System.out.print("书名：");
        book.setBookName(scanner.nextLine());
        System.out.print("作者：");
        book.setAuthor(scanner.nextLine());
        System.out.print("出版社：");
        book.setPublisher(scanner.nextLine());
        System.out.print("ISBN：");
        book.setIsbn(scanner.nextLine());
        System.out.print("库存数量：");
        book.setStockQuantity(Integer.parseInt(scanner.nextLine()));
        System.out.print("入库日期（yyyy-MM-dd）：");
        try {
            book.setStorageDate(sdf.parse(scanner.nextLine()));
        } catch (Exception e) {
            book.setStorageDate(new Date());
        }
        System.out.print("类别ID：");
        book.setCategoryId(scanner.nextLine());
        
        if (bookService.addBook(book)) {
            System.out.println("添加图书成功！");
        } else {
            System.out.println("添加图书失败！");
        }
    }
    
    /**
     * 修改图书
     */
    private void updateBook() {
        System.out.println("\n========== 修改图书 ==========");
        System.out.print("请输入图书ID：");
        String bookId = scanner.nextLine();
        Book book = bookService.findBookById(bookId);
        
        if (book == null) {
            System.out.println("图书不存在！");
            return;
        }
        
        System.out.println("当前信息：" + book);
        System.out.print("新书名（直接回车保持原值）：");
        String name = scanner.nextLine();
        if (!name.isEmpty()) book.setBookName(name);
        
        System.out.print("新作者（直接回车保持原值）：");
        String author = scanner.nextLine();
        if (!author.isEmpty()) book.setAuthor(author);
        
        System.out.print("新库存数量（直接回车保持原值）：");
        String stock = scanner.nextLine();
        if (!stock.isEmpty()) book.setStockQuantity(Integer.parseInt(stock));
        
        if (bookService.updateBook(book)) {
            System.out.println("修改图书成功！");
        } else {
            System.out.println("修改图书失败！");
        }
    }
    
    /**
     * 删除图书
     */
    private void deleteBook() {
        System.out.println("\n========== 删除图书 ==========");
        System.out.print("请输入图书ID：");
        String bookId = scanner.nextLine();
        
        if (bookService.deleteBook(bookId)) {
            System.out.println("删除图书成功！");
        } else {
            System.out.println("删除图书失败！");
        }
    }
    
    /**
     * 查询图书
     */
    private void queryBooks() {
        System.out.println("\n========== 查询图书 ==========");
        List<Book> books = bookService.findAllBooks();
        if (books.isEmpty()) {
            System.out.println("暂无图书信息！");
        } else {
            System.out.println("图书列表：");
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }
    
    /**
     * 读者管理
     */
    private void readerManagement() {
        while (true) {
            System.out.println("\n========== 读者管理 ==========");
            System.out.println("1. 添加读者");
            System.out.println("2. 修改读者");
            System.out.println("3. 删除读者");
            System.out.println("4. 查询读者");
            System.out.println("0. 返回");
            System.out.print("请选择：");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    addReader();
                    break;
                case "2":
                    updateReader();
                    break;
                case "3":
                    deleteReader();
                    break;
                case "4":
                    queryReaders();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }
    
    /**
     * 添加读者
     */
    private void addReader() {
        System.out.println("\n========== 添加读者 ==========");
        Reader reader = new Reader();
        
        System.out.print("读者ID：");
        reader.setReaderId(scanner.nextLine());
        System.out.print("姓名：");
        reader.setName(scanner.nextLine());
        System.out.print("年龄：");
        String age = scanner.nextLine();
        reader.setAge(age.isEmpty() ? null : Integer.parseInt(age));
        System.out.print("性别：");
        reader.setGender(scanner.nextLine());
        System.out.print("身份证号：");
        reader.setIdCard(scanner.nextLine());
        System.out.print("电话：");
        reader.setPhone(scanner.nextLine());
        reader.setRegisterDate(new Date());
        System.out.print("密码：");
        reader.setPassword(scanner.nextLine());
        
        if (readerService.addReader(reader)) {
            System.out.println("添加读者成功！");
        } else {
            System.out.println("添加读者失败！");
        }
    }
    
    /**
     * 修改读者
     */
    private void updateReader() {
        System.out.println("\n========== 修改读者 ==========");
        System.out.print("请输入读者ID：");
        String readerId = scanner.nextLine();
        Reader reader = readerService.getReaderById(readerId);
        
        if (reader == null) {
            System.out.println("读者不存在！");
            return;
        }
        
        System.out.println("当前信息：" + reader);
        System.out.print("新姓名（直接回车保持原值）：");
        String name = scanner.nextLine();
        if (!name.isEmpty()) reader.setName(name);
        
        System.out.print("新电话（直接回车保持原值）：");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) reader.setPhone(phone);
        
        if (readerService.updateReader(reader)) {
            System.out.println("修改读者成功！");
        } else {
            System.out.println("修改读者失败！");
        }
    }
    
    /**
     * 删除读者
     */
    private void deleteReader() {
        System.out.println("\n========== 删除读者 ==========");
        System.out.print("请输入读者ID：");
        String readerId = scanner.nextLine();
        
        if (readerService.deleteReader(readerId)) {
            System.out.println("删除读者成功！");
        } else {
            System.out.println("删除读者失败！");
        }
    }
    
    /**
     * 查询读者
     */
    private void queryReaders() {
        System.out.println("\n========== 查询读者 ==========");
        List<Reader> readers = readerService.getAllReaders();
        if (readers.isEmpty()) {
            System.out.println("暂无读者信息！");
        } else {
            System.out.println("读者列表：");
            for (Reader reader : readers) {
                System.out.println(reader);
            }
        }
    }
    
    /**
     * 查询借阅状态
     */
    private void queryBorrowStatus() {
        System.out.println("\n========== 查询借阅状态 ==========");
        System.out.print("请输入读者ID：");
        String readerId = scanner.nextLine();
        
        List<BorrowRecord> records = borrowService.getHistoryBorrows(readerId);
        if (records.isEmpty()) {
            System.out.println("该读者暂无借阅记录！");
        } else {
            System.out.println("借阅记录：");
            for (BorrowRecord record : records) {
                System.out.println(record);
            }
        }
    }
    
    /**
     * 查询逾期信息
     */
    private void queryOverdueInfo() {
        System.out.println("\n========== 查询逾期信息 ==========");
        List<BorrowRecord> overdueRecords = borrowService.getOverdueRecords();
        if (overdueRecords.isEmpty()) {
            System.out.println("暂无逾期记录！");
        } else {
            System.out.println("逾期记录：");
            for (BorrowRecord record : overdueRecords) {
                System.out.println(record);
            }
        }
    }
    
    /**
     * 重置读者密码
     */
    private void resetReaderPassword() {
        System.out.println("\n========== 重置读者密码 ==========");
        System.out.print("请输入读者ID：");
        String readerId = scanner.nextLine();
        System.out.print("请输入新密码：");
        String newPassword = scanner.nextLine();
        
        if (adminService.resetReaderPassword(readerId, newPassword)) {
            System.out.println("重置密码成功！");
        } else {
            System.out.println("重置密码失败！");
        }
    }
    
    /**
     * 修改个人密码
     */
    private void changePassword() {
        System.out.println("\n========== 修改密码 ==========");
        System.out.print("请输入旧密码：");
        String oldPassword = scanner.nextLine();
        System.out.print("请输入新密码：");
        String newPassword = scanner.nextLine();
        
        if (adminService.updatePassword(currentAdmin.getAdminId(), oldPassword, newPassword)) {
            System.out.println("修改密码成功！");
        } else {
            System.out.println("修改密码失败：旧密码错误！");
        }
    }
    
    /**
     * 查询个人信息
     */
    private void queryPersonalInfo() {
        System.out.println("\n========== 个人信息 ==========");
        Admin admin = adminService.getAdminById(currentAdmin.getAdminId());
        if (admin != null) {
            System.out.println("管理员ID：" + admin.getAdminId());
            System.out.println("姓名：" + admin.getName());
            System.out.println("工号：" + admin.getJobNumber());
            System.out.println("电话：" + admin.getPhone());
            System.out.println("权限级别：" + admin.getPermissionLevel());
        }
    }
}


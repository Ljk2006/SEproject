package org.example.ui;

import org.example.model.Book;
import org.example.model.BorrowRecord;
import org.example.model.PenaltyRecord;
import org.example.model.Reader;
import org.example.service.BookService;
import org.example.service.BorrowService;
import org.example.service.PenaltyService;
import org.example.service.ReaderService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * 读者界面
 */
public class ReaderUI {
    private Scanner scanner = new Scanner(System.in);
    private Reader currentReader;
    private BookService bookService = new BookService();
    private BorrowService borrowService = new BorrowService();
    private PenaltyService penaltyService = new PenaltyService();
    private ReaderService readerService = new ReaderService();
    
    public ReaderUI(Reader reader) {
        this.currentReader = reader;
    }
    
    /**
     * 显示读者主菜单
     */
    public void showReaderMenu() {
        while (true) {
            System.out.println("\n========== 读者功能菜单 ==========");
            System.out.println("1. 借书");
            System.out.println("2. 还书");
            System.out.println("3. 查询当前借阅");
            System.out.println("4. 查询历史借阅");
            System.out.println("5. 查询图书信息");
            System.out.println("6. 查询个人信息");
            System.out.println("7. 查询罚款信息");
            System.out.println("8. 缴纳罚款");
            System.out.println("9. 修改密码");
            System.out.println("0. 退出登录");
            System.out.print("请选择：");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    borrowBook();
                    break;
                case "2":
                    returnBook();
                    break;
                case "3":
                    queryCurrentBorrows();
                    break;
                case "4":
                    queryHistoryBorrows();
                    break;
                case "5":
                    queryBooks();
                    break;
                case "6":
                    queryPersonalInfo();
                    break;
                case "7":
                    queryPenalties();
                    break;
                case "8":
                    payPenalty();
                    break;
                case "9":
                    changePassword();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }
    
    /**
     * 借书
     */
    private void borrowBook() {
        System.out.println("\n========== 借书 ==========");
        System.out.print("请输入图书ID：");
        String bookId = scanner.nextLine();
        
        String result = borrowService.borrowBook(currentReader.getReaderId(), bookId);
        System.out.println(result);
    }
    
    /**
     * 还书
     */
    private void returnBook() {
        System.out.println("\n========== 还书 ==========");
        List<BorrowRecord> currentBorrows = borrowService.getCurrentBorrows(currentReader.getReaderId());
        
        if (currentBorrows.isEmpty()) {
            System.out.println("您当前没有借阅的图书！");
            return;
        }
        
        System.out.println("当前借阅记录：");
        for (int i = 0; i < currentBorrows.size(); i++) {
            BorrowRecord record = currentBorrows.get(i);
            System.out.println((i + 1) + ". " + record.getRecordId() + " - 图书ID: " + record.getBookId());
        }
        
        System.out.print("请输入要归还的记录ID：");
        String recordId = scanner.nextLine();
        
        String result = borrowService.returnBook(recordId);
        System.out.println(result);
    }
    
    /**
     * 查询当前借阅
     */
    private void queryCurrentBorrows() {
        System.out.println("\n========== 当前借阅 ==========");
        List<BorrowRecord> records = borrowService.getCurrentBorrows(currentReader.getReaderId());
        
        if (records.isEmpty()) {
            System.out.println("您当前没有借阅的图书！");
        } else {
            System.out.println("当前借阅记录：");
            for (BorrowRecord record : records) {
                System.out.println(record);
            }
        }
    }
    
    /**
     * 查询历史借阅
     */
    private void queryHistoryBorrows() {
        System.out.println("\n========== 历史借阅 ==========");
        List<BorrowRecord> records = borrowService.getHistoryBorrows(currentReader.getReaderId());
        
        if (records.isEmpty()) {
            System.out.println("您暂无借阅记录！");
        } else {
            System.out.println("历史借阅记录：");
            for (BorrowRecord record : records) {
                System.out.println(record);
            }
        }
    }
    
    /**
     * 查询图书信息
     */
    private void queryBooks() {
        System.out.println("\n========== 查询图书 ==========");
        System.out.println("1. 按书名查询");
        System.out.println("2. 按类别查询");
        System.out.println("3. 查询所有图书");
        System.out.print("请选择：");
        
        String choice = scanner.nextLine();
        List<Book> books;
        
        switch (choice) {
            case "1":
                System.out.print("请输入书名（支持模糊查询）：");
                String bookName = scanner.nextLine();
                books = bookService.findBooksByName(bookName);
                break;
            case "2":
                System.out.print("请输入类别ID：");
                String categoryId = scanner.nextLine();
                books = bookService.findBooksByCategory(categoryId);
                break;
            case "3":
                books = bookService.findAllBooks();
                break;
            default:
                System.out.println("无效的选择！");
                return;
        }
        
        if (books.isEmpty()) {
            System.out.println("未找到相关图书！");
        } else {
            System.out.println("图书列表：");
            for (Book book : books) {
                System.out.println(book);
            }
        }
    }
    
    /**
     * 查询个人信息
     */
    private void queryPersonalInfo() {
        System.out.println("\n========== 个人信息 ==========");
        Reader reader = readerService.getReaderById(currentReader.getReaderId());
        if (reader != null) {
            System.out.println("读者ID：" + reader.getReaderId());
            System.out.println("姓名：" + reader.getName());
            System.out.println("年龄：" + reader.getAge());
            System.out.println("性别：" + reader.getGender());
            System.out.println("身份证号：" + reader.getIdCard());
            System.out.println("电话：" + reader.getPhone());
            System.out.println("注册日期：" + reader.getRegisterDate());
        }
    }
    
    /**
     * 查询罚款信息
     */
    private void queryPenalties() {
        System.out.println("\n========== 罚款信息 ==========");
        List<PenaltyRecord> penalties = penaltyService.getPenaltiesByReader(currentReader.getReaderId());
        
        if (penalties.isEmpty()) {
            System.out.println("您暂无罚款记录！");
        } else {
            System.out.println("罚款记录：");
            for (PenaltyRecord penalty : penalties) {
                System.out.println(penalty);
            }
            
            BigDecimal totalUnpaid = penaltyService.calculateTotalUnpaidAmount(currentReader.getReaderId());
            if (totalUnpaid.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println("未缴纳罚款总额：" + totalUnpaid + "元");
            }
        }
    }
    
    /**
     * 缴纳罚款
     */
    private void payPenalty() {
        System.out.println("\n========== 缴纳罚款 ==========");
        List<PenaltyRecord> unpaidPenalties = penaltyService.getUnpaidPenalties(currentReader.getReaderId());
        
        if (unpaidPenalties.isEmpty()) {
            System.out.println("您没有未缴纳的罚款！");
            return;
        }
        
        System.out.println("未缴纳罚款记录：");
        for (int i = 0; i < unpaidPenalties.size(); i++) {
            PenaltyRecord penalty = unpaidPenalties.get(i);
            System.out.println((i + 1) + ". " + penalty.getPenaltyId() + " - 金额: " + penalty.getPenaltyAmount() + "元");
        }
        
        System.out.print("请输入要缴纳的罚款ID：");
        String penaltyId = scanner.nextLine();
        
        if (penaltyService.payPenalty(penaltyId)) {
            System.out.println("缴纳罚款成功！");
        } else {
            System.out.println("缴纳罚款失败！");
        }
    }
    
    /**
     * 修改密码
     */
    private void changePassword() {
        System.out.println("\n========== 修改密码 ==========");
        System.out.print("请输入旧密码：");
        String oldPassword = scanner.nextLine();
        System.out.print("请输入新密码：");
        String newPassword = scanner.nextLine();
        
        if (readerService.updatePassword(currentReader.getReaderId(), oldPassword, newPassword)) {
            System.out.println("修改密码成功！");
        } else {
            System.out.println("修改密码失败：旧密码错误！");
        }
    }
}


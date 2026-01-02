package org.example.ui;

import org.example.model.Admin;
import org.example.model.Reader;
import org.example.service.AdminService;
import org.example.service.ReaderService;

import java.util.Scanner;

/**
 * 登录界面
 */
public class LoginUI {
    private Scanner scanner = new Scanner(System.in);
    private AdminService adminService = new AdminService();
    private ReaderService readerService = new ReaderService();
    
    /**
     * 显示登录菜单
     */
    public void showLoginMenu() {
        while (true) {
            System.out.println("\n========== 图书馆管理系统 ==========");
            System.out.println("1. 管理员登录");
            System.out.println("2. 读者登录");
            System.out.println("0. 退出系统");
            System.out.print("请选择：");
            
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    adminLogin();
                    break;
                case "2":
                    readerLogin();
                    break;
                case "0":
                    System.out.println("感谢使用，再见！");
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }
    
    /**
     * 管理员登录
     */
    private void adminLogin() {
        System.out.println("\n========== 管理员登录 ==========");
        System.out.print("请输入管理员ID：");
        String adminId = scanner.nextLine();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();
        
        Admin admin = adminService.login(adminId, password);
        if (admin != null) {
            System.out.println("登录成功！欢迎，" + admin.getName());
            AdminUI adminUI = new AdminUI(admin);
            adminUI.showAdminMenu();
        } else {
            System.out.println("登录失败：ID或密码错误！");
        }
    }
    
    /**
     * 读者登录
     */
    private void readerLogin() {
        System.out.println("\n========== 读者登录 ==========");
        System.out.print("请输入读者ID：");
        String readerId = scanner.nextLine();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();
        
        Reader reader = readerService.login(readerId, password);
        if (reader != null) {
            System.out.println("登录成功！欢迎，" + reader.getName());
            ReaderUI readerUI = new ReaderUI(reader);
            readerUI.showReaderMenu();
        } else {
            System.out.println("登录失败：ID或密码错误！");
        }
    }
}


package org.example.service;

import org.example.dao.AdminDAO;
import org.example.model.Admin;

/**
 * 管理员业务逻辑层
 */
public class AdminService {
    private AdminDAO adminDAO = new AdminDAO();
    
    /**
     * 管理员登录
     */
    public Admin login(String adminId, String password) {
        return adminDAO.login(adminId, password);
    }
    
    /**
     * 查询管理员信息
     */
    public Admin getAdminById(String adminId) {
        return adminDAO.findById(adminId);
    }
    
    /**
     * 更新密码
     */
    public boolean updatePassword(String adminId, String oldPassword, String newPassword) {
        Admin admin = adminDAO.findById(adminId);
        if (admin == null || !admin.getPassword().equals(oldPassword)) {
            return false;
        }
        return adminDAO.updatePassword(adminId, newPassword);
    }
    
    /**
     * 重置读者密码
     */
    public boolean resetReaderPassword(String readerId, String newPassword) {
        ReaderService readerService = new ReaderService();
        return readerService.updatePassword(readerId, newPassword);
    }
}


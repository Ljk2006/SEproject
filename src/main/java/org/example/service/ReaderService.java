package org.example.service;

import org.example.dao.ReaderDAO;
import org.example.model.Reader;

import java.util.List;

/**
 * 读者业务逻辑层
 */
public class ReaderService {
    private ReaderDAO readerDAO = new ReaderDAO();
    
    /**
     * 读者登录
     */
    public Reader login(String readerId, String password) {
        return readerDAO.login(readerId, password);
    }
    
    /**
     * 添加读者
     */
    public boolean addReader(Reader reader) {
        return readerDAO.add(reader);
    }
    
    /**
     * 查询读者信息
     */
    public Reader getReaderById(String readerId) {
        return readerDAO.findById(readerId);
    }
    
    /**
     * 查询所有读者
     */
    public List<Reader> getAllReaders() {
        return readerDAO.findAll();
    }
    
    /**
     * 更新读者信息
     */
    public boolean updateReader(Reader reader) {
        return readerDAO.update(reader);
    }
    
    /**
     * 更新密码
     */
    public boolean updatePassword(String readerId, String newPassword) {
        return readerDAO.updatePassword(readerId, newPassword);
    }
    
    /**
     * 更新密码（带旧密码验证）
     */
    public boolean updatePassword(String readerId, String oldPassword, String newPassword) {
        Reader reader = readerDAO.findById(readerId);
        if (reader == null || !reader.getPassword().equals(oldPassword)) {
            return false;
        }
        return readerDAO.updatePassword(readerId, newPassword);
    }
    
    /**
     * 删除读者
     */
    public boolean deleteReader(String readerId) {
        return readerDAO.delete(readerId);
    }
}


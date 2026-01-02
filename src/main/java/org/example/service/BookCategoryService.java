package org.example.service;

import org.example.dao.BookCategoryDAO;
import org.example.model.BookCategory;

import java.util.List;

/**
 * 图书类别业务逻辑层
 */
public class BookCategoryService {
    private BookCategoryDAO categoryDAO = new BookCategoryDAO();
    
    /**
     * 添加图书类别
     */
    public boolean addCategory(BookCategory category) {
        return categoryDAO.add(category);
    }
    
    /**
     * 查询所有图书类别
     */
    public List<BookCategory> getAllCategories() {
        return categoryDAO.findAll();
    }
    
    /**
     * 根据ID查询图书类别
     */
    public BookCategory getCategoryById(String categoryId) {
        return categoryDAO.findById(categoryId);
    }
    
    /**
     * 更新图书类别
     */
    public boolean updateCategory(BookCategory category) {
        return categoryDAO.update(category);
    }
    
    /**
     * 删除图书类别
     */
    public boolean deleteCategory(String categoryId) {
        return categoryDAO.delete(categoryId);
    }
}


package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.model.Admin;
import org.example.model.Reader;
import org.example.service.AdminService;
import org.example.service.ReaderService;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 - 处理登录
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private AdminService adminService = new AdminService();
    private ReaderService readerService = new ReaderService();
    
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数验证
        if (params == null) {
            result.put("success", false);
            result.put("message", "请求参数不能为空");
            return result;
        }
        
        String userType = params.get("userType");
        String userId = params.get("userId");
        String password = params.get("password");
        
        // 验证必填参数
        if (userType == null || userType.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择用户类型");
            return result;
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "请输入用户ID");
            return result;
        }
        
        if (password == null || password.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "请输入密码");
            return result;
        }
        
        try {
            if ("admin".equals(userType)) {
                Admin admin = adminService.login(userId, password);
                if (admin != null) {
                    session.setAttribute("admin", admin);
                    session.setAttribute("userType", "admin");
                    result.put("success", true);
                    result.put("message", "登录成功");
                    result.put("redirect", "/admin");
                } else {
                    result.put("success", false);
                    result.put("message", "管理员ID或密码错误，请检查后重试");
                }
            } else if ("reader".equals(userType)) {
                Reader reader = readerService.login(userId, password);
                if (reader != null) {
                    session.setAttribute("reader", reader);
                    session.setAttribute("userType", "reader");
                    result.put("success", true);
                    result.put("message", "登录成功");
                    result.put("redirect", "/reader");
                } else {
                    result.put("success", false);
                    result.put("message", "读者ID或密码错误，请检查后重试");
                }
            } else {
                result.put("success", false);
                result.put("message", "无效的用户类型，请选择管理员或读者");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登录失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        
        return result;
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数验证
        if (params == null) {
            result.put("success", false);
            result.put("message", "请求参数不能为空");
            return result;
        }
        
        try {
            String readerId = (String) params.get("readerId");
            String name = (String) params.get("name");
            String password = (String) params.get("password");
            
            // 验证必填项
            if (readerId == null || readerId.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入读者ID");
                return result;
            }
            
            if (name == null || name.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入姓名");
                return result;
            }
            
            if (password == null || password.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入密码");
                return result;
            }
            
            // 验证密码长度
            if (password.length() < 6) {
                result.put("success", false);
                result.put("message", "密码长度至少为6位");
                return result;
            }
            
            // 检查读者ID是否已存在
            Reader existingReader = readerService.getReaderById(readerId);
            if (existingReader != null) {
                result.put("success", false);
                result.put("message", "该读者ID已存在，请使用其他ID");
                return result;
            }
            
            // 创建读者对象
            Reader reader = new Reader();
            reader.setReaderId(readerId);
            reader.setName(name);
            reader.setPassword(password);
            reader.setRegisterDate(new Date());
            
            // 设置可选字段
            if (params.get("age") != null) {
                try {
                    reader.setAge(Integer.parseInt(params.get("age").toString()));
                } catch (NumberFormatException e) {
                    result.put("success", false);
                    result.put("message", "年龄格式不正确，请输入数字");
                    return result;
                }
            }
            if (params.get("gender") != null) {
                reader.setGender((String) params.get("gender"));
            }
            if (params.get("idCard") != null) {
                reader.setIdCard((String) params.get("idCard"));
            }
            if (params.get("phone") != null) {
                reader.setPhone((String) params.get("phone"));
            }
            
            // 保存读者
            boolean success = readerService.addReader(reader);
            if (success) {
                result.put("success", true);
                result.put("message", "注册成功！请登录");
            } else {
                result.put("success", false);
                result.put("message", "注册失败，请检查信息后重试");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "注册失败，系统错误：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
        
        return result;
    }
    
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("redirect", "/login");
        return result;
    }
}


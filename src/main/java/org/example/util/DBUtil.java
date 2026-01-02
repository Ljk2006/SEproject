package org.example.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具类
 * 负责管理JDBC连接
 */
public class DBUtil {
    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;
    
    // 加载MySQL驱动和配置
    static {
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 从配置文件读取数据库配置
            Properties props = new Properties();
            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("application.properties");
            if (is != null) {
                props.load(is);
                URL = props.getProperty("spring.datasource.url", 
                    "jdbc:mysql://localhost:3306/library?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&allowPublicKeyRetrieval=true");
                USERNAME = props.getProperty("spring.datasource.username", "root");
                PASSWORD = props.getProperty("spring.datasource.password", "");
                is.close();
            } else {
                // 如果配置文件不存在，使用默认值
                URL = "jdbc:mysql://localhost:3306/library?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&allowPublicKeyRetrieval=true";
                USERNAME = "root";
                PASSWORD = "li20060203";
            }
        } catch (Exception e) {
            System.err.println("初始化数据库配置失败: " + e.getMessage());
            // 使用默认配置
            URL = "jdbc:mysql://localhost:3306/library?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&allowPublicKeyRetrieval=true";
            USERNAME = "root";
            PASSWORD = "li20060203";
        }
    }
    
    /**
     * 获取数据库连接
     * @return Connection对象
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 关闭数据库连接
     * @param conn 连接对象
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("关闭数据库连接失败: " + e.getMessage());
            }
        }
    }
}


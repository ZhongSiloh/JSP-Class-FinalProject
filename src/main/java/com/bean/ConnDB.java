package com.bean;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据库连接工具类
 * <p>
 * 每次调用 {@link #getConnection()} 返回独立连接，调用方应使用 try-with-resources 自动关闭。
 */
public final class ConnDB {

    private static final String URL =
            "jdbc:mysql://localhost:3306/jsp_web?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "1234";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("无法加载 MySQL JDBC 驱动: " + e.getMessage());
        }
    }

    private ConnDB() {
    }

    /**
     * 获取新的数据库连接
     *
     * @return 数据库连接对象
     * @throws SQLException 连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}

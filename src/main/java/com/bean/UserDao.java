package com.bean;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    public static Connection conn=null;
    public static PreparedStatement pstmt=null;
    public static ResultSet rs=null;

    public int login(User user) throws ClassNotFoundException, SQLException {
        conn = ConnDB.getConnection();

        String sql="select * from suser where name=? and password=?";
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, user.getName());
        pstmt.setString(2, user.getPassword());

        rs = pstmt.executeQuery();
        int i=0;
        i=rs.next()?1:0;
        return i;
    }

    public int register(User user) throws ClassNotFoundException, SQLException {
        conn = ConnDB.getConnection();

        // 验证
        String checksql = "select * from suser where name=?";
        try (Connection connection = conn;
             PreparedStatement check = connection.prepareStatement(checksql)) {
            check.setString(1, user.getName());
            try (ResultSet existing = check.executeQuery()) {
                if (existing.next()) {
                    return 0;
                }
            }

            String sql = "insert into suser (name, nicename, password) values (?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(sql)) {
                insert.setString(1, user.getName());
                insert.setString(2, user.getNicename());
                insert.setString(3, user.getPassword());
                return insert.executeUpdate() > 0 ? 1 : 0;
            }
        }
    }

    public int addUser(User user) throws ClassNotFoundException, SQLException {
        String sql = "insert into suser (name, nicename, password) values (?, ?, ?)";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setString(1, user.getName());
            insert.setString(2, user.getNicename());
            insert.setString(3, user.getPassword());
            return insert.executeUpdate() > 0 ? 1 : 0;
        }
    }

    public int deleteUser(String id) throws SQLException, ClassNotFoundException {
        conn = ConnDB.getConnection();
        String sql = "delete from suser where id=?";
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, id);

        int i = 0;
        i = pstmt.executeUpdate();
        return i > 0 ? 1 : 0;
    }

    public int updateUser(User user) throws ClassNotFoundException, SQLException {
        String sql = "update suser set name=?, nicename=?, password=? where id=?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement update = connection.prepareStatement(sql)) {
            update.setString(1, user.getName());
            update.setString(2, user.getNicename());
            update.setString(3, user.getPassword());
            update.setString(4, user.getId());
            return update.executeUpdate() > 0 ? 1 : 0;
        }
    }

    public List<User> selectUser() throws ClassNotFoundException, SQLException {
        List<User> users = new ArrayList<>();
        conn = ConnDB.getConnection();
        String sql = "select * from suser";
        Statement stmt = conn.createStatement();
        rs = stmt.executeQuery(sql);

        while (rs.next()) {
            User user = new User();
            user.setId(rs.getString("id"));
            user.setName(rs.getString("name"));
            user.setNicename(rs.getString("nicename"));
            user.setPassword(rs.getString("password"));
            users.add(user);
        }
        return users;
    }
}

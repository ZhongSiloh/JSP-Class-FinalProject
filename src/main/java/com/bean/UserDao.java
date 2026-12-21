package com.bean;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    public int login(Reader reader) throws ClassNotFoundException, SQLException {
        String sql = "select 1 from readers where username=? and password=?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reader.getUsername());
            statement.setString(2, reader.getPassword());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? 1 : 0;
            }
        }
    }

    public int register(Reader reader) throws ClassNotFoundException, SQLException {
        String checkSql = "select 1 from readers where username=?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setString(1, reader.getUsername());
            try (ResultSet existing = check.executeQuery()) {
                if (existing.next()) {
                    return 0;
                }
            }

            String insertSql = "insert into readers (username, password, nickname, real_name, phone, email) "
                    + "values (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                bindReader(insert, reader);
                return insert.executeUpdate() > 0 ? 1 : 0;
            }
        }
    }

    public int addUser(Reader reader) throws ClassNotFoundException, SQLException {
        return register(reader);
    }

    public int deleteUser(String id) throws SQLException, ClassNotFoundException {
        String sql = "delete from readers where id=?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, Long.parseLong(id));
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    public int updateUser(Reader reader) throws ClassNotFoundException, SQLException {
        String sql = "update readers set username=?, password=?, nickname=?, real_name=?, phone=?, email=? where id=?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindReader(statement, reader);
            statement.setLong(7, reader.getId());
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    public List<Reader> selectUser() throws ClassNotFoundException, SQLException {
        List<Reader> readers = new ArrayList<>();
        String sql = "select id, username, password, nickname, real_name, phone, email, created_at, updated_at "
                + "from readers order by id";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Reader reader = new Reader();
                reader.setId(result.getLong("id"));
                reader.setUsername(result.getString("username"));
                reader.setPassword(result.getString("password"));
                reader.setNickname(result.getString("nickname"));
                reader.setRealName(result.getString("real_name"));
                reader.setPhone(result.getString("phone"));
                reader.setEmail(result.getString("email"));
                Timestamp createdAt = result.getTimestamp("created_at");
                reader.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
                Timestamp updatedAt = result.getTimestamp("updated_at");
                reader.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
                readers.add(reader);
            }
        }
        return readers;
    }

    private void bindReader(PreparedStatement statement, Reader reader) throws SQLException {
        statement.setString(1, reader.getUsername());
        statement.setString(2, reader.getPassword());
        statement.setString(3, reader.getNickname());
        statement.setString(4, reader.getRealName());
        statement.setString(5, reader.getPhone());
        statement.setString(6, reader.getEmail());
    }
}

package com.bean;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 读者信息数据访问对象（对应表：readers）
 */
public class UserDao {

    /**
     * 用户登录校验（兼容旧调用）
     *
     * @return 1 登录成功，0 登录失败
     */
    public int login(Reader reader) throws SQLException {
        return authenticate(reader.getUsername(), reader.getPassword()) != null ? 1 : 0;
    }

    /**
     * 根据用户名与密码校验登录，成功则返回完整读者信息（不含密码）
     */
    public Reader authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nickname, real_name, phone, email, created_at, updated_at "
                + "FROM readers WHERE username = ? AND password = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapReader(result, false) : null;
            }
        }
    }

    /**
     * 注册新读者（用户名唯一）
     *
     * @return 新插入读者的主键 ID，若用户名已存在则返回 0
     */
    public long registerAndGetId(Reader reader) throws SQLException {
        String checkSql = "SELECT 1 FROM readers WHERE username = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setString(1, reader.getUsername());
            try (ResultSet existing = check.executeQuery()) {
                if (existing.next()) {
                    return 0L;
                }
            }

            String insertSql = "INSERT INTO readers (username, password, nickname, real_name, phone, email) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insert.setString(1, reader.getUsername());
                insert.setString(2, reader.getPassword());
                insert.setString(3, reader.getNickname());
                insert.setString(4, emptyToNull(reader.getRealName()));
                insert.setString(5, emptyToNull(reader.getPhone()));
                insert.setString(6, emptyToNull(reader.getEmail()));
                int rows = insert.executeUpdate();
                if (rows == 0) {
                    return 0L;
                }
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    return keys.next() ? keys.getLong(1) : 1L;
                }
            }
        }
    }

    public int register(Reader reader) throws SQLException {
        return registerAndGetId(reader) > 0 ? 1 : 0;
    }

    public int addUser(Reader reader) throws SQLException {
        return register(reader);
    }

    /**
     * 根据 ID 删除读者（若存在借阅记录，数据库外键约束将抛出 SQLIntegrityConstraintViolationException）
     */
    public int deleteUser(long id) throws SQLException {
        String sql = "DELETE FROM readers WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    /**
     * 根据 ID 更新读者信息；若 password 为空则保留原密码
     */
    public int updateUser(Reader reader) throws SQLException {
        boolean updatePassword = reader.getPassword() != null && !reader.getPassword().isEmpty();
        String sql = updatePassword
                ? "UPDATE readers SET username = ?, password = ?, nickname = ?, real_name = ?, phone = ?, email = ? WHERE id = ?"
                : "UPDATE readers SET username = ?, nickname = ?, real_name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int idx = 1;
            statement.setString(idx++, reader.getUsername());
            if (updatePassword) {
                statement.setString(idx++, reader.getPassword());
            }
            statement.setString(idx++, reader.getNickname());
            statement.setString(idx++, emptyToNull(reader.getRealName()));
            statement.setString(idx++, emptyToNull(reader.getPhone()));
            statement.setString(idx++, emptyToNull(reader.getEmail()));
            statement.setLong(idx, reader.getId());
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    /**
     * 根据 ID 查询单个读者（不返回密码）
     */
    public Reader findById(long id) throws SQLException {
        String sql = "SELECT id, username, nickname, real_name, phone, email, created_at, updated_at "
                + "FROM readers WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapReader(result, false) : null;
            }
        }
    }

    /**
     * 分页查询读者信息，支持按用户名、昵称、真实姓名、联系电话或邮箱模糊搜索
     */
    public PageResult<Reader> selectPage(String keyword, int page, int pageSize) throws SQLException {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();
        String where = hasKeyword
                ? " WHERE username LIKE ? OR nickname LIKE ? OR real_name LIKE ? OR phone LIKE ? OR email LIKE ?"
                : "";

        try (Connection connection = ConnDB.getConnection()) {
            long total;
            String countSql = "SELECT COUNT(*) FROM readers" + where;
            try (PreparedStatement countStmt = connection.prepareStatement(countSql)) {
                if (hasKeyword) {
                    bindKeyword(countStmt, trimmed);
                }
                try (ResultSet rs = countStmt.executeQuery()) {
                    total = rs.next() ? rs.getLong(1) : 0L;
                }
            }

            int safePageSize = pageSize > 0 ? pageSize : 10;
            int totalPages = total == 0 ? 1 : (int) ((total + safePageSize - 1) / safePageSize);
            int safePage = Math.min(Math.max(1, page), totalPages);
            int offset = (safePage - 1) * safePageSize;

            List<Reader> readers = new ArrayList<>();
            if (total > 0) {
                String dataSql = "SELECT id, username, nickname, real_name, phone, email, created_at, updated_at "
                        + "FROM readers" + where + " ORDER BY id ASC LIMIT ?, ?";
                try (PreparedStatement dataStmt = connection.prepareStatement(dataSql)) {
                    int idx = 1;
                    if (hasKeyword) {
                        idx = bindKeyword(dataStmt, trimmed);
                    }
                    dataStmt.setInt(idx++, offset);
                    dataStmt.setInt(idx, safePageSize);
                    try (ResultSet rs = dataStmt.executeQuery()) {
                        while (rs.next()) {
                            readers.add(mapReader(rs, false));
                        }
                    }
                }
            }
            return new PageResult<>(readers, total, safePage, safePageSize);
        }
    }

    /** 查询全部读者（不分页，不含密码） */
    public List<Reader> selectUser() throws SQLException {
        List<Reader> readers = new ArrayList<>();
        String sql = "SELECT id, username, nickname, real_name, phone, email, created_at, updated_at "
                + "FROM readers ORDER BY id ASC";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                readers.add(mapReader(result, false));
            }
        }
        return readers;
    }

    /** 检查用户名是否已被其他读者占用 */
    public boolean existsUsername(String username, Long excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT 1 FROM readers WHERE username = ?"
                : "SELECT 1 FROM readers WHERE username = ? AND id <> ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            if (excludeId != null) {
                statement.setLong(2, excludeId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int bindKeyword(PreparedStatement stmt, String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        for (int i = 1; i <= 5; i++) {
            stmt.setString(i, like);
        }
        return 6;
    }

    private Reader mapReader(ResultSet result, boolean includePassword) throws SQLException {
        Reader reader = new Reader();
        reader.setId(result.getLong("id"));
        reader.setUsername(result.getString("username"));
        if (includePassword) {
            reader.setPassword(result.getString("password"));
        }
        reader.setNickname(result.getString("nickname"));
        reader.setRealName(result.getString("real_name"));
        reader.setPhone(result.getString("phone"));
        reader.setEmail(result.getString("email"));
        Timestamp createdAt = result.getTimestamp("created_at");
        reader.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = result.getTimestamp("updated_at");
        reader.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return reader;
    }

    private String emptyToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

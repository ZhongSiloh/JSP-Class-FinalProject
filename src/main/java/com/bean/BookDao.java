package com.bean;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书信息数据访问对象（对应表：books）
 */
public class BookDao {

    /**
     * 新增图书记录
     */
    public int addBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (isbn, title, author, publisher, publish_date, category, total_copies, available_copies) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindBook(statement, book);
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    /**
     * 根据 ID 删除图书（若存在借阅记录，数据库外键约束将抛出 SQLIntegrityConstraintViolationException）
     */
    public int deleteBook(Long id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    /**
     * 更新图书信息
     */
    public int updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, publisher = ?, publish_date = ?, "
                + "category = ?, total_copies = ?, available_copies = ? WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindBook(statement, book);
            statement.setLong(9, book.getId());
            return statement.executeUpdate() > 0 ? 1 : 0;
        }
    }

    /**
     * 根据 ID 查询单本图书
     */
    public Book findById(long id) throws SQLException {
        String sql = "SELECT id, isbn, title, author, publisher, publish_date, category, "
                + "total_copies, available_copies, created_at, updated_at FROM books WHERE id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapBook(result) : null;
            }
        }
    }

    /**
     * 分页查询图书信息
     *
     * @param keyword       搜索关键词（匹配书名、ISBN、作者、出版社、分类）
     * @param onlyAvailable 为 true 时仅查询可借册数大于 0 的图书（用于新增借阅弹窗）
     * @param page          当前页码（从 1 开始）
     * @param pageSize      每页条数
     */
    public PageResult<Book> selectPage(String keyword, boolean onlyAvailable, int page, int pageSize)
            throws SQLException {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();

        StringBuilder where = new StringBuilder();
        if (onlyAvailable || hasKeyword) {
            where.append(" WHERE ");
            if (onlyAvailable) {
                where.append("available_copies > 0");
                if (hasKeyword) {
                    where.append(" AND ");
                }
            }
            if (hasKeyword) {
                where.append("(title LIKE ? OR isbn LIKE ? OR author LIKE ? OR publisher LIKE ? OR category LIKE ?)");
            }
        }

        try (Connection connection = ConnDB.getConnection()) {
            long total;
            String countSql = "SELECT COUNT(*) FROM books" + where;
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

            List<Book> books = new ArrayList<>();
            if (total > 0) {
                String dataSql = "SELECT id, isbn, title, author, publisher, publish_date, category, "
                        + "total_copies, available_copies, created_at, updated_at FROM books"
                        + where + " ORDER BY id ASC LIMIT ?, ?";
                try (PreparedStatement dataStmt = connection.prepareStatement(dataSql)) {
                    int idx = 1;
                    if (hasKeyword) {
                        idx = bindKeyword(dataStmt, trimmed);
                    }
                    dataStmt.setInt(idx++, offset);
                    dataStmt.setInt(idx, safePageSize);
                    try (ResultSet rs = dataStmt.executeQuery()) {
                        while (rs.next()) {
                            books.add(mapBook(rs));
                        }
                    }
                }
            }
            return new PageResult<>(books, total, safePage, safePageSize);
        }
    }

    /** 按书名模糊查询（不分页，兼容旧调用） */
    public List<Book> selectBooks(String title) throws SQLException {
        return selectPage(title, false, 1, 1000).getRecords();
    }

    private void bindBook(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, emptyToNull(book.getIsbn()));
        statement.setString(2, book.getTitle());
        statement.setString(3, book.getAuthor());
        statement.setString(4, emptyToNull(book.getPublisher()));
        statement.setDate(5, book.getPublishDate() == null ? null : Date.valueOf(book.getPublishDate()));
        statement.setString(6, emptyToNull(book.getCategory()));
        statement.setInt(7, book.getTotalCopies() == null ? 1 : book.getTotalCopies());
        statement.setInt(8, book.getAvailableCopies() == null ? 1 : book.getAvailableCopies());
    }

    private int bindKeyword(PreparedStatement stmt, String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        for (int i = 1; i <= 5; i++) {
            stmt.setString(i, like);
        }
        return 6;
    }

    private Book mapBook(ResultSet result) throws SQLException {
        Book book = new Book();
        book.setId(result.getLong("id"));
        book.setIsbn(result.getString("isbn"));
        book.setTitle(result.getString("title"));
        book.setAuthor(result.getString("author"));
        book.setPublisher(result.getString("publisher"));
        Date publishDate = result.getDate("publish_date");
        book.setPublishDate(publishDate == null ? null : publishDate.toLocalDate());
        book.setCategory(result.getString("category"));
        int totalCopies = result.getInt("total_copies");
        book.setTotalCopies(result.wasNull() ? null : totalCopies);
        int availableCopies = result.getInt("available_copies");
        book.setAvailableCopies(result.wasNull() ? null : availableCopies);
        Timestamp createdAt = result.getTimestamp("created_at");
        book.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = result.getTimestamp("updated_at");
        book.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return book;
    }

    private String emptyToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

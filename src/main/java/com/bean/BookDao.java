package com.bean;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BookDao {
    public static Connection conn = null;
    public static PreparedStatement pstmt = null;
    public static ResultSet rs = null;

    public int addBook(Book book) throws ClassNotFoundException, SQLException {
        String sql = "insert into books (isbn, title, author, publisher, publish_date, category, total_copies, available_copies) "
                + "values (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getPublisher());
            statement.setDate(5, book.getPublishDate() == null ? null : java.sql.Date.valueOf(book.getPublishDate()));
            statement.setString(6, book.getCategory());
            statement.setObject(7, book.getTotalCopies());
            statement.setObject(8, book.getAvailableCopies());
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public int deleteBook(Long id) throws ClassNotFoundException, SQLException {
        String sql = "delete from books where id=?";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public int updateBook(Book book) throws ClassNotFoundException, SQLException {
        String sql = "update books set isbn=?, title=?, author=?, publisher=?, publish_date=?, category=?, "
                + "total_copies=?, available_copies=? where id=?";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getPublisher());
            statement.setDate(5, book.getPublishDate() == null ? null : java.sql.Date.valueOf(book.getPublishDate()));
            statement.setString(6, book.getCategory());
            statement.setObject(7, book.getTotalCopies());
            statement.setObject(8, book.getAvailableCopies());
            statement.setLong(9, book.getId());
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public List<Book> selectBooks(String title) throws ClassNotFoundException, SQLException {
        List<Book> books = new ArrayList<>();
        boolean hasTitle = title != null && !title.isEmpty();
        String sql = "select * from books" + (hasTitle ? " where title like ?" : "") + " order by id";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            if (hasTitle) {
                statement.setString(1, "%" + title + "%");
            }
            try (ResultSet result = rs = statement.executeQuery()) {
                while (result.next()) {
                    Book book = new Book();
                    book.setId(result.getLong("id"));
                    book.setIsbn(result.getString("isbn"));
                    book.setTitle(result.getString("title"));
                    book.setAuthor(result.getString("author"));
                    book.setPublisher(result.getString("publisher"));
                    java.sql.Date publishDate = result.getDate("publish_date");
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
                    books.add(book);
                }
            }
        }
        return books;
    }
}

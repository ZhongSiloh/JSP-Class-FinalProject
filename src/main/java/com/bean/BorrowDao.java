package com.bean;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 借阅记录数据访问对象（对应表：borrows）
 * <p>
 * 借书、还书、状态修改及删除借阅记录均在同一 JDBC 事务内完成，确保 borrows 与 books.available_copies 一致。
 */
public class BorrowDao {

    /**
     * 分页查询借阅记录（联表查询读者与图书信息）
     *
     * @param readerId 指定读者 ID（为 null 时查询全部读者）
     * @param keyword  关键词（匹配书名、ISBN、作者、读者用户名或昵称）
     * @param status   借阅状态筛选（BORROWED / RETURNED，可为 null 或空）
     * @param page     当前页码（从 1 开始）
     * @param pageSize 每页条数
     */
    public PageResult<Borrow> selectPage(Long readerId, String keyword, String status, int page, int pageSize)
            throws SQLException {
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        String trimmedStatus = status == null ? "" : status.trim().toUpperCase();
        boolean hasKeyword = !trimmedKeyword.isEmpty();
        boolean hasStatus = "BORROWED".equals(trimmedStatus) || "RETURNED".equals(trimmedStatus);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (readerId != null) {
            where.append(" AND br.reader_id = ?");
        }
        if (hasStatus) {
            where.append(" AND br.status = ?");
        }
        if (hasKeyword) {
            where.append(" AND (b.title LIKE ? OR b.isbn LIKE ? OR b.author LIKE ? "
                    + "OR r.username LIKE ? OR r.nickname LIKE ?)");
        }

        String joinFrom = " FROM borrows br "
                + "INNER JOIN readers r ON br.reader_id = r.id "
                + "INNER JOIN books b ON br.book_id = b.id";

        try (Connection connection = ConnDB.getConnection()) {
            long total;
            String countSql = "SELECT COUNT(*)" + joinFrom + where;
            try (PreparedStatement countStmt = connection.prepareStatement(countSql)) {
                bindFilterParams(countStmt, readerId, hasStatus ? trimmedStatus : null, hasKeyword ? trimmedKeyword : null);
                try (ResultSet rs = countStmt.executeQuery()) {
                    total = rs.next() ? rs.getLong(1) : 0L;
                }
            }

            int safePageSize = pageSize > 0 ? pageSize : 10;
            int totalPages = total == 0 ? 1 : (int) ((total + safePageSize - 1) / safePageSize);
            int safePage = Math.min(Math.max(1, page), totalPages);
            int offset = (safePage - 1) * safePageSize;

            List<Borrow> records = new ArrayList<>();
            if (total > 0) {
                String dataSql = "SELECT br.id, br.reader_id, br.book_id, br.borrow_time, br.due_time, "
                        + "br.return_time, br.status, "
                        + "r.username AS reader_username, r.nickname AS reader_nickname, "
                        + "b.title AS book_title, b.isbn AS book_isbn, b.author AS book_author"
                        + joinFrom + where + " ORDER BY br.id DESC LIMIT ?, ?";
                try (PreparedStatement dataStmt = connection.prepareStatement(dataSql)) {
                    int idx = bindFilterParams(dataStmt, readerId, hasStatus ? trimmedStatus : null,
                            hasKeyword ? trimmedKeyword : null);
                    dataStmt.setInt(idx++, offset);
                    dataStmt.setInt(idx, safePageSize);
                    try (ResultSet rs = dataStmt.executeQuery()) {
                        while (rs.next()) {
                            records.add(mapBorrow(rs));
                        }
                    }
                }
            }
            return new PageResult<>(records, total, safePage, safePageSize);
        }
    }

    /** 根据 ID 查询单条借阅记录（含关联字段） */
    public Borrow findById(long id) throws SQLException {
        String sql = "SELECT br.id, br.reader_id, br.book_id, br.borrow_time, br.due_time, "
                + "br.return_time, br.status, "
                + "r.username AS reader_username, r.nickname AS reader_nickname, "
                + "b.title AS book_title, b.isbn AS book_isbn, b.author AS book_author "
                + "FROM borrows br "
                + "INNER JOIN readers r ON br.reader_id = r.id "
                + "INNER JOIN books b ON br.book_id = b.id "
                + "WHERE br.id = ?";
        try (Connection connection = ConnDB.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapBorrow(rs) : null;
            }
        }
    }

    /**
     * 批量借阅图书（购物车式选书，单事务原子执行）
     *
     * @param readerId 读者 ID
     * @param bookIds  选中的图书 ID 列表
     * @param dueTime  应还时间（可为 null，默认 30 天后）
     * @return 成功借阅的册数
     */
    public int borrowBooks(long readerId, List<Long> bookIds, LocalDateTime dueTime) throws SQLException {
        if (bookIds == null || bookIds.isEmpty()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime effectiveDue = dueTime == null ? now.plusDays(30) : dueTime;
        if (effectiveDue.isBefore(now)) {
            throw new IllegalArgumentException("应还时间不能早于当前借阅时间。");
        }

        String decSql = "UPDATE books SET available_copies = available_copies - 1 "
                + "WHERE id = ? AND available_copies > 0";
        String insertSql = "INSERT INTO borrows (reader_id, book_id, borrow_time, due_time, return_time, status) "
                + "VALUES (?, ?, ?, ?, NULL, 'BORROWED')";
        String titleSql = "SELECT title FROM books WHERE id = ?";

        Connection conn = ConnDB.getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement decStmt = conn.prepareStatement(decSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement titleStmt = conn.prepareStatement(titleSql)) {
                int count = 0;
                for (Long bookId : bookIds) {
                    if (bookId == null) {
                        continue;
                    }
                    decStmt.setLong(1, bookId);
                    int updated = decStmt.executeUpdate();
                    if (updated == 0) {
                        String title = "编号 " + bookId;
                        titleStmt.setLong(1, bookId);
                        try (ResultSet rs = titleStmt.executeQuery()) {
                            if (rs.next()) {
                                title = "《" + rs.getString("title") + "》";
                            }
                        }
                        throw new IllegalStateException("图书 " + title + " 当前库存不足或不存在，借阅已取消。");
                    }
                    insertStmt.setLong(1, readerId);
                    insertStmt.setLong(2, bookId);
                    insertStmt.setTimestamp(3, Timestamp.valueOf(now));
                    insertStmt.setTimestamp(4, Timestamp.valueOf(effectiveDue));
                    insertStmt.executeUpdate();
                    count++;
                }
                conn.commit();
                return count;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } finally {
            conn.setAutoCommit(oldAutoCommit);
            conn.close();
        }
    }

    /**
     * 快捷还书操作（事务内更新归还时间、状态并恢复图书可借数量）
     *
     * @return 1 成功，0 记录不存在或已归还
     */
    public int returnBook(long borrowId) throws SQLException {
        String lockSql = "SELECT book_id, borrow_time, status FROM borrows WHERE id = ? FOR UPDATE";
        String updateBorrowSql = "UPDATE borrows SET status = 'RETURNED', return_time = ? WHERE id = ?";
        String incBookSql = "UPDATE books SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";

        Connection conn = ConnDB.getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setLong(1, borrowId);
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return 0;
                    }
                    String status = rs.getString("status");
                    if ("RETURNED".equalsIgnoreCase(status)) {
                        conn.rollback();
                        return 0;
                    }
                    long bookId = rs.getLong("book_id");
                    LocalDateTime borrowTime = rs.getTimestamp("borrow_time").toLocalDateTime();
                    LocalDateTime returnTime = LocalDateTime.now().withNano(0);
                    if (returnTime.isBefore(borrowTime)) {
                        returnTime = borrowTime;
                    }
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateBorrowSql);
                         PreparedStatement incStmt = conn.prepareStatement(incBookSql)) {
                        updateStmt.setTimestamp(1, Timestamp.valueOf(returnTime));
                        updateStmt.setLong(2, borrowId);
                        updateStmt.executeUpdate();

                        incStmt.setLong(1, bookId);
                        incStmt.executeUpdate();
                    }
                }
            }
            conn.commit();
            return 1;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
            conn.close();
        }
    }

    /**
     * 编辑借阅记录（支持修改应还时间、归还时间和借阅状态，并保持图书可借库存一致）
     */
    public int updateBorrow(long borrowId, LocalDateTime dueTime, LocalDateTime returnTime, BorrowStatus newStatus)
            throws SQLException {
        if (newStatus == null) {
            throw new IllegalArgumentException("借阅状态不能为空。");
        }
        String lockSql = "SELECT book_id, borrow_time, status FROM borrows WHERE id = ? FOR UPDATE";
        String updateSql = "UPDATE borrows SET due_time = ?, return_time = ?, status = ? WHERE id = ?";
        String incSql = "UPDATE books SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";
        String decSql = "UPDATE books SET available_copies = available_copies - 1 "
                + "WHERE id = ? AND available_copies > 0";

        Connection conn = ConnDB.getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setLong(1, borrowId);
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return 0;
                    }
                    long bookId = rs.getLong("book_id");
                    LocalDateTime borrowTime = rs.getTimestamp("borrow_time").toLocalDateTime();
                    BorrowStatus oldStatus = BorrowStatus.fromString(rs.getString("status"));

                    if (dueTime != null && dueTime.isBefore(borrowTime)) {
                        throw new IllegalArgumentException("应还时间不能早于借阅时间。");
                    }

                    LocalDateTime effectiveReturn;
                    if (newStatus == BorrowStatus.RETURNED) {
                        effectiveReturn = returnTime == null ? LocalDateTime.now().withNano(0) : returnTime;
                        if (effectiveReturn.isBefore(borrowTime)) {
                            throw new IllegalArgumentException("归还时间不能早于借阅时间。");
                        }
                    } else {
                        effectiveReturn = null;
                    }

                    // 若状态发生切换，同步调整图书可借册数
                    if (oldStatus == BorrowStatus.BORROWED && newStatus == BorrowStatus.RETURNED) {
                        try (PreparedStatement incStmt = conn.prepareStatement(incSql)) {
                            incStmt.setLong(1, bookId);
                            incStmt.executeUpdate();
                        }
                    } else if (oldStatus == BorrowStatus.RETURNED && newStatus == BorrowStatus.BORROWED) {
                        try (PreparedStatement decStmt = conn.prepareStatement(decSql)) {
                            decStmt.setLong(1, bookId);
                            if (decStmt.executeUpdate() == 0) {
                                throw new IllegalStateException("该图书当前无可借库存，无法恢复为“借阅中”状态。");
                            }
                        }
                    }

                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setTimestamp(1, dueTime == null ? null : Timestamp.valueOf(dueTime));
                        updateStmt.setTimestamp(2, effectiveReturn == null ? null : Timestamp.valueOf(effectiveReturn));
                        updateStmt.setString(3, newStatus.name());
                        updateStmt.setLong(4, borrowId);
                        updateStmt.executeUpdate();
                    }
                }
            }
            conn.commit();
            return 1;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
            conn.close();
        }
    }

    /**
     * 删除借阅记录（若记录仍为借阅中，自动恢复图书可借册数）
     */
    public int deleteBorrow(long borrowId) throws SQLException {
        String lockSql = "SELECT book_id, status FROM borrows WHERE id = ? FOR UPDATE";
        String deleteSql = "DELETE FROM borrows WHERE id = ?";
        String incSql = "UPDATE books SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";

        Connection conn = ConnDB.getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setLong(1, borrowId);
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return 0;
                    }
                    long bookId = rs.getLong("book_id");
                    String status = rs.getString("status");
                    try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                        deleteStmt.setLong(1, borrowId);
                        deleteStmt.executeUpdate();
                    }
                    if ("BORROWED".equalsIgnoreCase(status)) {
                        try (PreparedStatement incStmt = conn.prepareStatement(incSql)) {
                            incStmt.setLong(1, bookId);
                            incStmt.executeUpdate();
                        }
                    }
                }
            }
            conn.commit();
            return 1;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
            conn.close();
        }
    }

    /**
     * 汇总数据报表 KPI 指标与 ECharts 图表数据
     */
    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = ConnDB.getConnection()) {
            // 1. 读者总数
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM readers");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.setReaderCount(rs.getLong(1));
                }
            }

            // 2. 图书统计
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT COUNT(*), COALESCE(SUM(total_copies), 0), COALESCE(SUM(available_copies), 0) FROM books");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.setBookTitleCount(rs.getLong(1));
                    stats.setTotalCopies(rs.getLong(2));
                    stats.setAvailableCopies(rs.getLong(3));
                }
            }

            // 3. 借阅状态统计
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT status, COUNT(*) FROM borrows GROUP BY status");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    long count = rs.getLong(2);
                    if ("BORROWED".equalsIgnoreCase(status)) {
                        stats.setActiveBorrowCount(count);
                    } else if ("RETURNED".equalsIgnoreCase(status)) {
                        stats.setReturnedBorrowCount(count);
                    }
                }
            }

            // 4. 图书分类馆藏统计
            String catSql = "SELECT COALESCE(NULLIF(TRIM(category), ''), '未分类') AS cat, "
                    + "COALESCE(SUM(total_copies), 0) AS total_c, "
                    + "COALESCE(SUM(available_copies), 0) AS avail_c "
                    + "FROM books GROUP BY cat ORDER BY total_c DESC LIMIT 8";
            try (PreparedStatement stmt = conn.prepareStatement(catSql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stats.getCategoryStats().add(new DashboardStats.CategoryStat(
                            rs.getString("cat"),
                            rs.getLong("total_c"),
                            rs.getLong("avail_c")
                    ));
                }
            }

            // 5. 近 7 天借阅 / 归还趋势
            DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MM-dd");
            LocalDate today = LocalDate.now();
            Map<LocalDate, Long> borrowByDay = new LinkedHashMap<>();
            Map<LocalDate, Long> returnByDay = new LinkedHashMap<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                borrowByDay.put(d, 0L);
                returnByDay.put(d, 0L);
            }
            LocalDate startDate = today.minusDays(6);

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT DATE(borrow_time) AS d, COUNT(*) FROM borrows WHERE borrow_time >= ? GROUP BY DATE(borrow_time)")) {
                stmt.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        LocalDate d = rs.getDate(1).toLocalDate();
                        if (borrowByDay.containsKey(d)) {
                            borrowByDay.put(d, rs.getLong(2));
                        }
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT DATE(return_time) AS d, COUNT(*) FROM borrows "
                            + "WHERE return_time IS NOT NULL AND return_time >= ? GROUP BY DATE(return_time)")) {
                stmt.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        LocalDate d = rs.getDate(1).toLocalDate();
                        if (returnByDay.containsKey(d)) {
                            returnByDay.put(d, rs.getLong(2));
                        }
                    }
                }
            }

            for (LocalDate d : borrowByDay.keySet()) {
                stats.getTrendDates().add(d.format(labelFmt));
                stats.getTrendBorrows().add(borrowByDay.get(d));
                stats.getTrendReturns().add(returnByDay.get(d));
            }

            // 6. 热门借阅图书 TOP 5
            String topSql = "SELECT b.title, COUNT(*) AS cnt FROM borrows br "
                    + "INNER JOIN books b ON br.book_id = b.id "
                    + "GROUP BY br.book_id, b.title ORDER BY cnt DESC, b.title ASC LIMIT 5";
            try (PreparedStatement stmt = conn.prepareStatement(topSql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stats.getTopBooks().add(new DashboardStats.NameValue(
                            rs.getString("title"),
                            rs.getLong("cnt")
                    ));
                }
            }
        }
        return stats;
    }

    private int bindFilterParams(PreparedStatement stmt, Long readerId, String status, String keyword)
            throws SQLException {
        int idx = 1;
        if (readerId != null) {
            stmt.setLong(idx++, readerId);
        }
        if (status != null) {
            stmt.setString(idx++, status);
        }
        if (keyword != null) {
            String like = "%" + keyword + "%";
            for (int i = 0; i < 5; i++) {
                stmt.setString(idx++, like);
            }
        }
        return idx;
    }

    private Borrow mapBorrow(ResultSet rs) throws SQLException {
        Borrow borrow = new Borrow();
        borrow.setId(rs.getLong("id"));
        borrow.setReaderId(rs.getLong("reader_id"));
        borrow.setBookId(rs.getLong("book_id"));
        Timestamp bt = rs.getTimestamp("borrow_time");
        borrow.setBorrowTime(bt == null ? null : bt.toLocalDateTime());
        Timestamp dt = rs.getTimestamp("due_time");
        borrow.setDueTime(dt == null ? null : dt.toLocalDateTime());
        Timestamp rt = rs.getTimestamp("return_time");
        borrow.setReturnTime(rt == null ? null : rt.toLocalDateTime());
        borrow.setStatus(BorrowStatus.fromString(rs.getString("status")));
        borrow.setReaderUsername(rs.getString("reader_username"));
        borrow.setReaderNickname(rs.getString("reader_nickname"));
        borrow.setBookTitle(rs.getString("book_title"));
        borrow.setBookIsbn(rs.getString("book_isbn"));
        borrow.setBookAuthor(rs.getString("book_author"));
        return borrow;
    }
}

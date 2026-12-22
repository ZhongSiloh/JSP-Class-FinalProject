package com.bean;

import java.util.List;

/**
 * 轻量级 JSON 序列化工具（避免引入额外第三方 JSON 依赖）
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    /** 转义 JSON 字符串值并加双引号 */
    public static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 2);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    /** 序列化字符串列表 */
    public static String stringArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(quote(items.get(i)));
        }
        return sb.append(']').toString();
    }

    /** 序列化数字列表 */
    public static String numberArray(List<? extends Number> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            Number n = items.get(i);
            sb.append(n == null ? "null" : n.toString());
        }
        return sb.append(']').toString();
    }

    /** 序列化 Reader 对象（不包含密码） */
    public static String toJson(Reader r) {
        if (r == null) {
            return "null";
        }
        return "{"
                + "\"id\":" + r.getId()
                + ",\"username\":" + quote(r.getUsername())
                + ",\"nickname\":" + quote(r.getNickname())
                + ",\"realName\":" + quote(r.getRealName())
                + ",\"phone\":" + quote(r.getPhone())
                + ",\"email\":" + quote(r.getEmail())
                + "}";
    }

    /** 序列化 Book 对象 */
    public static String toJson(Book b) {
        if (b == null) {
            return "null";
        }
        return "{"
                + "\"id\":" + b.getId()
                + ",\"isbn\":" + quote(b.getIsbn())
                + ",\"title\":" + quote(b.getTitle())
                + ",\"author\":" + quote(b.getAuthor())
                + ",\"publisher\":" + quote(b.getPublisher())
                + ",\"publishDate\":" + quote(b.getPublishDate() == null ? null : b.getPublishDate().toString())
                + ",\"category\":" + quote(b.getCategory())
                + ",\"totalCopies\":" + b.getTotalCopies()
                + ",\"availableCopies\":" + b.getAvailableCopies()
                + "}";
    }

    /** 序列化 Borrow 对象 */
    public static String toJson(Borrow b) {
        if (b == null) {
            return "null";
        }
        return "{"
                + "\"id\":" + b.getId()
                + ",\"readerId\":" + b.getReaderId()
                + ",\"readerUsername\":" + quote(b.getReaderUsername())
                + ",\"readerNickname\":" + quote(b.getReaderNickname())
                + ",\"bookId\":" + b.getBookId()
                + ",\"bookTitle\":" + quote(b.getBookTitle())
                + ",\"bookIsbn\":" + quote(b.getBookIsbn())
                + ",\"borrowTime\":" + quote(b.getBorrowTimeText())
                + ",\"dueTime\":" + quote(b.getDueTimeText())
                + ",\"dueTimeInput\":" + quote(b.getDueTimeInput())
                + ",\"returnTime\":" + quote(b.getReturnTimeText())
                + ",\"returnTimeInput\":" + quote(b.getReturnTimeInput())
                + ",\"status\":" + quote(b.getStatus() == null ? null : b.getStatus().name())
                + ",\"statusLabel\":" + quote(b.getStatusLabel())
                + "}";
    }

    /** 序列化图书分页 JSON（用于借阅弹窗） */
    public static String bookPageToJson(PageResult<Book> page) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"code\":0,\"msg\":\"\",\"count\":").append(page.getTotal())
                .append(",\"page\":").append(page.getPage())
                .append(",\"pageSize\":").append(page.getPageSize())
                .append(",\"totalPages\":").append(page.getTotalPages())
                .append(",\"data\":[");
        List<Book> records = page.getRecords();
        for (int i = 0; i < records.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(records.get(i)));
        }
        sb.append("]}");
        return sb.toString();
    }

    /** 序列化数据报表统计 JSON（供 ECharts 使用） */
    public static String statsToJson(DashboardStats stats) {
        StringBuilder catNames = new StringBuilder("[");
        StringBuilder catTotals = new StringBuilder("[");
        StringBuilder catAvail = new StringBuilder("[");
        List<DashboardStats.CategoryStat> cats = stats.getCategoryStats();
        for (int i = 0; i < cats.size(); i++) {
            if (i > 0) {
                catNames.append(',');
                catTotals.append(',');
                catAvail.append(',');
            }
            catNames.append(quote(cats.get(i).getCategory()));
            catTotals.append(cats.get(i).getTotalCopies());
            catAvail.append(cats.get(i).getAvailableCopies());
        }
        catNames.append(']');
        catTotals.append(']');
        catAvail.append(']');

        StringBuilder topNames = new StringBuilder("[");
        StringBuilder topVals = new StringBuilder("[");
        List<DashboardStats.NameValue> tops = stats.getTopBooks();
        for (int i = 0; i < tops.size(); i++) {
            if (i > 0) {
                topNames.append(',');
                topVals.append(',');
            }
            topNames.append(quote(tops.get(i).getName()));
            topVals.append(tops.get(i).getValue());
        }
        topNames.append(']');
        topVals.append(']');

        return "{"
                + "\"readerCount\":" + stats.getReaderCount()
                + ",\"bookTitleCount\":" + stats.getBookTitleCount()
                + ",\"totalCopies\":" + stats.getTotalCopies()
                + ",\"availableCopies\":" + stats.getAvailableCopies()
                + ",\"activeBorrowCount\":" + stats.getActiveBorrowCount()
                + ",\"returnedBorrowCount\":" + stats.getReturnedBorrowCount()
                + ",\"categories\":" + catNames
                + ",\"categoryTotals\":" + catTotals
                + ",\"categoryAvailable\":" + catAvail
                + ",\"trendDates\":" + stringArray(stats.getTrendDates())
                + ",\"trendBorrows\":" + numberArray(stats.getTrendBorrows())
                + ",\"trendReturns\":" + numberArray(stats.getTrendReturns())
                + ",\"topBookNames\":" + topNames
                + ",\"topBookCounts\":" + topVals
                + "}";
    }
}

package com.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据报表统计与 ECharts 图表数据封装类
 */
public class DashboardStats {

    /** 读者总数 */
    private long readerCount;
    /** 馆藏书目数（books 表记录数） */
    private long bookTitleCount;
    /** 馆藏图书总册数 */
    private long totalCopies;
    /** 当前可借总册数 */
    private long availableCopies;
    /** 当前借阅中记录数 */
    private long activeBorrowCount;
    /** 已归还记录数 */
    private long returnedBorrowCount;

    /** 分类统计：名称、总册数、可借册数 */
    private List<CategoryStat> categoryStats = new ArrayList<>();
    /** 近 7 天趋势：日期标签、借出数、归还数 */
    private List<String> trendDates = new ArrayList<>();
    private List<Long> trendBorrows = new ArrayList<>();
    private List<Long> trendReturns = new ArrayList<>();
    /** 热门借阅图书 Top 5 */
    private List<NameValue> topBooks = new ArrayList<>();

    public long getReaderCount() {
        return readerCount;
    }

    public void setReaderCount(long readerCount) {
        this.readerCount = readerCount;
    }

    public long getBookTitleCount() {
        return bookTitleCount;
    }

    public void setBookTitleCount(long bookTitleCount) {
        this.bookTitleCount = bookTitleCount;
    }

    public long getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(long totalCopies) {
        this.totalCopies = totalCopies;
    }

    public long getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(long availableCopies) {
        this.availableCopies = availableCopies;
    }

    public long getActiveBorrowCount() {
        return activeBorrowCount;
    }

    public void setActiveBorrowCount(long activeBorrowCount) {
        this.activeBorrowCount = activeBorrowCount;
    }

    public long getReturnedBorrowCount() {
        return returnedBorrowCount;
    }

    public void setReturnedBorrowCount(long returnedBorrowCount) {
        this.returnedBorrowCount = returnedBorrowCount;
    }

    public List<CategoryStat> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(List<CategoryStat> categoryStats) {
        this.categoryStats = categoryStats;
    }

    public List<String> getTrendDates() {
        return trendDates;
    }

    public void setTrendDates(List<String> trendDates) {
        this.trendDates = trendDates;
    }

    public List<Long> getTrendBorrows() {
        return trendBorrows;
    }

    public void setTrendBorrows(List<Long> trendBorrows) {
        this.trendBorrows = trendBorrows;
    }

    public List<Long> getTrendReturns() {
        return trendReturns;
    }

    public void setTrendReturns(List<Long> trendReturns) {
        this.trendReturns = trendReturns;
    }

    public List<NameValue> getTopBooks() {
        return topBooks;
    }

    public void setTopBooks(List<NameValue> topBooks) {
        this.topBooks = topBooks;
    }

    /** 图书分类统计项 */
    public static class CategoryStat {
        private final String category;
        private final long totalCopies;
        private final long availableCopies;

        public CategoryStat(String category, long totalCopies, long availableCopies) {
            this.category = category;
            this.totalCopies = totalCopies;
            this.availableCopies = availableCopies;
        }

        public String getCategory() {
            return category;
        }

        public long getTotalCopies() {
            return totalCopies;
        }

        public long getAvailableCopies() {
            return availableCopies;
        }
    }

    /** 通用名称-数值对 */
    public static class NameValue {
        private final String name;
        private final long value;

        public NameValue(String name, long value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public long getValue() {
            return value;
        }
    }
}

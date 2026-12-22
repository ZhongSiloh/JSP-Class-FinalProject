package com.bean;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果封装类
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    /** 当前页数据 */
    private final List<T> records;
    /** 总记录数 */
    private final long total;
    /** 当前页码（从 1 开始） */
    private final int page;
    /** 每页条数 */
    private final int pageSize;

    public PageResult(List<T> records, long total, int page, int pageSize) {
        this.records = records == null ? Collections.emptyList() : records;
        this.total = Math.max(0, total);
        this.pageSize = pageSize > 0 ? pageSize : 10;
        int totalPages = getTotalPages();
        this.page = totalPages == 0 ? 1 : Math.min(Math.max(1, page), totalPages);
    }

    public List<T> getRecords() {
        return records;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPages() {
        if (total == 0) {
            return 0;
        }
        return (int) ((total + pageSize - 1) / pageSize);
    }
}

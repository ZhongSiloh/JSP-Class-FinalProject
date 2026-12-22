package com.bean;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 借阅记录（JavaBean）
 * 对应表：borrows，并附带关联展示字段（读者名、书名等）。
 */
public class Borrow {

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /** 借阅编号 */
    private Long id;
    /** 读者编号 */
    private Long readerId;
    /** 图书编号 */
    private Long bookId;
    /** 借阅时间 */
    private LocalDateTime borrowTime;
    /** 应还时间 */
    private LocalDateTime dueTime;
    /** 实际归还时间 */
    private LocalDateTime returnTime;
    /** 借阅状态 */
    private BorrowStatus status;

    // ========== 关联查询展示字段 ==========
    /** 读者用户名 */
    private String readerUsername;
    /** 读者昵称 */
    private String readerNickname;
    /** 图书名称 */
    private String bookTitle;
    /** 图书 ISBN */
    private String bookIsbn;
    /** 图书作者 */
    private String bookAuthor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReaderId() {
        return readerId;
    }

    public void setReaderId(Long readerId) {
        this.readerId = readerId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDateTime dueTime) {
        this.dueTime = dueTime;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowStatus status) {
        this.status = status;
    }

    public String getReaderUsername() {
        return readerUsername;
    }

    public void setReaderUsername(String readerUsername) {
        this.readerUsername = readerUsername;
    }

    public String getReaderNickname() {
        return readerNickname;
    }

    public void setReaderNickname(String readerNickname) {
        this.readerNickname = readerNickname;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    /** 用于页面表格展示的借阅时间文本 */
    public String getBorrowTimeText() {
        return borrowTime == null ? "" : borrowTime.format(DISPLAY_FMT);
    }

    /** 用于页面表格展示的应还时间文本 */
    public String getDueTimeText() {
        return dueTime == null ? "" : dueTime.format(DISPLAY_FMT);
    }

    /** 用于页面表格展示的归还时间文本 */
    public String getReturnTimeText() {
        return returnTime == null ? "" : returnTime.format(DISPLAY_FMT);
    }

    /** 用于 HTML datetime-local 输入框的应还时间 */
    public String getDueTimeInput() {
        return dueTime == null ? "" : dueTime.format(INPUT_FMT);
    }

    /** 用于 HTML datetime-local 输入框的归还时间 */
    public String getReturnTimeInput() {
        return returnTime == null ? "" : returnTime.format(INPUT_FMT);
    }

    /** 中文状态标签 */
    public String getStatusLabel() {
        if (status == null) {
            return "";
        }
        return status == BorrowStatus.RETURNED ? "已归还" : "借阅中";
    }

    @Override
    public String toString() {
        return "Borrow{" +
                "id=" + id +
                ", readerId=" + readerId +
                ", bookId=" + bookId +
                ", borrowTime=" + borrowTime +
                ", dueTime=" + dueTime +
                ", returnTime=" + returnTime +
                ", status=" + status +
                '}';
    }
}

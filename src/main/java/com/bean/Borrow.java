package com.bean;


import java.time.LocalDateTime;

/**
 * 借阅记录
 * 对应表：borrows
 */
public class Borrow {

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
    // ========== Getter / Setter ==========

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
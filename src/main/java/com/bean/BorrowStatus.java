package com.bean;

/**
 * 借阅状态
 */
public enum BorrowStatus {

    /** 借出中 */
    BORROWED,

    /** 已归还 */
    RETURNED;

    /**
     * 由数据库字符串解析为枚举（忽略大小写）
     */
    public static BorrowStatus fromString(String value) {
        if (value == null) {
            return null;
        }
        for (BorrowStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("未知的借阅状态: " + value);
    }
}
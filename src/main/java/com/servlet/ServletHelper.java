package com.servlet;

import com.bean.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Servlet 公共辅助工具：路径解析、参数解析、JSON 响应与一次性提示消息。
 */
final class ServletHelper {

    private static final DateTimeFormatter SPACE_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SPACE_DTS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ServletHelper() {
    }

    /** 提取多级映射的子路径（如 /readers/list -> /list） */
    static String subPath(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.isEmpty() || "/".equals(pathInfo)) {
            return "/list";
        }
        return pathInfo.endsWith("/") && pathInfo.length() > 1
                ? pathInfo.substring(0, pathInfo.length() - 1)
                : pathInfo;
    }

    static int parseInt(String value, int defaultValue, int min, int max) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < min) return min;
            return Math.min(parsed, max);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    static Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Long.valueOf(value.trim());
    }

    static LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(value.trim());
    }

    /** 解析 datetime-local、yyyy-MM-dd HH:mm、yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd */
    static LocalDateTime parseDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String text = value.trim();
        try {
            if (text.contains("T")) {
                return LocalDateTime.parse(text);
            }
            if (text.length() == 10) {
                return LocalDate.parse(text).atTime(23, 59, 0);
            }
            if (text.length() == 16) {
                return LocalDateTime.parse(text, SPACE_DT_FMT);
            }
            return LocalDateTime.parse(text, SPACE_DTS_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("时间格式无效: " + text, e);
        }
    }

    static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 写入一次性提示消息到 Session（重定向后显示并自动清除） */
    static void flash(HttpServletRequest request, String type, String message) {
        HttpSession session = request.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flashMsg", message);
    }

    /** 消费 Session 中的一次性提示消息并转移到 Request 作用域 */
    static void consumeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object msg = session.getAttribute("flashMsg");
        Object type = session.getAttribute("flashType");
        if (msg != null) {
            request.setAttribute("flashMsg", msg);
            request.setAttribute("flashType", type == null ? "info" : type);
            session.removeAttribute("flashMsg");
            session.removeAttribute("flashType");
        }
    }

    static void writeJson(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json);
    }

    static void writeJsonResult(HttpServletResponse response, int status, boolean ok, String msg) throws IOException {
        writeJson(response, status,
                "{\"ok\":" + ok + ",\"msg\":" + JsonUtil.quote(msg) + "}");
    }
}

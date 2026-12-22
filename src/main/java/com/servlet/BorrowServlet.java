package com.servlet;

import com.bean.Borrow;
import com.bean.BorrowDao;
import com.bean.BorrowStatus;
import com.bean.JsonUtil;
import com.bean.PageResult;
import com.bean.Reader;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅管理控制器（多级映射）
 * <ul>
 *   <li>GET  /borrows 或 /borrows/list ：分页查询借阅记录（默认仅当前登录用户）</li>
 *   <li>GET  /borrows/get?id=xxx      ：查询单条借阅记录 JSON（用于弹窗回填）</li>
 *   <li>POST /borrows/add             ：新增借阅（支持购物车式批量借书，事务执行）</li>
 *   <li>POST /borrows/return          ：快捷还书（更新归还时间和状态，恢复库存）</li>
 *   <li>POST /borrows/update          ：编辑借阅记录（更新应还时间、归还时间与状态）</li>
 *   <li>POST /borrows/delete          ：删除借阅记录（若未归还则自动恢复库存）</li>
 * </ul>
 */
@WebServlet(urlPatterns = {"/borrows", "/borrows/*"})
public class BorrowServlet extends HttpServlet {

    private final BorrowDao borrowDao = new BorrowDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);

        try {
            switch (path) {
                case "/list" -> handleList(request, response);
                case "/get" -> handleGet(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的借阅接口：" + path);
            }
        } catch (SQLException e) {
            throw new ServletException("借阅查询操作失败，请检查数据库连接。", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);

        try {
            switch (path) {
                case "/add" -> handleAdd(request, response);
                case "/return" -> handleReturn(request, response);
                case "/update" -> handleUpdate(request, response);
                case "/delete" -> handleDelete(request, response);
                case "/list" -> handleList(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的借阅接口：" + path);
            }
        } catch (SQLException e) {
            throw new ServletException("借阅记录操作失败，请检查数据库及数据约束。", e);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Reader currentReader = (Reader) request.getSession().getAttribute("currentReader");
        String scope = ServletHelper.trim(request.getParameter("scope"));
        if (scope.isEmpty()) {
            scope = "mine";
        }
        Long filterReaderId = "all".equalsIgnoreCase(scope) ? null : currentReader.getId();

        String keyword = ServletHelper.trim(request.getParameter("keyword"));
        String status = ServletHelper.trim(request.getParameter("status"));
        int page = ServletHelper.parseInt(request.getParameter("page"), 1, 1, 100000);
        int pageSize = ServletHelper.parseInt(request.getParameter("limit"), 10, 1, 100);

        PageResult<Borrow> pageResult = borrowDao.selectPage(filterReaderId, keyword, status, page, pageSize);
        ServletHelper.consumeFlash(request);
        request.setAttribute("pageResult", pageResult);
        request.setAttribute("scope", scope);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("activeMenu", "borrows");
        request.getRequestDispatcher("/borrows.jsp").forward(request, response);
    }

    private void handleGet(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id = ServletHelper.parseLong(request.getParameter("id"));
        if (id == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_BAD_REQUEST, false, "缺少借阅编号。");
            return;
        }
        Borrow borrow = borrowDao.findById(id);
        if (borrow == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_NOT_FOUND, false, "借阅记录不存在。");
            return;
        }
        ServletHelper.writeJson(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,\"data\":" + JsonUtil.toJson(borrow) + "}");
    }

    /** 批量新增借阅（购物车提交） */
    private void handleAdd(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Reader currentReader = (Reader) request.getSession().getAttribute("currentReader");
        List<Long> bookIds = parseBookIds(request);
        boolean wantsJson = "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                || "json".equalsIgnoreCase(request.getParameter("format"));

        if (bookIds.isEmpty()) {
            if (wantsJson) {
                ServletHelper.writeJsonResult(response, HttpServletResponse.SC_BAD_REQUEST, false, "请至少选择一本图书。");
            } else {
                ServletHelper.flash(request, "error", "请至少选择一本要借阅的图书。");
                response.sendRedirect(request.getContextPath() + "/borrows/list");
            }
            return;
        }

        try {
            LocalDateTime dueTime = ServletHelper.parseDateTime(request.getParameter("dueTime"));
            int borrowedCount = borrowDao.borrowBooks(currentReader.getId(), bookIds, dueTime);
            String msg = "成功借阅 " + borrowedCount + " 本图书。";
            if (wantsJson) {
                ServletHelper.flash(request, "success", msg);
                ServletHelper.writeJsonResult(response, HttpServletResponse.SC_OK, true, msg);
            } else {
                ServletHelper.flash(request, "success", msg);
                response.sendRedirect(request.getContextPath() + "/borrows/list");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (wantsJson) {
                ServletHelper.writeJsonResult(response, HttpServletResponse.SC_BAD_REQUEST, false, e.getMessage());
            } else {
                ServletHelper.flash(request, "error", e.getMessage());
                response.sendRedirect(request.getContextPath() + "/borrows/list");
            }
        }
    }

    /** 快捷还书 */
    private void handleReturn(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id;
        try {
            id = ServletHelper.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            ServletHelper.flash(request, "error", "借阅编号格式无效。");
            response.sendRedirect(request.getContextPath() + "/borrows/list");
            return;
        }
        if (id == null) {
            ServletHelper.flash(request, "error", "缺少借阅编号。");
            response.sendRedirect(request.getContextPath() + "/borrows/list");
            return;
        }
        int updated = borrowDao.returnBook(id);
        if (updated > 0) {
            ServletHelper.flash(request, "success", "还书成功，已更新归还时间并恢复馆藏可借数量。");
        } else {
            ServletHelper.flash(request, "error", "操作未生效，记录可能不存在或已归还。");
        }
        response.sendRedirect(request.getContextPath() + "/borrows/list");
    }

    /** 编辑更新借阅记录 */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        try {
            Long id = ServletHelper.parseLong(request.getParameter("id"));
            if (id == null) {
                ServletHelper.flash(request, "error", "缺少借阅编号。");
                response.sendRedirect(request.getContextPath() + "/borrows/list");
                return;
            }
            BorrowStatus status = BorrowStatus.fromString(request.getParameter("status"));
            LocalDateTime dueTime = ServletHelper.parseDateTime(request.getParameter("dueTime"));
            LocalDateTime returnTime = ServletHelper.parseDateTime(request.getParameter("returnTime"));

            int updated = borrowDao.updateBorrow(id, dueTime, returnTime, status);
            if (updated > 0) {
                ServletHelper.flash(request, "success", "借阅记录已更新。");
            } else {
                ServletHelper.flash(request, "error", "未找到编号为 " + id + " 的借阅记录。");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            ServletHelper.flash(request, "error", "更新失败：" + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/borrows/list");
    }

    /** 删除借阅记录 */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id;
        try {
            id = ServletHelper.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            ServletHelper.flash(request, "error", "借阅编号格式无效。");
            response.sendRedirect(request.getContextPath() + "/borrows/list");
            return;
        }
        if (id == null) {
            ServletHelper.flash(request, "error", "缺少要删除的借阅编号。");
            response.sendRedirect(request.getContextPath() + "/borrows/list");
            return;
        }

        int deleted = borrowDao.deleteBorrow(id);
        if (deleted > 0) {
            ServletHelper.flash(request, "success", "借阅记录已删除。");
        } else {
            ServletHelper.flash(request, "error", "删除失败，借阅记录可能不存在。");
        }
        response.sendRedirect(request.getContextPath() + "/borrows/list");
    }

    private List<Long> parseBookIds(HttpServletRequest request) {
        List<Long> ids = new ArrayList<>();
        String[] values = request.getParameterValues("bookIds");
        if (values != null) {
            for (String value : values) {
                if (value == null || value.trim().isEmpty()) {
                    continue;
                }
                for (String token : value.split(",")) {
                    String t = token.trim();
                    if (!t.isEmpty()) {
                        try {
                            ids.add(Long.valueOf(t));
                        } catch (NumberFormatException ignored) {
                            // 忽略非法 ID
                        }
                    }
                }
            }
        }
        String single = request.getParameter("bookId");
        if (ids.isEmpty() && single != null && !single.trim().isEmpty()) {
            try {
                ids.add(Long.valueOf(single.trim()));
            } catch (NumberFormatException ignored) {
                // 忽略非法 ID
            }
        }
        return ids;
    }
}

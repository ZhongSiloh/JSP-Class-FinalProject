package com.servlet;

import com.bean.JsonUtil;
import com.bean.PageResult;
import com.bean.Reader;
import com.bean.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 读者管理控制器（多级映射）
 * <ul>
 *   <li>GET  /readers 或 /readers/list   ：分页查询读者列表</li>
 *   <li>GET  /readers/get?id=xxx        ：查询单个读者 JSON（用于弹窗回填）</li>
 *   <li>POST /readers/add               ：新增读者</li>
 *   <li>POST /readers/update            ：编辑更新读者信息</li>
 *   <li>POST /readers/delete            ：删除指定读者</li>
 * </ul>
 */
@WebServlet(urlPatterns = {"/readers", "/readers/*"})
public class ReaderServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);

        try {
            switch (path) {
                case "/list" -> handleList(request, response);
                case "/get" -> handleGet(request, response);
                case "/delete" -> handleDelete(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的读者接口：" + path);
            }
        } catch (SQLException e) {
            throw new ServletException("读者查询操作失败，请检查数据库连接。", e);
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
                case "/update" -> handleUpdate(request, response);
                case "/delete" -> handleDelete(request, response);
                case "/list" -> handleList(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的读者接口：" + path);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            if ("/delete".equals(path)) {
                ServletHelper.flash(request, "error", "该读者存在关联的借阅记录，无法直接删除。");
            } else {
                ServletHelper.flash(request, "error", "用户名已存在或数据违反约束，请检查后重试。");
            }
            response.sendRedirect(request.getContextPath() + "/readers/list");
        } catch (SQLException e) {
            throw new ServletException("读者信息操作失败，请检查数据库及输入内容。", e);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = ServletHelper.trim(request.getParameter("keyword"));
        int page = ServletHelper.parseInt(request.getParameter("page"), 1, 1, 100000);
        int pageSize = ServletHelper.parseInt(request.getParameter("limit"), 10, 1, 100);

        PageResult<Reader> pageResult = userDao.selectPage(keyword, page, pageSize);
        ServletHelper.consumeFlash(request);
        request.setAttribute("pageResult", pageResult);
        request.setAttribute("keyword", keyword);
        request.setAttribute("activeMenu", "readers");
        request.getRequestDispatcher("/readers.jsp").forward(request, response);
    }

    private void handleGet(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id = ServletHelper.parseLong(request.getParameter("id"));
        if (id == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_BAD_REQUEST, false, "缺少读者编号。");
            return;
        }
        Reader reader = userDao.findById(id);
        if (reader == null) {
            ServletHelper.writeJsonResult(response, HttpServletResponse.SC_NOT_FOUND, false, "读者不存在。");
            return;
        }
        ServletHelper.writeJson(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,\"data\":" + JsonUtil.toJson(reader) + "}");
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String username = ServletHelper.trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String nickname = ServletHelper.trim(request.getParameter("nickname"));

        if (username.isEmpty() || nickname.isEmpty() || password == null || password.isEmpty()) {
            ServletHelper.flash(request, "error", "用户名、昵称和密码为必填项。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }

        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword(password);
        reader.setNickname(nickname);
        reader.setRealName(ServletHelper.trim(request.getParameter("realName")));
        reader.setPhone(ServletHelper.trim(request.getParameter("phone")));
        reader.setEmail(ServletHelper.trim(request.getParameter("email")));

        int result = userDao.addUser(reader);
        if (result > 0) {
            ServletHelper.flash(request, "success", "成功添加读者「" + nickname + "」。");
        } else {
            ServletHelper.flash(request, "error", "添加失败，用户名「" + username + "」已存在。");
        }
        response.sendRedirect(request.getContextPath() + "/readers/list");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id;
        try {
            id = ServletHelper.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            ServletHelper.flash(request, "error", "读者编号格式无效。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }
        String username = ServletHelper.trim(request.getParameter("username"));
        String nickname = ServletHelper.trim(request.getParameter("nickname"));
        if (id == null || username.isEmpty() || nickname.isEmpty()) {
            ServletHelper.flash(request, "error", "读者编号、用户名和昵称不能为空。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }

        if (userDao.existsUsername(username, id)) {
            ServletHelper.flash(request, "error", "更新失败，用户名「" + username + "」已被其他读者使用。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }

        Reader reader = new Reader();
        reader.setId(id);
        reader.setUsername(username);
        reader.setPassword(request.getParameter("password"));
        reader.setNickname(nickname);
        reader.setRealName(ServletHelper.trim(request.getParameter("realName")));
        reader.setPhone(ServletHelper.trim(request.getParameter("phone")));
        reader.setEmail(ServletHelper.trim(request.getParameter("email")));

        int updated = userDao.updateUser(reader);
        if (updated > 0) {
            // 若修改的是当前登录读者，同步刷新 Session 展示信息
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("currentReader") instanceof Reader current
                    && id.equals(current.getId())) {
                Reader refreshed = userDao.findById(id);
                if (refreshed != null) {
                    session.setAttribute("currentReader", refreshed);
                }
            }
            ServletHelper.flash(request, "success", "读者信息已更新。");
        } else {
            ServletHelper.flash(request, "error", "未找到编号为 " + id + " 的读者。");
        }
        response.sendRedirect(request.getContextPath() + "/readers/list");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Long id;
        try {
            id = ServletHelper.parseLong(request.getParameter("id"));
        } catch (NumberFormatException e) {
            ServletHelper.flash(request, "error", "读者编号格式无效。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }
        if (id == null) {
            ServletHelper.flash(request, "error", "缺少要删除的读者编号。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("currentReader") instanceof Reader current
                && id.equals(current.getId())) {
            ServletHelper.flash(request, "error", "不能删除当前正在登录的读者账号。");
            response.sendRedirect(request.getContextPath() + "/readers/list");
            return;
        }

        try {
            int deleted = userDao.deleteUser(id);
            if (deleted > 0) {
                ServletHelper.flash(request, "success", "读者记录已删除。");
            } else {
                ServletHelper.flash(request, "error", "删除失败，读者记录可能不存在。");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            ServletHelper.flash(request, "error", "该读者存在借阅记录，请先在借阅管理中处理相关记录后再删除。");
        }
        response.sendRedirect(request.getContextPath() + "/readers/list");
    }
}

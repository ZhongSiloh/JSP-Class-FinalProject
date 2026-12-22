package com.servlet;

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

/**
 * 个人信息管理控制器（多级映射）
 * <ul>
 *   <li>GET  /profile 或 /profile/view ：查看当前登录用户个人信息</li>
 *   <li>POST /profile/update           ：更新当前登录用户个人信息（支持可选修改密码）</li>
 * </ul>
 */
@WebServlet(urlPatterns = {"/profile", "/profile/*"})
public class ProfileServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);
        if (!"/list".equals(path) && !"/view".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的个人信息接口：" + path);
            return;
        }

        HttpSession session = request.getSession(false);
        Reader current = (Reader) session.getAttribute("currentReader");
        try {
            Reader latest = userDao.findById(current.getId());
            if (latest == null) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/index.jsp");
                return;
            }
            session.setAttribute("currentReader", latest);
            ServletHelper.consumeFlash(request);
            request.setAttribute("profile", latest);
            request.setAttribute("activeMenu", "profile");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("加载个人信息失败，请检查数据库连接。", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = ServletHelper.subPath(request);
        if (!"/update".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的个人信息接口：" + path);
            return;
        }

        HttpSession session = request.getSession(false);
        Reader current = (Reader) session.getAttribute("currentReader");

        String nickname = ServletHelper.trim(request.getParameter("nickname"));
        String realName = ServletHelper.trim(request.getParameter("realName"));
        String phone = ServletHelper.trim(request.getParameter("phone"));
        String email = ServletHelper.trim(request.getParameter("email"));
        String newPassword = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (nickname.isEmpty()) {
            ServletHelper.flash(request, "error", "昵称不能为空。");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        String passwordToUpdate = null;
        if (newPassword != null && !newPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                ServletHelper.flash(request, "error", "两次输入的新密码不一致，请重新确认。");
                response.sendRedirect(request.getContextPath() + "/profile");
                return;
            }
            passwordToUpdate = newPassword;
        }

        try {
            Reader existing = userDao.findById(current.getId());
            if (existing == null) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/index.jsp");
                return;
            }

            existing.setNickname(nickname);
            existing.setRealName(realName);
            existing.setPhone(phone);
            existing.setEmail(email);
            existing.setPassword(passwordToUpdate);

            int updated = userDao.updateUser(existing);
            if (updated > 0) {
                Reader refreshed = userDao.findById(current.getId());
                if (refreshed != null) {
                    session.setAttribute("currentReader", refreshed);
                }
                ServletHelper.flash(request, "success",
                        passwordToUpdate != null ? "个人信息与密码已更新。" : "个人信息已更新。");
            } else {
                ServletHelper.flash(request, "error", "更新失败，请稍后重试。");
            }
            response.sendRedirect(request.getContextPath() + "/profile");
        } catch (SQLException e) {
            throw new ServletException("更新个人信息失败，请检查数据库连接。", e);
        }
    }
}

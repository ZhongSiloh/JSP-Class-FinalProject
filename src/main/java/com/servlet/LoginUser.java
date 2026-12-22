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
 * 用户登录控制器
 */
@WebServlet("/login")
public class LoginUser extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");

        if (username.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "请输入用户名和密码。");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        UserDao userDao = new UserDao();
        try {
            Reader reader = userDao.authenticate(username, password);
            if (reader != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute("currentReader", reader);
                response.sendRedirect(request.getContextPath() + "/portal.jsp");
            } else {
                request.setAttribute("error", "用户名或密码错误，请重试。");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/index.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("读者登录失败，请检查数据库连接。", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}

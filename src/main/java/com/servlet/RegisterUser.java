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
 * 用户注册控制器
 */
@WebServlet("/register")
public class RegisterUser extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = trim(request.getParameter("username"));
        String nickname = trim(request.getParameter("nickname"));
        String password = request.getParameter("password");
        String realName = trim(request.getParameter("realName"));
        String phone = trim(request.getParameter("phone"));
        String email = trim(request.getParameter("email"));

        if (username.isEmpty() || nickname.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "用户名、昵称和密码为必填项。");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        Reader reader = new Reader();
        reader.setUsername(username);
        reader.setPassword(password);
        reader.setNickname(nickname);
        reader.setRealName(realName);
        reader.setPhone(phone);
        reader.setEmail(email);

        UserDao userDao = new UserDao();
        try {
            long newId = userDao.registerAndGetId(reader);
            if (newId > 0) {
                reader.setId(newId);
                reader.setPassword(null);
                HttpSession session = request.getSession(true);
                session.setAttribute("currentReader", reader);
                response.sendRedirect(request.getContextPath() + "/portal.jsp");
            } else {
                request.setAttribute("error", "注册失败，用户名「" + username + "」已存在，请更换后重试。");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("读者注册失败，请检查数据库连接或输入内容。", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/register.jsp");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}

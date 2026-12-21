package com.servlet;

import com.bean.Reader;
import com.bean.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
@WebServlet("/register")
public class RegisterUser extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        Reader reader = new Reader();
        reader.setUsername(request.getParameter("username"));
        reader.setPassword(request.getParameter("password"));
        reader.setNickname(request.getParameter("nickname"));
        reader.setRealName(request.getParameter("realName"));
        reader.setPhone(request.getParameter("phone"));
        reader.setEmail(request.getParameter("email"));

        UserDao userDao = new UserDao();
        int i = 0;
        try {
            i = userDao.register(reader);
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("读者注册失败，请检查数据库连接或用户名是否已存在。", e);
        }

        if (i > 0) {
            response.sendRedirect(request.getContextPath() + "/home.jsp");
        } else {
            response.getWriter().print("注册失败，用户名可能已存在，请返回重试。");
        }
    }
}

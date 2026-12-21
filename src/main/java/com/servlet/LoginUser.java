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

@WebServlet("/login")
public class LoginUser extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        //1.请求信息
        Reader reader = new Reader();
        reader.setUsername(request.getParameter("username"));
        reader.setPassword(request.getParameter("password"));

        UserDao userDao = new UserDao();
        int i = 0;
        try {
            i = userDao.login(reader);
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("读者登录失败，请检查数据库连接。", e);
        }

        if (i > 0) {
            response.sendRedirect(request.getContextPath() + "/home.jsp");
        } else {
            response.getWriter().print("登录失败，请返回重新登录。");
        }
    }
}

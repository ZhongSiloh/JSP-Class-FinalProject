package com.servlet;

import com.bean.User;
import com.bean.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
@WebServlet("/register")
public class RegisterUser extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String uname = request.getParameter("uname");
        String upwd = request.getParameter("upwd");
        String nicename = request.getParameter("nicename");
        User user = new User();
        user.setName(uname);
        user.setPassword(upwd);
        user.setNicename(nicename);

        UserDao userdao = new UserDao();
        int i=0;
        try {
            i=userdao.register(user);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(e);
        }

        if (i > 0) {
            response.sendRedirect(request.getContextPath() + "/studentInfo.jsp");
        } else {
            response.getWriter().print("注册失败，用户名可能已存在，请返回重试。");
        }
    }
}

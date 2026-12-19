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

@WebServlet("/login")
public class LoginUser extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        //1.请求信息
        String uname = request.getParameter("uname");
        String upwd = request.getParameter("upwd");
        User user = new User();
        user.setName(uname);
        user.setPassword(upwd);

        //2.处理请求
        UserDao userdao = new UserDao();
        int i = 0;
        try {
            i = userdao.login(user);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException(e);
        }

        //3.响应
        if (i > 0) {
            response.sendRedirect(request.getContextPath() + "/studentInfo.jsp");
        } else {
            response.getWriter().print("登录失败，请返回重新登录。");
        }
    }
}

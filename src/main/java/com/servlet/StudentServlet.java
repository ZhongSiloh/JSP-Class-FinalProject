package com.servlet;

import com.bean.Student;
import com.bean.StudentDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 1. 请求信息
        String action = request.getParameter("action");
        StudentDao studentdao = new StudentDao();
        try {
            // 2. 查询并显示页面
            if (action == null) {
                request.setAttribute("students", studentdao.selectStudents(request.getParameter("search")));
                request.getRequestDispatcher("/studentInfo.jsp").forward(request, response);
                return;
            }

            // 3. 新增、修改或删除
            Student student = new Student(request.getParameter("id"), request.getParameter("name"),
                    request.getParameter("gender"), request.getParameter("studentId"));
            int i = 0;
            if (action.equals("add")) {
                i = studentdao.addStudent(student);
            } else if (action.equals("update")) {
                i = studentdao.updateStudent(student);
            } else if (action.equals("delete")) {
                i = studentdao.deleteStudent(student.getId());
            }

            if (i > 0) {
                response.sendRedirect(request.getContextPath() + "/studentInfo.jsp");
            } else {
                response.getWriter().print("操作失败，学生记录可能不存在，请返回重试。");
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("学生信息操作失败，请检查数据库及学号是否重复。", e);
        }
    }
}

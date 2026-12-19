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
import java.util.List;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request,
                           HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 1. 请求信息
        String action = request.getParameter("action");
        String search = request.getParameter("search");
        String id = request.getParameter("id");
        String studentId = request.getParameter("studentId");
        String name = request.getParameter("name");
        String gender = request.getParameter("gender");
        Student student = new Student();
        student.setId(id);
        student.setStudentId(studentId);
        student.setName(name);
        student.setGender(gender);

        // 2. 处理请求
        StudentDao studentdao = new StudentDao();
        List<Student> students = null;
        int i = 0;
        try {
            if (action == null) {
                students = studentdao.selectStudents(search);
            } else if (action.equals("add")) {
                i = studentdao.addStudent(student);
            } else if (action.equals("update")) {
                i = studentdao.updateStudent(student);
            } else if (action.equals("delete")) {
                i = studentdao.deleteStudent(id);
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("学生信息操作失败，请检查数据库及学号是否重复。", e);
        }

        // 3. 响应
        if (action == null) {
            request.setAttribute("students", students);
            request.getRequestDispatcher("/studentInfo.jsp").forward(request, response);
        } else if (i > 0) {
            response.sendRedirect(request.getContextPath() + "/studentInfo.jsp");
        } else {
            response.getWriter().print("操作失败，学生记录可能不存在，请返回重试。");
        }
    }
}
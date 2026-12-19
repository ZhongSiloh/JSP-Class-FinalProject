<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.List,com.bean.Student" %>
<%
    // 1. 如果没有数据，转到 Servlet 去查
    if (request.getAttribute("students") == null) {
        request.getRequestDispatcher("/students").forward(request, response);
        return;
    }
    // 2. 取出学生列表
    List<Student> students = (List<Student>) request.getAttribute("students");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>学生信息</title>
    <style>
        table {
            border-collapse: collapse;
            border: 1px solid #333;
        }
        th, td {
            border: 1px solid #333;
            padding: 4px 8px;
        }
    </style>
</head>
<body>

<h2>学生信息</h2>

<!-- 新增-->
<form action="students" method="post">
    <input type="hidden" name="action" value="add">
    <input name="studentId" placeholder="学号" required>
    <input name="name" placeholder="姓名" required>
    <input name="gender" placeholder="性别" required>
    <button type="submit">添加</button>
</form>

<!-- 按姓名查询 -->
<form action="students" method="get">
    <input name="search" placeholder="按姓名查询">
    <button type="submit">查询</button>
    <a href="students">查看全部</a>
</form>

<!-- 学生列表 -->
<table border="1">
    <tr>
        <th>学号</th>
        <th>姓名</th>
        <th>性别</th>
        <th>操作</th>
    </tr>

    <% if (students.isEmpty()) { %>
    <tr><td colspan="4">暂无学生记录</td></tr>
    <% } %>

    <% for (Student s : students) { %>
    <tr>
        <td><%= s.getStudentId() %></td>
        <td><%= s.getName() %></td>
        <td><%= s.getGender() %></td>
        <td>
            <!-- 修改 -->
            <form action="students" method="post" style="display:inline">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="id" value="<%= s.getId() %>">
                <input name="studentId" value="<%= s.getStudentId() %>" required>
                <input name="name" value="<%= s.getName() %>" required>
                <input name="gender" value="<%= s.getGender() %>" required>
                <button type="submit">保存</button>
            </form>

            <!-- 删除 -->
            <form action="students" method="post" style="display:inline">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= s.getId() %>">
                <button type="submit">删除</button>
            </form>
        </td>
    </tr>
    <% } %>
</table>

</body>
</html>
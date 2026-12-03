<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" import="java.sql.*" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>My App</title>
</head>
<body>
<%
    Class.forName("com.mysql.cj.jdbc.Driver");
    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/jsp_web", "root", "1234");

    //查询操作
    Statement stmt = conn.createStatement();



    ResultSet rs = stmt.executeQuery("select * from suser");
    while(rs.next()){
        out.println("序号"+ rs.getString(1));
        out.println("工号"+rs.getString(2));
        out.println("姓名"+rs.getString(3));
        out.println("密码"+rs.getString(4));
        out.println("性别"+rs.getString(5));
        out.println("<br>");
    }

%>
</body>
</html>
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

    //添加操作
    String sql = "insert into suser values(?,?,?,?,?)";
    PreparedStatement pstmt = conn.prepareStatement(sql);

    pstmt.setString(1, "5");
    pstmt.setString(2, "200805");
    pstmt.setString(3, "tom");
    pstmt.setString(4, "1234");
    pstmt.setString(5, "男");

    
    int result = pstmt.executeUpdate();
    if(result>0){
        out.println("添加成功");
    }else{
        out.println("添加失败");
    }
    %>
</body>
</html>

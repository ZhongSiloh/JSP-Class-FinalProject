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


    //删除操作
    String sql = "delete from suser where id=?";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    pstmt.setString(1, "5");
    int result = pstmt.executeUpdate();
    if(result>0){
        out.println("删除成功");
    }else{
        out.println("删除失败");
    }

    %>
</body>
</html>

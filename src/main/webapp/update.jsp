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


    //更新操作
    String sql = "update suser set name=?,password=?,sex=? where id=?";
    PreparedStatement pstmt = conn.prepareStatement(sql);
    pstmt.setString(1, "jack");
    pstmt.setString(2, "1234");
    pstmt.setString(3, "男");

    pstmt.setString(4, "5");
    int result = pstmt.executeUpdate();
    if(result>0){
        out.println("更新成功");
    }else{
        out.println("更新失败");
    }
    %>
</body>
</html>

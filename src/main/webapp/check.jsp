<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>My App</title>
</head>
<body>
    <%
    request.setCharacterEncoding("UTF-8");
    String username=request.getParameter("username");
    String password=request.getParameter("password");

    if(username.equals("admin") && password.equals("123456")){
    session.setAttribute("username", username);
    response.sendRedirect("welcome.jsp");
    }else{
    out.print("用户名或密码错误");
    response.sendRedirect("false.jsp");
    }

%>
        
</body>
</html>

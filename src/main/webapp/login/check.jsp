<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" import="com.bean.*"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>check</title>
</head>
<body>

<%
    String u_name=request.getParameter("uname");
    String u_pwd=request.getParameter("upwd");

    User loginUser = new User();
    loginUser.setName(u_name);
    loginUser.setPassword(u_pwd);


    ConnDB db = new ConnDB();
    int res = db.login(loginUser);

    if(res == 1){
        session.setAttribute("uname",u_name);
        response.sendRedirect("success.jsp");
    }else{
        response.sendRedirect("error.jsp");
    }
%>

</body>
</html>

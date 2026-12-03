<%@ page language="java" contentType="text/html; charset=UTF-8" 
    import="com.bean.*"%>
<html>
<head>
</head>
<body>
<%
    request.setCharacterEncoding("UTF-8");
    response.setContentType("text/html; charset=UTF-8");

    String u_name = request.getParameter("uname");
    String nicename = request.getParameter("nicename");
    String u_pwd = request.getParameter("upwd");
    String re_pwd = request.getParameter("reupwd");

    User registerUser = new User();
    registerUser.setName(u_name);
    registerUser.setNicename(nicename);
    registerUser.setPassword(u_pwd);

    ConnDB db = new ConnDB();
    int rows = db.register(registerUser);
    if(rows>0){
        response.sendRedirect("regSuccess.jsp");
    }else{
        response.sendRedirect("error.jsp?msg=注册失败");
    }
%>
</body>
</html>
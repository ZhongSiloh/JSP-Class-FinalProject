<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>登录界面</title>
</head>
<body>
<h2>登录</h2>

<form method="post" action="check.jsp" >
   用户名：<input type="text" name="uname"><br>
   密码：<input type="password" name="upwd"><br>
   <input type="submit" value="登录">
   <input type="reset" value="重置">
</form>

<a href="../register/register.jsp">没有账号，去注册</a>
</body>
</html>

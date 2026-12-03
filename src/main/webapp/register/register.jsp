<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head>
    <title>用户注册</title>
</head>
<body>
<h3>用户注册</h3>
<form action="doRegister.jsp" method="post">
    用户名：<input type="text" name="uname"><br>
    昵  称：<input type="text" name="nicename"><br>
    密  码：<input type="password" name="upwd"><br>
    确认密码：<input type="password" name="reupwd"><br>
    <input type="submit" value="注册">
</form>
<br>
<a href="../login/login.jsp">已有账号，去登录</a>
</body>

</body>
</html>
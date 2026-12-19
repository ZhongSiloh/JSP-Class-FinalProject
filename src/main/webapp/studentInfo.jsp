<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
<h2>学生信息</h2>
新增学生：<button>新增</button>
<form>
    <input type="text" name="studentId" placeholder="学号">
    <input type="text" name="name" placeholder="姓名">
    <input type="text" name="gender" placeholder="性别">
    <button type="submit">添加</button>
</form>

<div>
    <input type="text" name="search" id="search" placeholder="请输入姓名">
    <button id="searchBtn">查询</button>
</div>
<br>
<table border="1">
    <tr>
        <th>学号</th>
        <th>姓名</th>
        <th>性别</th>
    </tr>
</table>
</body>
</html>

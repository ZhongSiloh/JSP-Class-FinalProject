<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // 兼容旧登录地址，统一跳转到主登录页
    response.sendRedirect(request.getContextPath() + "/index.jsp");
%>

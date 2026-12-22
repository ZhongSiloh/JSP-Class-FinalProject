<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>首页 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<c:set var="activeMenu" value="portal"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<!-- 项目简介头部 -->
<section class="portal-hero">
    <img class="portal-logo"
         src="${pageContext.request.contextPath}/images/1_logo_horizontal.png"
         alt="图书信息借阅管理系统">
    <p class="portal-intro">
        欢迎回来，<strong><c:out value="${not empty sessionScope.currentReader.nickname ? sessionScope.currentReader.nickname : sessionScope.currentReader.username}" default="读者"/></strong>。
        本系统基于 MVC 架构（JavaBean + JSP/JSTL + Servlet + Layui + ECharts）构建，
        提供读者信息、馆藏图书、借阅归还及实时数据报表的全流程管理。
    </p>
</section>

<!-- 四大功能模块展示（仿照大图 + 底部标题风格） -->
<section class="portal-grid" aria-label="系统核心模块">
    <a class="portal-card" href="${pageContext.request.contextPath}/dashboard">
        <div class="portal-card-media">
            <img src="${pageContext.request.contextPath}/images/module_data_reporter.png" alt="数据报表">
        </div>
        <h2 class="portal-card-title">数据报表</h2>
        <p class="portal-card-desc">通过 ECharts 图表直观查看馆藏分类、借阅状态、近 7 天趋势及热门图书排行。</p>
    </a>

    <a class="portal-card" href="${pageContext.request.contextPath}/readers/list">
        <div class="portal-card-media">
            <img src="${pageContext.request.contextPath}/images/module_reader.png" alt="读者管理">
        </div>
        <h2 class="portal-card-title">读者管理</h2>
        <p class="portal-card-desc">分页维护读者账号与联系资料，支持关键词检索、新增及弹窗编辑更新。</p>
    </a>

    <a class="portal-card" href="${pageContext.request.contextPath}/books/list">
        <div class="portal-card-media">
            <img src="${pageContext.request.contextPath}/images/module_book.png" alt="图书管理">
        </div>
        <h2 class="portal-card-title">图书管理</h2>
        <p class="portal-card-desc">统一管理馆藏书目、ISBN、分类与可借册数，支持多条件搜索与弹窗编辑。</p>
    </a>

    <a class="portal-card" href="${pageContext.request.contextPath}/borrows/list">
        <div class="portal-card-media">
            <img src="${pageContext.request.contextPath}/images/module_borrow.png" alt="借阅管理">
        </div>
        <h2 class="portal-card-title">借阅管理</h2>
        <p class="portal-card-desc">默认展示当前登录用户的借阅记录，支持购物车式批量借书、快捷还书与编辑。</p>
    </a>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>

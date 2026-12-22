<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>用户登录 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
    <style>
        .auth-error {
            margin-bottom: 18px;
            padding: 10px 14px;
            border-radius: 7px;
            border: 1px solid rgba(255, 77, 79, .45);
            background: rgba(255, 77, 79, .14);
            color: #ffb3b3;
            font-size: 13px;
        }
    </style>
</head>
<body>
<main class="login-layout">
    <aside class="login-cover">
        <img src="${pageContext.request.contextPath}/images/cover.png" alt="图书借阅管理系统封面">
    </aside>
    <div class="login-content">
        <section class="auth-panel" aria-labelledby="auth-title">
            <img class="auth-logo" src="${pageContext.request.contextPath}/images/1_logo_horizontal.png" alt="图书信息管理系统">
            <h1 class="auth-title" id="auth-title">用户登录</h1>
            <c:if test="${not empty error}">
                <div class="auth-error" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <form class="layui-form auth-form" action="${pageContext.request.contextPath}/login" method="post">
                <div class="field">
                    <label class="field-label" for="username">用户名</label>
                    <div class="input-wrap">
                        <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
                            <circle cx="12" cy="8" r="4"></circle>
                            <path d="M4 21v-2a8 8 0 0 1 16 0v2"></path>
                        </svg>
                        <input class="layui-input" id="username" name="username" type="text"
                               value="<c:out value='${username}'/>" autocomplete="username" required>
                    </div>
                </div>
                <div class="field">
                    <label class="field-label" for="password">密码</label>
                    <div class="input-wrap">
                        <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
                            <rect x="4" y="10" width="16" height="11" rx="2"></rect>
                            <path d="M8 10V7a4 4 0 0 1 8 0v3"></path>
                        </svg>
                        <input class="layui-input" id="password" name="password" type="password" autocomplete="current-password" required>
                        <button class="visibility" type="button" aria-label="显示密码" aria-pressed="false">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                                <path class="slash" d="M3 21 21 3"></path>
                            </svg>
                        </button>
                    </div>
                </div>
                <div class="actions">
                    <button class="layui-btn" type="submit" id="login-button" disabled>登 录</button>
                    <span>或</span>
                    <a href="${pageContext.request.contextPath}/register.jsp">注册</a>
                </div>
            </form>
        </section>
    </div>
</main>
<script src="${pageContext.request.contextPath}/resources/layui/layui.js"></script>
<script>
    layui.use(['form'], function () {
        var username = document.getElementById('username');
        var password = document.getElementById('password');
        var loginButton = document.getElementById('login-button');
        var visibility = document.querySelector('.visibility');
        function updateButton() {
            loginButton.disabled = !username.value.trim() || !password.value;
        }
        username.addEventListener('input', updateButton);
        password.addEventListener('input', updateButton);
        window.addEventListener('pageshow', updateButton);
        visibility.addEventListener('click', function () {
            var showing = password.type === 'password';
            password.type = showing ? 'text' : 'password';
            visibility.setAttribute('aria-pressed', String(showing));
            visibility.setAttribute('aria-label', showing ? '隐藏密码' : '显示密码');
        });
        updateButton();
    });
</script>
</body>
</html>

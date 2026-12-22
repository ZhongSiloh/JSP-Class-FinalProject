<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>用户注册 - 图书信息借阅管理系统</title>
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
        .field-label.optional::before {
            content: none;
        }
    </style>
</head>
<body>
<main class="login-layout">
    <aside class="login-cover">
        <img src="${pageContext.request.contextPath}/images/cover-register.png" alt="图书借阅管理系统注册封面">
    </aside>
    <div class="login-content">
        <section class="auth-panel" aria-labelledby="register-title">
            <img class="auth-logo" src="${pageContext.request.contextPath}/images/1_logo_horizontal.png" alt="图书信息管理系统">
            <h1 class="auth-title" id="register-title">用户注册</h1>
            <c:if test="${not empty error}">
                <div class="auth-error" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <form class="layui-form auth-form" action="${pageContext.request.contextPath}/register" method="post">
                <div class="field">
                    <label class="field-label" for="username">用户名</label>
                    <div class="input-wrap">
                        <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
                            <circle cx="12" cy="8" r="4"></circle>
                            <path d="M4 21v-2a8 8 0 0 1 16 0v2"></path>
                        </svg>
                        <input class="layui-input" id="username" name="username" type="text" autocomplete="username" required>
                    </div>
                </div>
                <div class="field">
                    <label class="field-label" for="nickname">昵称</label>
                    <div class="input-wrap">
                        <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
                            <path d="M4 5h16v11H9l-5 4z"></path>
                            <path d="M8 9h8M8 12h5"></path>
                        </svg>
                        <input class="layui-input" id="nickname" name="nickname" type="text" autocomplete="nickname" required>
                    </div>
                </div>
                <div class="field">
                    <label class="field-label" for="password">密码</label>
                    <div class="input-wrap">
                        <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
                            <rect x="4" y="10" width="16" height="11" rx="2"></rect>
                            <path d="M8 10V7a4 4 0 0 1 8 0v3"></path>
                        </svg>
                        <input class="layui-input" id="password" name="password" type="password" autocomplete="new-password" required>
                        <button class="visibility" type="button" aria-label="显示密码" aria-pressed="false">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                                <path class="slash" d="M3 21 21 3"></path>
                            </svg>
                        </button>
                    </div>
                </div>
                <div class="field">
                    <label class="field-label optional" for="realName">真实姓名（选填）</label>
                    <div class="input-wrap">
                        <input class="layui-input" id="realName" name="realName" type="text" autocomplete="name" style="padding-left:14px;">
                    </div>
                </div>
                <div class="field">
                    <label class="field-label optional" for="phone">联系电话（选填）</label>
                    <div class="input-wrap">
                        <input class="layui-input" id="phone" name="phone" type="tel" autocomplete="tel" style="padding-left:14px;">
                    </div>
                </div>
                <div class="field">
                    <label class="field-label optional" for="email">电子邮箱（选填）</label>
                    <div class="input-wrap">
                        <input class="layui-input" id="email" name="email" type="email" autocomplete="email" style="padding-left:14px;">
                    </div>
                </div>
                <div class="actions">
                    <button class="layui-btn" type="submit" id="register-button" disabled>注 册</button>
                    <span>或</span>
                    <a href="${pageContext.request.contextPath}/index.jsp">登录</a>
                </div>
            </form>
        </section>
    </div>
</main>
<script src="${pageContext.request.contextPath}/resources/layui/layui.js"></script>
<script>
    layui.use(['form'], function () {
        var form = document.querySelector('.auth-form');
        var password = document.getElementById('password');
        var registerButton = document.getElementById('register-button');
        var visibility = document.querySelector('.visibility');
        function updateButton() {
            registerButton.disabled = !document.getElementById('username').value.trim()
                || !document.getElementById('nickname').value.trim() || !password.value;
        }
        form.addEventListener('input', updateButton);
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

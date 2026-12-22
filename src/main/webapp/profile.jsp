<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty profile}">
    <c:redirect url="/profile"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>个人信息 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
    <style>
        .profile-summary {
            text-align: center;
            padding: 12px 8px 8px;
        }
        .profile-avatar-lg {
            display: inline-flex;
            width: 72px;
            height: 72px;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            background: #e8efff;
            color: var(--brand);
            font-size: 32px;
            margin-bottom: 12px;
        }
        .profile-name {
            margin: 0 0 4px;
            font-size: 20px;
            font-weight: 600;
            color: var(--text-main);
        }
        .profile-meta {
            margin: 18px 0 20px;
            text-align: left;
            border-top: 1px solid #edf0f5;
            padding-top: 14px;
            font-size: 13px;
        }
        .profile-meta-row {
            display: flex;
            justify-content: space-between;
            padding: 7px 0;
            color: #536078;
            gap: 12px;
        }
        .profile-meta-row span:first-child {
            color: var(--text-muted);
            white-space: nowrap;
        }
        .profile-meta-row span:last-child {
            text-align: right;
            word-break: break-all;
        }
        .profile-section-title {
            margin: 18px 0 12px;
            padding-top: 14px;
            border-top: 1px solid #edf0f5;
            font-size: 14px;
            font-weight: 600;
            color: var(--text-main);
        }
    </style>
</head>
<body>
<c:set var="activeMenu" value="profile"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="page-heading">
    <div>
        <h1>个人信息</h1>
        <p>查看与更新当前登录账号的个人资料，或安全退出登录</p>
    </div>
    <button type="button" class="layui-btn layui-btn-danger" id="btn-logout-top">
        <i class="layui-icon layui-icon-logout"></i> 退出登录
    </button>
</div>

<div class="layui-row layui-col-space16">
    <!-- 左侧：账号概览卡片 -->
    <div class="layui-col-xs12 layui-col-md4">
        <div class="layui-card content-card">
            <div class="layui-card-header">账号概览</div>
            <div class="layui-card-body">
                <div class="profile-summary">
                    <div class="profile-avatar-lg"><i class="layui-icon layui-icon-user"></i></div>
                    <h2 class="profile-name"><c:out value="${profile.nickname}"/></h2>
                    <div class="muted">@<c:out value="${profile.username}"/></div>

                    <div class="profile-meta">
                        <div class="profile-meta-row">
                            <span>读者编号</span>
                            <span><c:out value="${profile.id}"/></span>
                        </div>
                        <div class="profile-meta-row">
                            <span>真实姓名</span>
                            <span><c:out value="${not empty profile.realName ? profile.realName : '未填写'}"/></span>
                        </div>
                        <div class="profile-meta-row">
                            <span>联系电话</span>
                            <span><c:out value="${not empty profile.phone ? profile.phone : '未填写'}"/></span>
                        </div>
                        <div class="profile-meta-row">
                            <span>电子邮箱</span>
                            <span><c:out value="${not empty profile.email ? profile.email : '未填写'}"/></span>
                        </div>
                    </div>

                    <button type="button" class="layui-btn layui-btn-danger layui-btn-fluid" id="btn-logout-card">
                        <i class="layui-icon layui-icon-logout"></i> 退出当前账号
                    </button>
                </div>
            </div>
        </div>
    </div>

    <!-- 右侧：修改资料表单 -->
    <div class="layui-col-xs12 layui-col-md8">
        <div class="layui-card content-card">
            <div class="layui-card-header">编辑个人资料</div>
            <div class="layui-card-body">
                <form class="layui-form" id="profile-form" method="post"
                      action="${pageContext.request.contextPath}/profile/update">
                    <div class="layui-form-item">
                        <label class="layui-form-label">用户名</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="text" value="<c:out value='${profile.username}'/>" disabled
                                   style="background:#f4f6fa;color:#6b7280;cursor:not-allowed;">
                            <div class="muted" style="margin-top:4px;font-size:12px;">登录用户名不可修改</div>
                        </div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label"><span style="color:#d9534f">*</span> 昵称</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="text" name="nickname" required maxlength="50"
                                   value="<c:out value='${profile.nickname}'/>" placeholder="请输入昵称">
                        </div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">真实姓名</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="text" name="realName" maxlength="50"
                                   value="<c:out value='${profile.realName}'/>" placeholder="选填">
                        </div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">联系电话</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="tel" name="phone" maxlength="20"
                                   value="<c:out value='${profile.phone}'/>" placeholder="选填">
                        </div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">电子邮箱</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="email" name="email" maxlength="254"
                                   value="<c:out value='${profile.email}'/>" placeholder="选填">
                        </div>
                    </div>

                    <div class="profile-section-title">修改密码（选填，留空则保留原密码）</div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">新密码</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="password" name="password" id="p-password"
                                   maxlength="255" autocomplete="new-password" placeholder="不修改密码请留空">
                        </div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">确认新密码</label>
                        <div class="layui-input-block">
                            <input class="layui-input" type="password" name="confirmPassword" id="p-confirm"
                                   maxlength="255" autocomplete="new-password" placeholder="再次输入新密码">
                        </div>
                    </div>

                    <div class="layui-form-item" style="margin-top:22px;margin-bottom:4px;">
                        <div class="layui-input-block">
                            <button type="submit" class="layui-btn btn-brand">
                                <i class="layui-icon layui-icon-ok"></i> 保存修改
                            </button>
                            <button type="reset" class="layui-btn layui-btn-primary">重置</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
<script>
    layui.use(['layer'], function () {
        var layer = layui.layer;
        var ctx = '${pageContext.request.contextPath}';

        document.getElementById('profile-form').addEventListener('submit', function (e) {
            var pwd = document.getElementById('p-password').value;
            var confirmPwd = document.getElementById('p-confirm').value;
            if (pwd && pwd !== confirmPwd) {
                e.preventDefault();
                layer.msg('两次输入的新密码不一致', { icon: 2 });
            }
        });

        function confirmLogout() {
            layer.confirm('确定要退出当前登录账号吗？', {
                icon: 3,
                title: '退出登录'
            }, function (index) {
                layer.close(index);
                window.location.href = ctx + '/logout';
            });
        }

        document.getElementById('btn-logout-top').addEventListener('click', confirmLogout);
        document.getElementById('btn-logout-card').addEventListener('click', confirmLogout);
    });
</script>
</body>
</html>

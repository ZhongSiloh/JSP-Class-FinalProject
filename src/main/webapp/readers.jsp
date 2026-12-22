<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty pageResult}">
    <c:redirect url="/readers/list"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>读者管理 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<c:set var="activeMenu" value="readers"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="page-heading">
    <div>
        <h1>读者管理</h1>
        <p>分页查询、添加、弹窗编辑与删除读者账号信息</p>
    </div>
    <button type="button" class="layui-btn btn-brand" id="btn-add-reader">
        <i class="layui-icon layui-icon-add-1"></i> 添加读者
    </button>
</div>

<div class="layui-card content-card">
    <div class="layui-card-header">
        <span>读者列表</span>
        <span class="muted">共 <c:out value="${pageResult.total}"/> 位读者</span>
    </div>
    <div class="layui-card-body">
        <div class="toolbar">
            <form action="${pageContext.request.contextPath}/readers/list" method="get">
                <div class="layui-input-inline" style="width:260px;">
                    <input class="layui-input" type="text" name="keyword"
                           value="<c:out value='${keyword}'/>" placeholder="用户名 / 昵称 / 姓名 / 电话 / 邮箱">
                </div>
                <input type="hidden" name="limit" value="${pageResult.pageSize}">
                <button class="layui-btn layui-btn-primary" type="submit">
                    <i class="layui-icon layui-icon-search"></i> 查询
                </button>
                <c:if test="${not empty keyword}">
                    <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/readers/list">重置</a>
                </c:if>
            </form>
        </div>

        <div class="table-wrap">
            <table class="layui-table">
                <thead>
                <tr>
                    <th style="width:70px;">编号</th>
                    <th>用户名</th>
                    <th>昵称</th>
                    <th>真实姓名</th>
                    <th>联系电话</th>
                    <th>电子邮箱</th>
                    <th style="width:150px;">操作</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty pageResult.records}">
                        <tr>
                            <td class="empty-cell" colspan="7">暂无符合条件的读者数据</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${pageResult.records}">
                            <tr>
                                <td><c:out value="${r.id}"/></td>
                                <td><c:out value="${r.username}"/></td>
                                <td><c:out value="${r.nickname}"/></td>
                                <td><c:out value="${not empty r.realName ? r.realName : '—'}"/></td>
                                <td><c:out value="${not empty r.phone ? r.phone : '—'}"/></td>
                                <td><c:out value="${not empty r.email ? r.email : '—'}"/></td>
                                <td>
                                    <div class="op-group">
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-normal btn-edit-reader"
                                                data-id="${r.id}">编辑</button>
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-danger btn-del-reader"
                                                data-id="${r.id}" data-name="<c:out value='${r.nickname}'/>">删除</button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>

        <div class="pager-bar">
            <span class="muted">第 ${pageResult.page} / ${pageResult.totalPages == 0 ? 1 : pageResult.totalPages} 页</span>
            <div id="reader-pager"></div>
        </div>
    </div>
</div>

<!-- 隐藏删除表单 -->
<form id="delete-reader-form" action="${pageContext.request.contextPath}/readers/delete" method="post" style="display:none;">
    <input type="hidden" name="id" id="delete-reader-id">
</form>

<!-- 添加/编辑读者弹窗模板 -->
<script type="text/html" id="reader-form-tpl">
    <form class="layui-form modal-form" id="reader-modal-form" method="post" action="">
        <input type="hidden" name="id" id="r-id">
        <div class="layui-form-item">
            <label class="layui-form-label"><span style="color:#d9534f">*</span> 用户名</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="username" id="r-username" required maxlength="50" placeholder="登录用户名">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label"><span id="r-pwd-req" style="color:#d9534f">*</span> 密码</label>
            <div class="layui-input-block">
                <input class="layui-input" type="password" name="password" id="r-password" maxlength="255" placeholder="请输入密码">
                <div class="form-hint" id="r-pwd-hint" style="display:none;">留空则保留原密码不变</div>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label"><span style="color:#d9534f">*</span> 昵称</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="nickname" id="r-nickname" required maxlength="50" placeholder="显示昵称">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">真实姓名</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="realName" id="r-realName" maxlength="50" placeholder="选填">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">联系电话</label>
            <div class="layui-input-block">
                <input class="layui-input" type="tel" name="phone" id="r-phone" maxlength="20" placeholder="选填">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">电子邮箱</label>
            <div class="layui-input-block">
                <input class="layui-input" type="email" name="email" id="r-email" maxlength="254" placeholder="选填">
            </div>
        </div>
        <div class="layui-form-item" style="text-align:right;margin-top:20px;margin-bottom:8px;">
            <button type="button" class="layui-btn layui-btn-primary" id="r-cancel-btn">取消</button>
            <button type="submit" class="layui-btn btn-brand">保存</button>
        </div>
    </form>
</script>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
<script>
    layui.use(['layer', 'laypage'], function () {
        var layer = layui.layer;
        var laypage = layui.laypage;
        var ctx = '${pageContext.request.contextPath}';
        var keyword = '<c:out value="${keyword}"/>';

        // Layui 分页
        laypage.render({
            elem: 'reader-pager',
            count: ${pageResult.total},
            curr: ${pageResult.page},
            limit: ${pageResult.pageSize},
            limits: [5, 10, 20, 50],
            layout: ['prev', 'page', 'next', 'limit', 'skip'],
            jump: function (obj, first) {
                if (!first) {
                    var url = ctx + '/readers/list?page=' + obj.curr + '&limit=' + obj.limit;
                    if (keyword) {
                        url += '&keyword=' + encodeURIComponent(keyword);
                    }
                    window.location.href = url;
                }
            }
        });

        function openReaderModal(mode, data) {
            var isEdit = mode === 'edit';
            var idx = layer.open({
                type: 1,
                title: isEdit ? '编辑读者信息' : '添加读者',
                area: ['500px', 'auto'],
                maxWidth: 520,
                content: document.getElementById('reader-form-tpl').innerHTML,
                success: function (layero) {
                    var form = layero.find('#reader-modal-form')[0];
                    form.action = ctx + (isEdit ? '/readers/update' : '/readers/add');
                    if (isEdit && data) {
                        layero.find('#r-id').val(data.id);
                        layero.find('#r-username').val(data.username || '');
                        layero.find('#r-nickname').val(data.nickname || '');
                        layero.find('#r-realName').val(data.realName || '');
                        layero.find('#r-phone').val(data.phone || '');
                        layero.find('#r-email').val(data.email || '');
                        layero.find('#r-pwd-req').hide();
                        layero.find('#r-pwd-hint').show();
                        layero.find('#r-password').attr('placeholder', '留空则不修改密码');
                    } else {
                        layero.find('#r-password').prop('required', true);
                    }
                    layero.find('#r-cancel-btn').on('click', function () {
                        layer.close(idx);
                    });
                }
            });
        }

        document.getElementById('btn-add-reader').addEventListener('click', function () {
            openReaderModal('add', null);
        });

        document.querySelectorAll('.btn-edit-reader').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                fetch(ctx + '/readers/get?id=' + encodeURIComponent(id), {
                    headers: { 'X-Requested-With': 'XMLHttpRequest' }
                })
                    .then(function (r) { return r.json(); })
                    .then(function (res) {
                        if (res.ok && res.data) {
                            openReaderModal('edit', res.data);
                        } else {
                            layer.msg(res.msg || '获取读者信息失败');
                        }
                    })
                    .catch(function () { layer.msg('请求失败，请稍后重试'); });
            });
        });

        document.querySelectorAll('.btn-del-reader').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                var name = btn.getAttribute('data-name');
                layer.confirm('确定要删除读者「' + name + '」（编号 ' + id + '）吗？', {
                    icon: 3,
                    title: '删除确认'
                }, function (index) {
                    layer.close(index);
                    document.getElementById('delete-reader-id').value = id;
                    document.getElementById('delete-reader-form').submit();
                });
            });
        });
    });
</script>
</body>
</html>

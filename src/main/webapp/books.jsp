<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty pageResult}">
    <c:redirect url="/books/list"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>图书管理 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<c:set var="activeMenu" value="books"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="page-heading">
    <div>
        <h1>图书管理</h1>
        <p>分页查询、添加、弹窗编辑与删除馆藏图书信息</p>
    </div>
    <button type="button" class="layui-btn btn-brand" id="btn-add-book">
        <i class="layui-icon layui-icon-add-1"></i> 添加图书
    </button>
</div>

<div class="layui-card content-card">
    <div class="layui-card-header">
        <span>图书列表</span>
        <span class="muted">共 <c:out value="${pageResult.total}"/> 种图书</span>
    </div>
    <div class="layui-card-body">
        <div class="toolbar">
            <form action="${pageContext.request.contextPath}/books/list" method="get">
                <div class="layui-input-inline" style="width:260px;">
                    <input class="layui-input" type="text" name="keyword"
                           value="<c:out value='${keyword}'/>" placeholder="书名 / ISBN / 作者 / 出版社 / 分类">
                </div>
                <input type="hidden" name="limit" value="${pageResult.pageSize}">
                <button class="layui-btn layui-btn-primary" type="submit">
                    <i class="layui-icon layui-icon-search"></i> 查询
                </button>
                <c:if test="${not empty keyword}">
                    <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/books/list">重置</a>
                </c:if>
            </form>
        </div>

        <div class="table-wrap">
            <table class="layui-table">
                <thead>
                <tr>
                    <th style="width:65px;">编号</th>
                    <th>ISBN</th>
                    <th>书名</th>
                    <th>作者</th>
                    <th>出版社</th>
                    <th>分类</th>
                    <th style="width:72px;">总册数</th>
                    <th style="width:72px;">可借</th>
                    <th style="width:140px;">操作</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty pageResult.records}">
                        <tr>
                            <td class="empty-cell" colspan="9">暂无符合条件的图书数据</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="b" items="${pageResult.records}">
                            <tr>
                                <td><c:out value="${b.id}"/></td>
                                <td><c:out value="${not empty b.isbn ? b.isbn : '—'}"/></td>
                                <td><strong><c:out value="${b.title}"/></strong></td>
                                <td><c:out value="${b.author}"/></td>
                                <td><c:out value="${not empty b.publisher ? b.publisher : '—'}"/></td>
                                <td><c:out value="${not empty b.category ? b.category : '未分类'}"/></td>
                                <td><c:out value="${b.totalCopies}"/></td>
                                <td>
                                    <span class="copy-badge ${b.availableCopies == 0 ? 'zero' : ''}">
                                        <c:out value="${b.availableCopies}"/>
                                    </span>
                                </td>
                                <td>
                                    <div class="op-group">
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-normal btn-edit-book"
                                                data-id="${b.id}">编辑</button>
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-danger btn-del-book"
                                                data-id="${b.id}" data-title="<c:out value='${b.title}'/>">删除</button>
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
            <div id="book-pager"></div>
        </div>
    </div>
</div>

<!-- 隐藏删除表单 -->
<form id="delete-book-form" action="${pageContext.request.contextPath}/books/delete" method="post" style="display:none;">
    <input type="hidden" name="id" id="delete-book-id">
</form>

<!-- 添加/编辑图书弹窗模板 -->
<script type="text/html" id="book-form-tpl">
    <form class="layui-form modal-form" id="book-modal-form" method="post" action="">
        <input type="hidden" name="id" id="b-id">
        <div class="layui-form-item">
            <label class="layui-form-label">ISBN</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="isbn" id="b-isbn" maxlength="20" placeholder="例如 9787111213826">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label"><span style="color:#d9534f">*</span> 书名</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="title" id="b-title" required maxlength="200" placeholder="请输入书名">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label"><span style="color:#d9534f">*</span> 作者</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="author" id="b-author" required maxlength="100" placeholder="请输入作者">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">出版社</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="publisher" id="b-publisher" maxlength="100" placeholder="选填">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">出版日期</label>
            <div class="layui-input-block">
                <input class="layui-input" type="date" name="publishDate" id="b-publishDate">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">图书分类</label>
            <div class="layui-input-block">
                <input class="layui-input" type="text" name="category" id="b-category" maxlength="50" placeholder="例如 计算机 / 文学 / 历史">
            </div>
        </div>
        <div class="layui-row layui-col-space12">
            <div class="layui-col-xs6">
                <div class="layui-form-item">
                    <label class="layui-form-label"><span style="color:#d9534f">*</span> 总册数</label>
                    <div class="layui-input-block">
                        <input class="layui-input" type="number" min="0" name="totalCopies" id="b-totalCopies" required value="1">
                    </div>
                </div>
            </div>
            <div class="layui-col-xs6">
                <div class="layui-form-item">
                    <label class="layui-form-label"><span style="color:#d9534f">*</span> 可借册数</label>
                    <div class="layui-input-block">
                        <input class="layui-input" type="number" min="0" name="availableCopies" id="b-availableCopies" required value="1">
                    </div>
                </div>
            </div>
        </div>
        <div class="layui-form-item" style="text-align:right;margin-top:16px;margin-bottom:8px;">
            <button type="button" class="layui-btn layui-btn-primary" id="b-cancel-btn">取消</button>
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

        laypage.render({
            elem: 'book-pager',
            count: ${pageResult.total},
            curr: ${pageResult.page},
            limit: ${pageResult.pageSize},
            limits: [5, 10, 20, 50],
            layout: ['prev', 'page', 'next', 'limit', 'skip'],
            jump: function (obj, first) {
                if (!first) {
                    var url = ctx + '/books/list?page=' + obj.curr + '&limit=' + obj.limit;
                    if (keyword) {
                        url += '&keyword=' + encodeURIComponent(keyword);
                    }
                    window.location.href = url;
                }
            }
        });

        function openBookModal(mode, data) {
            var isEdit = mode === 'edit';
            var idx = layer.open({
                type: 1,
                title: isEdit ? '编辑图书信息' : '添加图书',
                area: ['540px', 'auto'],
                maxWidth: 560,
                content: document.getElementById('book-form-tpl').innerHTML,
                success: function (layero) {
                    var form = layero.find('#book-modal-form')[0];
                    form.action = ctx + (isEdit ? '/books/update' : '/books/add');
                    if (isEdit && data) {
                        layero.find('#b-id').val(data.id);
                        layero.find('#b-isbn').val(data.isbn || '');
                        layero.find('#b-title').val(data.title || '');
                        layero.find('#b-author').val(data.author || '');
                        layero.find('#b-publisher').val(data.publisher || '');
                        layero.find('#b-publishDate').val(data.publishDate || '');
                        layero.find('#b-category').val(data.category || '');
                        layero.find('#b-totalCopies').val(data.totalCopies != null ? data.totalCopies : 1);
                        layero.find('#b-availableCopies').val(data.availableCopies != null ? data.availableCopies : 1);
                    }
                    form.addEventListener('submit', function (e) {
                        var total = parseInt(layero.find('#b-totalCopies').val(), 10);
                        var avail = parseInt(layero.find('#b-availableCopies').val(), 10);
                        if (avail > total) {
                            e.preventDefault();
                            layer.msg('可借册数不能大于馆藏总册数', { icon: 2 });
                        }
                    });
                    layero.find('#b-cancel-btn').on('click', function () {
                        layer.close(idx);
                    });
                }
            });
        }

        document.getElementById('btn-add-book').addEventListener('click', function () {
            openBookModal('add', null);
        });

        document.querySelectorAll('.btn-edit-book').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                fetch(ctx + '/books/get?id=' + encodeURIComponent(id), {
                    headers: { 'X-Requested-With': 'XMLHttpRequest' }
                })
                    .then(function (r) { return r.json(); })
                    .then(function (res) {
                        if (res.ok && res.data) {
                            openBookModal('edit', res.data);
                        } else {
                            layer.msg(res.msg || '获取图书信息失败');
                        }
                    })
                    .catch(function () { layer.msg('请求失败，请稍后重试'); });
            });
        });

        document.querySelectorAll('.btn-del-book').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                var title = btn.getAttribute('data-title');
                layer.confirm('确定要删除图书《' + title + '》（编号 ' + id + '）吗？', {
                    icon: 3,
                    title: '删除确认'
                }, function (index) {
                    layer.close(index);
                    document.getElementById('delete-book-id').value = id;
                    document.getElementById('delete-book-form').submit();
                });
            });
        });
    });
</script>
</body>
</html>

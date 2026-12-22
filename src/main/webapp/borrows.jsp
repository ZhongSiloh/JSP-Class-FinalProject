<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty pageResult}">
    <c:redirect url="/borrows/list"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>借阅管理 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<c:set var="activeMenu" value="borrows"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="page-heading">
    <div>
        <h1>借阅管理</h1>
        <p>默认展示当前登录用户的借阅记录，支持购物车式选书借阅、快捷还书、弹窗编辑与删除</p>
    </div>
    <button type="button" class="layui-btn btn-brand" id="btn-new-borrow">
        <i class="layui-icon layui-icon-cart"></i> 新增借阅
    </button>
</div>

<div class="layui-card content-card">
    <div class="layui-card-header">
        <div style="display:flex;align-items:center;gap:14px;flex-wrap:wrap;">
            <span>借阅记录</span>
            <div class="scope-tabs">
                <a href="${pageContext.request.contextPath}/borrows/list?scope=mine"
                   class="${scope ne 'all' ? 'active' : ''}">我的借阅</a>
                <a href="${pageContext.request.contextPath}/borrows/list?scope=all"
                   class="${scope eq 'all' ? 'active' : ''}">全部借阅</a>
            </div>
        </div>
        <span class="muted">共 <c:out value="${pageResult.total}"/> 条记录</span>
    </div>
    <div class="layui-card-body">
        <div class="toolbar">
            <form action="${pageContext.request.contextPath}/borrows/list" method="get">
                <input type="hidden" name="scope" value="<c:out value='${scope}'/>">
                <input type="hidden" name="limit" value="${pageResult.pageSize}">
                <div class="layui-input-inline" style="width:230px;">
                    <input class="layui-input" type="text" name="keyword"
                           value="<c:out value='${keyword}'/>" placeholder="书名 / ISBN / 作者 / 读者">
                </div>
                <div class="layui-input-inline" style="width:130px;">
                    <select class="layui-input" name="status">
                        <option value="" ${empty status ? 'selected' : ''}>全部状态</option>
                        <option value="BORROWED" ${status eq 'BORROWED' ? 'selected' : ''}>借阅中</option>
                        <option value="RETURNED" ${status eq 'RETURNED' ? 'selected' : ''}>已归还</option>
                    </select>
                </div>
                <button class="layui-btn layui-btn-primary" type="submit">
                    <i class="layui-icon layui-icon-search"></i> 查询
                </button>
                <c:if test="${not empty keyword or not empty status}">
                    <a class="layui-btn layui-btn-primary"
                       href="${pageContext.request.contextPath}/borrows/list?scope=${scope}">重置</a>
                </c:if>
            </form>
        </div>

        <div class="table-wrap">
            <table class="layui-table">
                <thead>
                <tr>
                    <th style="width:72px;">编号</th>
                    <th>读者</th>
                    <th>图书</th>
                    <th>借阅时间</th>
                    <th>应还时间</th>
                    <th>归还时间</th>
                    <th style="width:88px;">状态</th>
                    <th style="width:190px;">操作</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty pageResult.records}">
                        <tr>
                            <td class="empty-cell" colspan="8">
                                暂无借阅记录，点击右上角「新增借阅」开始借书吧
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="br" items="${pageResult.records}">
                            <tr>
                                <td><c:out value="${br.id}"/></td>
                                <td>
                                    <c:out value="${br.readerNickname}"/>
                                    <span class="muted">（<c:out value="${br.readerUsername}"/>）</span>
                                </td>
                                <td>
                                    <strong><c:out value="${br.bookTitle}"/></strong>
                                    <c:if test="${not empty br.bookIsbn}">
                                        <div class="muted" style="font-size:12px;">ISBN: <c:out value="${br.bookIsbn}"/></div>
                                    </c:if>
                                </td>
                                <td><c:out value="${br.borrowTimeText}"/></td>
                                <td><c:out value="${not empty br.dueTimeText ? br.dueTimeText : '—'}"/></td>
                                <td><c:out value="${not empty br.returnTimeText ? br.returnTimeText : '—'}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${br.status eq 'RETURNED'}">
                                            <span class="status-tag status-returned">已归还</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="status-tag status-borrowed">借阅中</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="op-group">
                                        <c:if test="${br.status ne 'RETURNED'}">
                                            <button type="button" class="layui-btn layui-btn-xs btn-brand btn-return-borrow"
                                                    data-id="${br.id}" data-title="<c:out value='${br.bookTitle}'/>">还书</button>
                                        </c:if>
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-normal btn-edit-borrow"
                                                data-id="${br.id}">编辑</button>
                                        <button type="button" class="layui-btn layui-btn-xs layui-btn-danger btn-del-borrow"
                                                data-id="${br.id}" data-title="<c:out value='${br.bookTitle}'/>">删除</button>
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
            <div id="borrow-pager"></div>
        </div>
    </div>
</div>

<!-- 隐藏表单：快捷还书与删除 -->
<form id="return-borrow-form" action="${pageContext.request.contextPath}/borrows/return" method="post" style="display:none;">
    <input type="hidden" name="id" id="return-borrow-id">
</form>
<form id="delete-borrow-form" action="${pageContext.request.contextPath}/borrows/delete" method="post" style="display:none;">
    <input type="hidden" name="id" id="delete-borrow-id">
</form>

<!-- 编辑借阅记录弹窗模板 -->
<script type="text/html" id="borrow-edit-tpl">
    <form class="layui-form modal-form" id="borrow-edit-form" method="post"
          action="${pageContext.request.contextPath}/borrows/update">
        <input type="hidden" name="id" id="eb-id">
        <div class="layui-form-item">
            <label class="layui-form-label">图书信息</label>
            <div class="layui-input-block" style="padding-top:9px;">
                <strong id="eb-bookTitle"></strong>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">读者</label>
            <div class="layui-input-block" style="padding-top:9px;" id="eb-reader"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">借阅时间</label>
            <div class="layui-input-block" style="padding-top:9px;" id="eb-borrowTime"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">应还时间</label>
            <div class="layui-input-block">
                <input class="layui-input" type="datetime-local" name="dueTime" id="eb-dueTime">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">借阅状态</label>
            <div class="layui-input-block">
                <select class="layui-input" name="status" id="eb-status" style="display:block;">
                    <option value="BORROWED">借阅中</option>
                    <option value="RETURNED">已归还</option>
                </select>
            </div>
        </div>
        <div class="layui-form-item" id="eb-return-wrap">
            <label class="layui-form-label">归还时间</label>
            <div class="layui-input-block">
                <input class="layui-input" type="datetime-local" name="returnTime" id="eb-returnTime">
                <div class="form-hint">选择“已归还”时若留空则自动记录为当前时间</div>
            </div>
        </div>
        <div class="layui-form-item" style="text-align:right;margin-top:18px;margin-bottom:8px;">
            <button type="button" class="layui-btn layui-btn-primary" id="eb-cancel-btn">取消</button>
            <button type="submit" class="layui-btn btn-brand">保存修改</button>
        </div>
    </form>
</script>

<!-- 新增借阅弹窗模板（购物车式选书） -->
<script type="text/html" id="borrow-cart-tpl">
    <div class="borrow-modal-body">
        <div class="borrow-modal-search">
            <input class="layui-input" type="text" id="cart-search-input"
                   style="width:260px;" placeholder="搜索书名 / ISBN / 作者 / 分类">
            <button type="button" class="layui-btn layui-btn-primary" id="cart-search-btn">
                <i class="layui-icon layui-icon-search"></i> 搜索
            </button>
            <span class="muted" id="cart-total-info" style="margin-left:auto;"></span>
        </div>

        <div class="table-wrap" style="max-height:300px;overflow-y:auto;">
            <table class="layui-table" style="min-width:680px;">
                <thead>
                <tr>
                    <th style="width:46px;text-align:center;">
                        <input type="checkbox" id="cart-check-all" title="全选本页">
                    </th>
                    <th style="width:60px;">编号</th>
                    <th>书名</th>
                    <th>作者</th>
                    <th>分类</th>
                    <th>ISBN</th>
                    <th style="width:76px;">可借册数</th>
                </tr>
                </thead>
                <tbody id="cart-books-tbody">
                <tr><td class="empty-cell" colspan="7">加载中...</td></tr>
                </tbody>
            </table>
        </div>

        <div class="pager-bar" style="margin-top:10px;">
            <span class="muted" id="cart-page-info"></span>
            <div style="display:flex;gap:6px;">
                <button type="button" class="layui-btn layui-btn-xs layui-btn-primary" id="cart-prev-page">上一页</button>
                <button type="button" class="layui-btn layui-btn-xs layui-btn-primary" id="cart-next-page">下一页</button>
            </div>
        </div>

        <div class="cart-panel">
            <div class="cart-header">
                <div>
                    <i class="layui-icon layui-icon-cart" style="color:var(--brand);"></i>
                    <strong>已选图书清单：</strong>
                    <span id="cart-selected-count" style="color:var(--brand);font-weight:700;">0</span> 本
                </div>
                <div style="display:flex;align-items:center;gap:8px;">
                    <label for="cart-due-date" class="muted">应还日期</label>
                    <input class="layui-input" type="date" id="cart-due-date" style="width:155px;height:32px;">
                    <button type="button" class="layui-btn layui-btn-sm layui-btn-primary" id="cart-clear-btn">清空</button>
                    <button type="button" class="layui-btn layui-btn-sm btn-brand" id="cart-submit-btn" disabled>
                        借阅已选图书
                    </button>
                </div>
            </div>
            <div class="cart-tags" id="cart-selected-tags">
                <span class="muted">请在上方表格勾选要借阅的图书（支持跨页多选）</span>
            </div>
        </div>
    </div>
</script>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
<script>
    layui.use(['layer', 'laypage'], function () {
        var layer = layui.layer;
        var laypage = layui.laypage;
        var ctx = '${pageContext.request.contextPath}';
        var scope = '<c:out value="${scope}"/>';
        var keyword = '<c:out value="${keyword}"/>';
        var status = '<c:out value="${status}"/>';

        laypage.render({
            elem: 'borrow-pager',
            count: ${pageResult.total},
            curr: ${pageResult.page},
            limit: ${pageResult.pageSize},
            limits: [5, 10, 20, 50],
            layout: ['prev', 'page', 'next', 'limit', 'skip'],
            jump: function (obj, first) {
                if (!first) {
                    var url = ctx + '/borrows/list?scope=' + encodeURIComponent(scope)
                        + '&page=' + obj.curr + '&limit=' + obj.limit;
                    if (keyword) url += '&keyword=' + encodeURIComponent(keyword);
                    if (status) url += '&status=' + encodeURIComponent(status);
                    window.location.href = url;
                }
            }
        });

        function nowInputValue() {
            var d = new Date();
            var pad = function (n) { return String(n).padStart(2, '0'); };
            return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
                + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
        }

        function defaultDueDate() {
            var d = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000);
            var pad = function (n) { return String(n).padStart(2, '0'); };
            return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
        }

        function escapeHtml(str) {
            return String(str == null ? '' : str)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
        }

        // ========== 快捷还书 ==========
        document.querySelectorAll('.btn-return-borrow').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                var title = btn.getAttribute('data-title');
                layer.confirm('确认归还图书《' + title + '》吗？系统将自动更新归还时间与库存。', {
                    icon: 3,
                    title: '还书确认'
                }, function (index) {
                    layer.close(index);
                    document.getElementById('return-borrow-id').value = id;
                    document.getElementById('return-borrow-form').submit();
                });
            });
        });

        // ========== 删除借阅记录 ==========
        document.querySelectorAll('.btn-del-borrow').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                var title = btn.getAttribute('data-title');
                layer.confirm('确定要删除《' + title + '》的借阅记录（编号 ' + id + '）吗？若尚未归还将自动恢复图书库存。', {
                    icon: 3,
                    title: '删除确认'
                }, function (index) {
                    layer.close(index);
                    document.getElementById('delete-borrow-id').value = id;
                    document.getElementById('delete-borrow-form').submit();
                });
            });
        });

        // ========== 弹窗编辑借阅记录 ==========
        document.querySelectorAll('.btn-edit-borrow').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var id = btn.getAttribute('data-id');
                fetch(ctx + '/borrows/get?id=' + encodeURIComponent(id), {
                    headers: { 'X-Requested-With': 'XMLHttpRequest' }
                })
                    .then(function (r) { return r.json(); })
                    .then(function (res) {
                        if (!res.ok || !res.data) {
                            layer.msg(res.msg || '获取借阅记录失败');
                            return;
                        }
                        var d = res.data;
                        var idx = layer.open({
                            type: 1,
                            title: '编辑借阅记录',
                            area: ['500px', 'auto'],
                            maxWidth: 520,
                            content: document.getElementById('borrow-edit-tpl').innerHTML,
                            success: function (layero) {
                                layero.find('#eb-id').val(d.id);
                                layero.find('#eb-bookTitle').text(d.bookTitle || '');
                                layero.find('#eb-reader').text((d.readerNickname || '') + ' (' + (d.readerUsername || '') + ')');
                                layero.find('#eb-borrowTime').text(d.borrowTime || '');
                                layero.find('#eb-dueTime').val(d.dueTimeInput || '');
                                layero.find('#eb-status').val(d.status || 'BORROWED');
                                layero.find('#eb-returnTime').val(d.returnTimeInput || '');

                                function syncReturnInput() {
                                    var isReturned = layero.find('#eb-status').val() === 'RETURNED';
                                    layero.find('#eb-return-wrap').toggle(isReturned);
                                    if (isReturned && !layero.find('#eb-returnTime').val()) {
                                        layero.find('#eb-returnTime').val(nowInputValue());
                                    }
                                    if (!isReturned) {
                                        layero.find('#eb-returnTime').val('');
                                    }
                                }
                                layero.find('#eb-status').on('change', syncReturnInput);
                                syncReturnInput();

                                layero.find('#eb-cancel-btn').on('click', function () {
                                    layer.close(idx);
                                });
                            }
                        });
                    })
                    .catch(function () { layer.msg('请求失败，请稍后重试'); });
            });
        });

        // ========== 新增借阅（购物车式弹窗） ==========
        document.getElementById('btn-new-borrow').addEventListener('click', function () {
            var cart = new Map(); // bookId(string) -> book object
            var state = { page: 1, limit: 6, totalPages: 1, keyword: '', items: [] };

            var modalIdx = layer.open({
                type: 1,
                title: '新增借阅 · 选择可借阅图书',
                area: ['860px', 'auto'],
                maxWidth: 920,
                content: document.getElementById('borrow-cart-tpl').innerHTML,
                success: function (layero) {
                    var tbody = layero.find('#cart-books-tbody')[0];
                    var checkAll = layero.find('#cart-check-all')[0];
                    var searchInput = layero.find('#cart-search-input')[0];
                    var totalInfo = layero.find('#cart-total-info')[0];
                    var pageInfo = layero.find('#cart-page-info')[0];
                    var prevBtn = layero.find('#cart-prev-page')[0];
                    var nextBtn = layero.find('#cart-next-page')[0];
                    var countEl = layero.find('#cart-selected-count')[0];
                    var tagsEl = layero.find('#cart-selected-tags')[0];
                    var submitBtn = layero.find('#cart-submit-btn')[0];
                    var dueInput = layero.find('#cart-due-date')[0];
                    dueInput.value = defaultDueDate();

                    function renderCartPanel() {
                        countEl.textContent = String(cart.size);
                        submitBtn.disabled = cart.size === 0;
                        if (cart.size === 0) {
                            tagsEl.innerHTML = '<span class="muted">请在上方表格勾选要借阅的图书（支持跨页多选）</span>';
                            return;
                        }
                        var html = '';
                        cart.forEach(function (book, id) {
                            html += '<span class="cart-tag">'
                                + '《' + escapeHtml(book.title) + '》'
                                + '<button type="button" data-remove-id="' + escapeHtml(id) + '" title="移除">&times;</button>'
                                + '</span>';
                        });
                        tagsEl.innerHTML = html;
                        tagsEl.querySelectorAll('[data-remove-id]').forEach(function (btn) {
                            btn.addEventListener('click', function () {
                                var rid = btn.getAttribute('data-remove-id');
                                cart.delete(rid);
                                renderTable();
                                renderCartPanel();
                            });
                        });
                    }

                    function renderTable() {
                        if (!state.items.length) {
                            tbody.innerHTML = '<tr><td class="empty-cell" colspan="7">暂无可借阅的图书</td></tr>';
                            checkAll.checked = false;
                            return;
                        }
                        var html = '';
                        var allChecked = true;
                        state.items.forEach(function (b) {
                            var sid = String(b.id);
                            var checked = cart.has(sid);
                            if (!checked) allChecked = false;
                            html += '<tr>'
                                + '<td style="text-align:center;"><input type="checkbox" class="cart-row-cb" data-id="' + sid + '"' + (checked ? ' checked' : '') + '></td>'
                                + '<td>' + escapeHtml(b.id) + '</td>'
                                + '<td><strong>' + escapeHtml(b.title) + '</strong></td>'
                                + '<td>' + escapeHtml(b.author) + '</td>'
                                + '<td>' + escapeHtml(b.category || '未分类') + '</td>'
                                + '<td>' + escapeHtml(b.isbn || '—') + '</td>'
                                + '<td><span class="copy-badge">' + escapeHtml(b.availableCopies) + '</span></td>'
                                + '</tr>';
                        });
                        tbody.innerHTML = html;
                        checkAll.checked = allChecked;

                        tbody.querySelectorAll('.cart-row-cb').forEach(function (cb) {
                            cb.addEventListener('change', function () {
                                var sid = cb.getAttribute('data-id');
                                var book = state.items.find(function (x) { return String(x.id) === sid; });
                                if (cb.checked && book) {
                                    cart.set(sid, book);
                                } else {
                                    cart.delete(sid);
                                }
                                checkAll.checked = state.items.every(function (x) { return cart.has(String(x.id)); });
                                renderCartPanel();
                            });
                        });
                    }

                    function loadBooks() {
                        tbody.innerHTML = '<tr><td class="empty-cell" colspan="7">加载中...</td></tr>';
                        var url = ctx + '/books/available?page=' + state.page + '&limit=' + state.limit;
                        if (state.keyword) url += '&keyword=' + encodeURIComponent(state.keyword);
                        fetch(url, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                            .then(function (r) { return r.json(); })
                            .then(function (res) {
                                state.items = res.data || [];
                                state.page = res.page || 1;
                                state.totalPages = res.totalPages || 1;
                                totalInfo.textContent = '共 ' + (res.count || 0) + ' 种可借图书';
                                pageInfo.textContent = '第 ' + state.page + ' / ' + Math.max(1, state.totalPages) + ' 页';
                                prevBtn.disabled = state.page <= 1;
                                nextBtn.disabled = state.page >= state.totalPages;
                                renderTable();
                            })
                            .catch(function () {
                                tbody.innerHTML = '<tr><td class="empty-cell" colspan="7">加载可借图书失败，请重试</td></tr>';
                            });
                    }

                    checkAll.addEventListener('change', function () {
                        state.items.forEach(function (b) {
                            var sid = String(b.id);
                            if (checkAll.checked) {
                                cart.set(sid, b);
                            } else {
                                cart.delete(sid);
                            }
                        });
                        renderTable();
                        renderCartPanel();
                    });

                    layero.find('#cart-search-btn').on('click', function () {
                        state.keyword = searchInput.value.trim();
                        state.page = 1;
                        loadBooks();
                    });
                    searchInput.addEventListener('keydown', function (e) {
                        if (e.key === 'Enter') {
                            e.preventDefault();
                            state.keyword = searchInput.value.trim();
                            state.page = 1;
                            loadBooks();
                        }
                    });
                    prevBtn.addEventListener('click', function () {
                        if (state.page > 1) { state.page--; loadBooks(); }
                    });
                    nextBtn.addEventListener('click', function () {
                        if (state.page < state.totalPages) { state.page++; loadBooks(); }
                    });
                    layero.find('#cart-clear-btn').on('click', function () {
                        cart.clear();
                        renderTable();
                        renderCartPanel();
                    });

                    submitBtn.addEventListener('click', function () {
                        if (cart.size === 0) return;
                        submitBtn.disabled = true;
                        submitBtn.textContent = '提交中...';
                        var params = new URLSearchParams();
                        params.append('format', 'json');
                        params.append('bookIds', Array.from(cart.keys()).join(','));
                        if (dueInput.value) {
                            params.append('dueTime', dueInput.value);
                        }
                        fetch(ctx + '/borrows/add', {
                            method: 'POST',
                            headers: {
                                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
                                'X-Requested-With': 'XMLHttpRequest'
                            },
                            body: params.toString()
                        })
                            .then(function (r) { return r.json(); })
                            .then(function (res) {
                                if (res.ok) {
                                    layer.close(modalIdx);
                                    window.location.href = ctx + '/borrows/list?scope=' + encodeURIComponent(scope);
                                } else {
                                    submitBtn.disabled = false;
                                    submitBtn.textContent = '借阅已选图书';
                                    layer.msg(res.msg || '借阅失败', { icon: 2 });
                                }
                            })
                            .catch(function () {
                                submitBtn.disabled = false;
                                submitBtn.textContent = '借阅已选图书';
                                layer.msg('请求失败，请稍后重试', { icon: 2 });
                            });
                    });

                    loadBooks();
                }
            });
        });
    });
</script>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <style>
        :root {
            --page-bg: #f4f6fa;
            --brand: #3768d8;
            --text-muted: #8a94a6;
        }
        body { background: var(--page-bg); color: #263248; }
        .layui-layout-admin .layui-header { background: #fff; border-bottom: 1px solid #e8ebf1; }
        .layui-layout-admin .layui-logo { color: #263248; font-size: 16px; font-weight: 700; }
        .layui-layout-admin .layui-side { top: 60px; }
        .layui-layout-admin .layui-body { bottom: 42px; }
        .layui-layout-admin .layui-footer { background: #fff; border-top: 1px solid #e8ebf1; color: var(--text-muted); }
        .layui-layout-left, .layui-layout-right { background: transparent; }
        .layui-layout-admin .layui-header .layui-nav .layui-nav-item a { color: #536078; }
        .layui-layout-admin .layui-header .layui-nav .layui-nav-item a:hover { color: var(--brand); }
        .layui-layout-admin .layui-header .layui-nav .layui-this:after,
        .layui-layout-admin .layui-header .layui-nav-bar { background-color: var(--brand); }
        .brand-mark { display: inline-flex; width: 25px; height: 25px; margin-right: 8px; align-items: center; justify-content: center; border-radius: 7px; background: var(--brand); color: #fff; }
        .side-brand { padding: 18px 20px 10px; color: #aeb9ce; font-size: 12px; letter-spacing: 1px; }
        .layui-side { background: #202b3d !important; }
        .layui-side .layui-nav { background: transparent; }
        .layui-side .layui-nav .layui-nav-item a { color: #c4cede; }
        .layui-side .layui-nav .layui-nav-item a:hover { background: #2b3850; color: #fff; }
        .layui-side .layui-nav .layui-this, .layui-side .layui-nav .layui-this > a { background: #30466d !important; color: #fff !important; }
        .layui-side .layui-nav .layui-this:after { background: var(--brand); }
        .user-avatar { display: inline-flex; width: 29px; height: 29px; margin-right: 8px; align-items: center; justify-content: center; border-radius: 50%; background: #e8efff; color: var(--brand); }
        .page-wrap { padding: 24px; }
        .page-heading { display: flex; margin-bottom: 20px; align-items: center; justify-content: space-between; gap: 12px; }
        .page-heading h1 { margin: 0 0 6px; font-size: 22px; font-weight: 600; }
        .page-heading p, .muted { color: var(--text-muted); font-size: 13px; }
        .module-view { display: none; }
        .module-view.active { display: block; }
        .stat-card, .content-card { border: 1px solid #edf0f5; border-radius: 9px; box-shadow: 0 3px 14px rgba(34, 52, 83, .035); }
        .stat-card .layui-card-body { display: flex; min-height: 105px; align-items: center; justify-content: space-between; }
        .stat-label { color: var(--text-muted); font-size: 13px; }
        .stat-value { margin-top: 10px; color: #263248; font-size: 27px; font-weight: 600; }
        .stat-icon { display: flex; width: 46px; height: 46px; align-items: center; justify-content: center; border-radius: 12px; background: #edf2ff; color: var(--brand); font-size: 22px; }
        .content-card .layui-card-header { height: auto; min-height: 52px; padding: 16px 20px; font-weight: 600; }
        .content-card .layui-card-body { padding: 20px; }
        .toolbar { display: flex; flex-wrap: wrap; margin-bottom: 16px; align-items: center; justify-content: space-between; gap: 12px; }
        .toolbar form, .inline-fields { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
        .toolbar .layui-input-inline { margin: 0; }
        .table-wrap { overflow-x: auto; }
        .layui-table { min-width: 760px; margin: 0; }
        .layui-table th { background: #f7f8fb; color: #536078; font-weight: 600; }
        .empty-cell { padding: 42px 10px !important; color: var(--text-muted); text-align: center; }
        .status-tag { display: inline-block; padding: 3px 10px; border-radius: 20px; background: #fff4df; color: #bd7d15; font-size: 12px; }
        .prototype-note { margin-bottom: 16px; border: 0; border-left: 3px solid #91aaf0; background: #f0f4ff; color: #5a6e9a; }
        .quick-link { color: var(--brand); cursor: pointer; }
        @media (max-width: 767px) {
            .layui-layout-admin .layui-body { left: 0; }
            .page-wrap { padding: 16px 12px; }
            .page-heading { align-items: flex-start; }
            .layui-layout-admin .layui-logo { width: auto; padding: 0 12px; font-size: 14px; }
            .layui-layout-left { left: 145px; }
        }
    </style>
</head>
<body>
<div class="layui-layout layui-layout-admin">
    <div class="layui-header">
        <div class="layui-logo layui-hide-xs">
            <span class="brand-mark"><i class="layui-icon layui-icon-read"></i></span>图书借阅管理
        </div>
        <ul class="layui-nav layui-layout-left" lay-filter="top-nav">
            <li class="layui-nav-item layui-show-xs-inline-block layui-hide-sm" lay-header-event="menuLeft" lay-unselect>
                <a href="javascript:;"><i class="layui-icon layui-icon-spread-left"></i></a>
            </li>
            <li class="layui-nav-item layui-hide-xs"><a href="javascript:;" data-view="dashboard">工作台</a></li>
            <li class="layui-nav-item layui-hide-xs"><a href="javascript:;" data-view="books">图书管理</a></li>
            <li class="layui-nav-item layui-hide-xs"><a href="javascript:;" data-view="borrows">借阅管理</a></li>
        </ul>
        <ul class="layui-nav layui-layout-right">
            <li class="layui-nav-item layui-hide-xs">
                <a href="javascript:;"><span class="user-avatar"><i class="layui-icon layui-icon-user"></i></span>读者</a>
                <dl class="layui-nav-child">
                    <dd><a href="${pageContext.request.contextPath}/index.jsp">退出 / 返回登录</a></dd>
                </dl>
            </li>
            <li class="layui-nav-item" lay-header-event="menuRight" lay-unselect>
                <a href="javascript:;"><i class="layui-icon layui-icon-more-vertical"></i></a>
            </li>
        </ul>
    </div>

    <div class="layui-side layui-bg-black">
        <div class="layui-side-scroll">
            <div class="side-brand">管理菜单</div>
            <ul class="layui-nav layui-nav-tree" lay-filter="side-nav">
                <li class="layui-nav-item layui-this"><a href="javascript:;" data-view="dashboard"><i class="layui-icon layui-icon-home"></i>　工作台</a></li>
                <li class="layui-nav-item"><a href="javascript:;" data-view="readers"><i class="layui-icon layui-icon-user"></i>　读者管理</a></li>
                <li class="layui-nav-item"><a href="javascript:;" data-view="books"><i class="layui-icon layui-icon-read"></i>　图书管理</a></li>
                <li class="layui-nav-item"><a href="javascript:;" data-view="borrows"><i class="layui-icon layui-icon-log"></i>　借阅管理</a></li>
            </ul>
        </div>
    </div>

    <div class="layui-body">
        <main class="page-wrap">
            <section class="module-view active" id="view-dashboard">
                <div class="page-heading">
                    <div><h1>工作台</h1><p>图书信息借阅管理系统 · 管理概览</p></div>
                    <span class="muted"><i class="layui-icon layui-icon-date"></i> 今日</span>
                </div>
                <div class="layui-row layui-col-space16">
                    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3"><div class="layui-card stat-card"><div class="layui-card-body"><div><div class="stat-label">读者总数</div><div class="stat-value">—</div></div><div class="stat-icon"><i class="layui-icon layui-icon-user"></i></div></div></div></div>
                    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3"><div class="layui-card stat-card"><div class="layui-card-body"><div><div class="stat-label">馆藏图书</div><div class="stat-value">—</div></div><div class="stat-icon"><i class="layui-icon layui-icon-read"></i></div></div></div></div>
                    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3"><div class="layui-card stat-card"><div class="layui-card-body"><div><div class="stat-label">借阅中</div><div class="stat-value">—</div></div><div class="stat-icon"><i class="layui-icon layui-icon-log"></i></div></div></div></div>
                    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3"><div class="layui-card stat-card"><div class="layui-card-body"><div><div class="stat-label">可借册数</div><div class="stat-value">—</div></div><div class="stat-icon"><i class="layui-icon layui-icon-ok-circle"></i></div></div></div></div>
                </div>
                <div class="layui-row layui-col-space16" style="margin-top:8px">
                    <div class="layui-col-xs12 layui-col-md8">
                        <div class="layui-card content-card">
                            <div class="layui-card-header">系统功能</div>
                            <div class="layui-card-body">
                                <div class="layui-row layui-col-space16">
                                    <div class="layui-col-xs12 layui-col-sm4"><a class="quick-link" data-view="readers"><i class="layui-icon layui-icon-user"></i> 读者信息维护</a><p class="muted">读者资料的查询与管理</p></div>
                                    <div class="layui-col-xs12 layui-col-sm4"><a class="quick-link" data-view="books"><i class="layui-icon layui-icon-read"></i> 图书信息维护</a><p class="muted">馆藏书目与可借数量管理</p></div>
                                    <div class="layui-col-xs12 layui-col-sm4"><a class="quick-link" data-view="borrows"><i class="layui-icon layui-icon-log"></i> 借阅与归还</a><p class="muted">借阅记录及归还状态管理</p></div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="layui-col-xs12 layui-col-md4">
                        <div class="layui-card content-card">
                            <div class="layui-card-header">界面搭建说明</div>
                            <div class="layui-card-body muted">读者、图书与借阅模块的 Layui 页面样式已就绪。数据统计、分页及部分业务操作需后续接入对应 Servlet 和 DAO。</div>
                        </div>
                    </div>
                </div>
            </section>

            <section class="module-view" id="view-readers">
                <div class="page-heading"><div><h1>读者管理</h1><p>维护读者账号与联系信息</p></div><button class="layui-btn layui-btn-primary" data-demo-action><i class="layui-icon layui-icon-add-1"></i> 添加读者</button></div>
                <div class="layui-card content-card">
                    <div class="layui-card-header">读者列表</div>
                    <div class="layui-card-body">
                        <blockquote class="layui-elem-quote prototype-note">当前为界面样式预览，读者列表、分页和增删改操作尚未接入 Servlet。</blockquote>
                        <div class="toolbar">
                            <form class="demo-form">
                                <div class="layui-input-inline"><input class="layui-input" placeholder="用户名 / 昵称 / 联系方式"></div>
                                <button class="layui-btn layui-btn-primary" type="submit"><i class="layui-icon layui-icon-search"></i> 查询</button>
                            </form>
                            <span class="muted">共 — 位读者</span>
                        </div>
                        <div class="table-wrap"><table class="layui-table"><thead><tr><th>编号</th><th>用户名</th><th>昵称</th><th>真实姓名</th><th>联系电话</th><th>电子邮箱</th><th>操作</th></tr></thead><tbody><tr><td class="empty-cell" colspan="7">暂无读者数据</td></tr></tbody></table></div>
                    </div>
                </div>
            </section>

            <section class="module-view" id="view-books">
                <div class="page-heading"><div><h1>图书管理</h1><p>维护书目信息与馆藏数量</p></div><button class="layui-btn layui-btn-primary" data-demo-action><i class="layui-icon layui-icon-add-1"></i> 添加图书</button></div>
                <div class="layui-card content-card">
                    <div class="layui-card-header">图书列表</div>
                    <div class="layui-card-body">
                        <blockquote class="layui-elem-quote prototype-note">当前为界面样式预览，图书列表、分页和增删改操作尚未接入此页面。</blockquote>
                        <div class="toolbar">
                            <form class="demo-form">
                                <div class="layui-input-inline"><input class="layui-input" placeholder="书名 / ISBN / 作者"></div>
                                <button class="layui-btn layui-btn-primary" type="submit"><i class="layui-icon layui-icon-search"></i> 查询</button>
                            </form>
                            <span class="muted">共 — 种图书</span>
                        </div>
                        <div class="table-wrap"><table class="layui-table"><thead><tr><th>编号</th><th>ISBN</th><th>书名</th><th>作者</th><th>出版社</th><th>分类</th><th>馆藏</th><th>可借</th><th>操作</th></tr></thead><tbody><tr><td class="empty-cell" colspan="9">暂无图书数据</td></tr></tbody></table></div>
                    </div>
                </div>
            </section>

            <section class="module-view" id="view-borrows">
                <div class="page-heading"><div><h1>借阅管理</h1><p>办理借书、归还并跟踪借阅状态</p></div><button class="layui-btn layui-btn-primary" data-demo-action><i class="layui-icon layui-icon-add-1"></i> 新增借阅</button></div>
                <div class="layui-card content-card">
                    <div class="layui-card-header">借阅记录</div>
                    <div class="layui-card-body">
                        <blockquote class="layui-elem-quote prototype-note">当前为界面样式预览，借阅、归还、状态更新及分页尚未接入 Servlet。</blockquote>
                        <div class="toolbar">
                            <form class="demo-form">
                                <div class="layui-input-inline"><input class="layui-input" placeholder="读者 / 图书关键词"></div>
                                <div class="layui-input-inline"><select class="layui-input"><option value="">全部状态</option><option>借阅中</option><option>已归还</option></select></div>
                                <button class="layui-btn layui-btn-primary" type="submit"><i class="layui-icon layui-icon-search"></i> 查询</button>
                            </form>
                            <span class="muted">共 — 条记录</span>
                        </div>
                        <div class="table-wrap"><table class="layui-table"><thead><tr><th>借阅编号</th><th>读者</th><th>图书</th><th>借阅时间</th><th>应还时间</th><th>归还时间</th><th>状态</th><th>操作</th></tr></thead><tbody><tr><td class="empty-cell" colspan="8">暂无借阅记录</td></tr></tbody></table></div>
                    </div>
                </div>
            </section>
        </main>
    </div>
    <div class="layui-footer">图书信息借阅管理系统 <span style="float:right">Layui 管理界面</span></div>
</div>
<script src="${pageContext.request.contextPath}/resources/layui/layui.js"></script>
<script>
layui.use(['element', 'layer', 'util'], function () {
    var element = layui.element;
    var layer = layui.layer;
    var util = layui.util;

    function showView(name) {
        var target = document.getElementById('view-' + name);
        if (!target) return;
        document.querySelectorAll('.module-view').forEach(function (view) {
            view.classList.toggle('active', view === target);
        });
        document.querySelectorAll('[data-view]').forEach(function (link) {
            link.parentElement.classList.toggle('layui-this', link.getAttribute('data-view') === name);
        });
        window.scrollTo(0, 0);
    }

    document.querySelectorAll('[data-view]').forEach(function (link) {
        link.addEventListener('click', function () {
            showView(link.getAttribute('data-view'));
        });
    });
    document.querySelectorAll('[data-demo-action]').forEach(function (control) {
        control.addEventListener('click', function (event) {
            event.preventDefault();
            layer.msg('该模块目前为界面样式预览，业务功能尚未接入。');
        });
    });
    document.querySelectorAll('.demo-form').forEach(function (control) {
        control.addEventListener('submit', function (event) {
            event.preventDefault();
            layer.msg('该模块目前为界面样式预览，业务功能尚未接入。');
        });
    });

    util.event('lay-header-event', {
        menuLeft: function () {
            var side = document.querySelector('.layui-side');
            side.style.display = side.style.display === 'none' ? '' : 'none';
            document.querySelector('.layui-body').style.left = side.style.display === 'none' ? '0' : '';
        },
        menuRight: function () {
            layer.open({
                type: 1,
                title: '快捷入口',
                content: '<div style="padding:20px"><a href="' + '<%= request.getContextPath() %>' + '/index.jsp">返回登录页</a></div>',
                area: ['260px', '100%'],
                offset: 'rt',
                anim: 'slideLeft',
                shadeClose: true,
                scrollbar: false
            });
        }
    });
    element.render('nav');
});
</script>
</body>
</html>
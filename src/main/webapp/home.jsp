<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${empty stats}">
    <c:redirect url="/dashboard"/>
</c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>数据报表 - 图书信息借阅管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="page-heading">
    <div>
        <h1>数据报表</h1>
        <p>欢迎回来，<c:out value="${sessionScope.currentReader.nickname}"/>！以下为系统各模块实时统计概览。</p>
    </div>
    <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/books/list">
            <i class="layui-icon layui-icon-read"></i> 图书管理
        </a>
        <a class="layui-btn btn-brand" href="${pageContext.request.contextPath}/borrows/list">
            <i class="layui-icon layui-icon-add-1"></i> 去借阅 / 归还
        </a>
    </div>
</div>

<!-- 数据报表居中 Logo -->
<div style="text-align:center;margin:12px 0 24px;">
    <img src="${pageContext.request.contextPath}/images/1_logo_horizontal.png"
         alt="图书信息借阅管理系统"
         style="height:150px;width:auto;max-width:100%;display:inline-block;object-fit:contain;">
</div>

<!-- 核心指标卡片 -->
<div class="layui-row layui-col-space16">
    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3">
        <div class="layui-card stat-card">
            <div class="layui-card-body">
                <div>
                    <div class="stat-label">读者总数</div>
                    <div class="stat-value"><c:out value="${stats.readerCount}"/></div>
                    <div class="stat-sub">已注册读者账号</div>
                </div>
                <div class="stat-icon"><i class="layui-icon layui-icon-user"></i></div>
            </div>
        </div>
    </div>
    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3">
        <div class="layui-card stat-card">
            <div class="layui-card-body">
                <div>
                    <div class="stat-label">馆藏书目 / 总册数</div>
                    <div class="stat-value"><c:out value="${stats.bookTitleCount}"/></div>
                    <div class="stat-sub">合计馆藏 <c:out value="${stats.totalCopies}"/> 册</div>
                </div>
                <div class="stat-icon"><i class="layui-icon layui-icon-read"></i></div>
            </div>
        </div>
    </div>
    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3">
        <div class="layui-card stat-card">
            <div class="layui-card-body">
                <div>
                    <div class="stat-label">借阅中</div>
                    <div class="stat-value"><c:out value="${stats.activeBorrowCount}"/></div>
                    <div class="stat-sub">已归还 <c:out value="${stats.returnedBorrowCount}"/> 条</div>
                </div>
                <div class="stat-icon" style="background:#fff4df;color:#b7791f;"><i class="layui-icon layui-icon-log"></i></div>
            </div>
        </div>
    </div>
    <div class="layui-col-xs12 layui-col-sm6 layui-col-md3">
        <div class="layui-card stat-card">
            <div class="layui-card-body">
                <div>
                    <div class="stat-label">当前可借册数</div>
                    <div class="stat-value"><c:out value="${stats.availableCopies}"/></div>
                    <div class="stat-sub">占馆藏总数
                        <c:choose>
                            <c:when test="${stats.totalCopies > 0}">
                                <fmt:formatNumber value="${stats.availableCopies * 100.0 / stats.totalCopies}" maxFractionDigits="0"/>%
                            </c:when>
                            <c:otherwise>0%</c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="stat-icon" style="background:#e6f7ee;color:#1e8e5a;"><i class="layui-icon layui-icon-ok-circle"></i></div>
            </div>
        </div>
    </div>
</div>

<!-- ECharts 图表行 1 -->
<div class="layui-row layui-col-space16" style="margin-top:8px;">
    <div class="layui-col-xs12 layui-col-md8">
        <div class="layui-card content-card">
            <div class="layui-card-header">
                <span>图书分类馆藏与可借统计</span>
                <span class="muted">按分类展示总册数 / 可借册数</span>
            </div>
            <div class="layui-card-body">
                <div id="chart-category" class="chart-box"></div>
            </div>
        </div>
    </div>
    <div class="layui-col-xs12 layui-col-md4">
        <div class="layui-card content-card">
            <div class="layui-card-header">
                <span>借阅状态分布</span>
                <span class="muted">实时占比</span>
            </div>
            <div class="layui-card-body">
                <div id="chart-status" class="chart-box"></div>
            </div>
        </div>
    </div>
</div>

<!-- ECharts 图表行 2 -->
<div class="layui-row layui-col-space16" style="margin-top:8px;">
    <div class="layui-col-xs12 layui-col-md7">
        <div class="layui-card content-card">
            <div class="layui-card-header">
                <span>近 7 天借阅 / 归还趋势</span>
                <span class="muted">每日业务量</span>
            </div>
            <div class="layui-card-body">
                <div id="chart-trend" class="chart-box"></div>
            </div>
        </div>
    </div>
    <div class="layui-col-xs12 layui-col-md5">
        <div class="layui-card content-card">
            <div class="layui-card-header">
                <span>热门借阅图书 TOP 5</span>
                <span class="muted">按累计借阅次数</span>
            </div>
            <div class="layui-card-body">
                <div id="chart-top" class="chart-box"></div>
            </div>
        </div>
    </div>
</div>

<!-- 快捷入口 -->
<div class="layui-row layui-col-space16" style="margin-top:8px;">
    <div class="layui-col-xs12">
        <div class="layui-card content-card">
            <div class="layui-card-header">快捷入口</div>
            <div class="layui-card-body">
                <div class="layui-row layui-col-space16">
                    <div class="layui-col-xs12 layui-col-sm4">
                        <a class="quick-link" href="${pageContext.request.contextPath}/readers/list">
                            <i class="layui-icon layui-icon-user"></i> 读者信息管理
                        </a>
                        <p class="muted">分页查询、新增、弹窗编辑与删除读者档案</p>
                    </div>
                    <div class="layui-col-xs12 layui-col-sm4">
                        <a class="quick-link" href="${pageContext.request.contextPath}/books/list">
                            <i class="layui-icon layui-icon-read"></i> 图书信息管理
                        </a>
                        <p class="muted">分页查询、新增、弹窗编辑书目及馆藏可借数量</p>
                    </div>
                    <div class="layui-col-xs12 layui-col-sm4">
                        <a class="quick-link" href="${pageContext.request.contextPath}/borrows/list">
                            <i class="layui-icon layui-icon-log"></i> 借阅与归还管理
                        </a>
                        <p class="muted">默认展示我的借阅记录，支持购物车式批量借书与快捷还书</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>

<!-- 使用 ECharts 绘制统计图表 -->
<script src="https://cdn.jsdelivr.net/npm/echarts@5.5.0/dist/echarts.min.js"></script>
<script id="dashboard-stats-json" type="application/json">${statsJson}</script>
<script>
    (function () {
        var raw = document.getElementById('dashboard-stats-json').textContent;
        var stats = JSON.parse(raw);

        if (typeof echarts === 'undefined') {
            ['chart-category', 'chart-status', 'chart-trend', 'chart-top'].forEach(function (id) {
                var el = document.getElementById(id);
                if (el) {
                    el.innerHTML = '<div class="empty-cell">ECharts 脚本加载失败，请检查网络连接。</div>';
                }
            });
            return;
        }

        var charts = [];

        // 1. 图书分类馆藏统计
        var catChart = echarts.init(document.getElementById('chart-category'));
        catChart.setOption({
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            legend: { top: 0, right: 0 },
            grid: { left: 40, right: 20, top: 40, bottom: 32 },
            xAxis: {
                type: 'category',
                data: stats.categories.length ? stats.categories : ['暂无数据'],
                axisLabel: { color: '#536078' }
            },
            yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#edf0f5' } } },
            series: [
                {
                    name: '馆藏总册数',
                    type: 'bar',
                    barMaxWidth: 28,
                    itemStyle: { color: '#3768d8', borderRadius: [5, 5, 0, 0] },
                    data: stats.categoryTotals.length ? stats.categoryTotals : [0]
                },
                {
                    name: '可借册数',
                    type: 'bar',
                    barMaxWidth: 28,
                    itemStyle: { color: '#45b884', borderRadius: [5, 5, 0, 0] },
                    data: stats.categoryAvailable.length ? stats.categoryAvailable : [0]
                }
            ]
        });
        charts.push(catChart);

        // 2. 借阅状态分布
        var statusChart = echarts.init(document.getElementById('chart-status'));
        var totalBorrows = stats.activeBorrowCount + stats.returnedBorrowCount;
        statusChart.setOption({
            tooltip: { trigger: 'item', formatter: '{b}: {c} 条 ({d}%)' },
            legend: { bottom: 0, icon: 'circle' },
            series: [{
                name: '借阅状态',
                type: 'pie',
                radius: ['48%', '72%'],
                center: ['50%', '44%'],
                avoidLabelOverlap: true,
                itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
                label: { show: totalBorrows > 0, formatter: '{b}\n{c} 条' },
                data: totalBorrows > 0 ? [
                    { value: stats.activeBorrowCount, name: '借阅中', itemStyle: { color: '#e6a23c' } },
                    { value: stats.returnedBorrowCount, name: '已归还', itemStyle: { color: '#34b37a' } }
                ] : [
                    { value: 0, name: '暂无借阅记录', itemStyle: { color: '#d8dee9' } }
                ]
            }]
        });
        charts.push(statusChart);

        // 3. 近 7 天借阅/归还趋势
        var trendChart = echarts.init(document.getElementById('chart-trend'));
        trendChart.setOption({
            tooltip: { trigger: 'axis' },
            legend: { top: 0, right: 0 },
            grid: { left: 40, right: 20, top: 40, bottom: 32 },
            xAxis: { type: 'category', boundaryGap: false, data: stats.trendDates },
            yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#edf0f5' } } },
            series: [
                {
                    name: '借出',
                    type: 'line',
                    smooth: true,
                    itemStyle: { color: '#3768d8' },
                    areaStyle: { color: 'rgba(55,104,216,0.12)' },
                    data: stats.trendBorrows
                },
                {
                    name: '归还',
                    type: 'line',
                    smooth: true,
                    itemStyle: { color: '#34b37a' },
                    areaStyle: { color: 'rgba(52,179,122,0.12)' },
                    data: stats.trendReturns
                }
            ]
        });
        charts.push(trendChart);

        // 4. 热门借阅图书 TOP 5
        var topChart = echarts.init(document.getElementById('chart-top'));
        var topNames = stats.topBookNames.length ? stats.topBookNames.slice().reverse() : ['暂无借阅'];
        var topVals = stats.topBookCounts.length ? stats.topBookCounts.slice().reverse() : [0];
        topChart.setOption({
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { left: 110, right: 28, top: 20, bottom: 28 },
            xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#edf0f5' } } },
            yAxis: {
                type: 'category',
                data: topNames,
                axisLabel: {
                    width: 96,
                    overflow: 'truncate',
                    color: '#536078'
                }
            },
            series: [{
                name: '借阅次数',
                type: 'bar',
                barMaxWidth: 22,
                itemStyle: { color: '#6b8ef0', borderRadius: [0, 5, 5, 0] },
                data: topVals
            }]
        });
        charts.push(topChart);

        window.addEventListener('resize', function () {
            charts.forEach(function (c) { c.resize(); });
        });
    })();
</script>
</body>
</html>

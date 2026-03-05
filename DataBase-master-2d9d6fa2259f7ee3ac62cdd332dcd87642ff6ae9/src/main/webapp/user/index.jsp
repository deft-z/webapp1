<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="系统首页" scope="request"/>
<c:set var="currentPage" value="home" scope="request"/>
<c:set var="customCSS" value="index.css" scope="request"/>
<c:set var="customJS" value="index.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="card">
    <h2 class="card-title">欢迎使用商品管理系统</h2>
    <div class="dashboard-grid">
        <div class="dashboard-card">
            <div class="dashboard-icon">
                <svg viewBox="0 0 24 24" width="48" height="48">
                    <path fill="currentColor" d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/>
                </svg>
            </div>
            <h3>订单管理</h3>
            <p>查看和管理所有订单信息</p>
            <a href="${pageContext.request.contextPath}//sales" class="btn btn-primary">进入</a>
        </div>

        <div class="dashboard-card">
            <div class="dashboard-icon">
                <svg viewBox="0 0 24 24" width="48" height="48">
                    <path fill="currentColor" d="M20 6h-2.18c.11-.31.18-.65.18-1 0-1.66-1.34-3-3-3-1.05 0-1.96.54-2.5 1.35l-.5.67-.5-.68C10.96 2.54 10.05 2 9 2 7.34 2 6 3.34 6 5c0 .35.07.69.18 1H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-5-2c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM9 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm11 15H4v-2h16v2zm0-5H4V8h5.08L7 10.83 8.62 12 11 8.76l1-1.36 1 1.36L15.38 12 17 10.83 14.92 8H20v6z"/>
                </svg>
            </div>
            <h3>商品管理</h3>
            <p>管理商品信息和库存</p>
            <a href="${pageContext.request.contextPath}/products" class="btn btn-primary">进入</a>
        </div>

        <div class="dashboard-card">
            <div class="dashboard-icon">
                <svg viewBox="0 0 24 24" width="48" height="48">
                    <path fill="currentColor" d="M9 11H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2zm2-7h-1V2h-2v2H8V2H6v2H5c-1.11 0-1.99.9-1.99 2L3 20c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V9h14v11z"/>
                </svg>
            </div>
            <h3>统计报表</h3>
            <p>查看数据统计和报表</p>
            <a href="${pageContext.request.contextPath}/report/report.jsp" class="btn btn-primary">进入</a>
        </div>

        <div class="dashboard-card">
            <div class="dashboard-icon">
                <svg viewBox="0 0 24 24" width="48" height="48">
                    <path fill="currentColor" d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                </svg>
            </div>
            <h3>个人中心</h3>
            <p>查看和修改个人信息</p>
            <a href="${pageContext.request.contextPath}/profile" class="btn btn-primary">进入</a>
        </div>


    </div>
</div>

<div class="card">
    <h2 class="card-title">系统公告</h2>
    <div class="notice-list">
        <div class="notice-item">
            <span class="notice-date">2025-12-20</span>
            <span class="notice-content">系统将于本周末进行维护升级</span>
        </div>
        <div class="notice-item">
            <span class="notice-date">2025-12-19</span>
            <span class="notice-content">新增商品批量导入功能</span>
        </div>
        <div class="notice-item">
            <span class="notice-date">2025-12-18</span>
            <span class="notice-content">订单管理模块优化完成</span>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#2196F3">
    <title>${pageTitle != null ? pageTitle : '商品管理系统'}</title>
    <link rel="manifest" href="${pageContext.request.contextPath}/manifest.json">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <c:if test="${not empty customCSS}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/${customCSS}">
    </c:if>
</head>
<body>
    <header class="main-header">
        <div class="header-container">
            <div class="logo-section">
                <svg viewBox="0 0 24 24" width="32" height="32">
                    <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"></path>
                </svg>
                <h1>商品管理系统</h1>
            </div>
            
            <nav class="main-nav">
                <a href="${pageContext.request.contextPath}/user/index.jsp" class="${currentPage == 'home' ? 'active' : ''}">首页</a>
                <c:if test="${not empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/sales" class="${currentPage == 'order' ? 'active' : ''}">订单管理</a>
                    <a href="${pageContext.request.contextPath}/products" class="${currentPage == 'product' ? 'active' : ''}">商品管理</a>
                    <a href="${pageContext.request.contextPath}/report/report.jsp" class="${currentPage == 'report' ? 'active' : ''}">统计报表</a>
                    <a href="${pageContext.request.contextPath}/profile" class="${currentPage == 'profile' ? 'active' : ''}">个人中心</a>
                </c:if>
            </nav>
            
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <div class="user-section">
                        <span class="username">欢迎，${sessionScope.user.username}</span>
                        <a href="${pageContext.request.contextPath}/logout" class="logout-btn">退出</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="user-section">
                        <a href="${pageContext.request.contextPath}/user/login.jsp" class="btn btn-primary">登录</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </header>
    
    <main class="main-content">
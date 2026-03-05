<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#FF6B35">
    <title>${pageTitle != null ? pageTitle : '用户购物系统'}</title>
    <link rel="manifest" href="${pageContext.request.contextPath}/manifest.json">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <c:if test="${not empty customCSS}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/${customCSS}">
    </c:if>

</head>
<body>
<header class="main-header shopping-header">
    <div class="header-container">
        <div class="logo-section">
            <svg viewBox="0 0 24 24" width="32" height="32">
                <path fill="currentColor" d="M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z"/>

            </svg>
            <h1>购物商城</h1>
        </div>

        <nav class="main-nav shopping-nav">
            <a href="${pageContext.request.contextPath}/user/user_index.jsp" class="${currentPage == 'shopping' ? 'active' : ''}">首页</a>
            <a href="${pageContext.request.contextPath}/products?source=user" class="${currentPage == 'product' ? 'active' : ''}">全部商品</a>
            <c:if test="${not empty sessionScope.user}">
                <a href="${pageContext.request.contextPath}/order" class="${currentPage == 'order' ? 'active' : ''}">我的订单</a>
                <a href="${pageContext.request.contextPath}/cart" class="${currentPage == 'cart' ? 'active' : ''}">购物车</a>
                <a href="${pageContext.request.contextPath}/user/user_profile.jsp" class="${currentPage == 'profile' ? 'active' : ''}">个人中心</a>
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
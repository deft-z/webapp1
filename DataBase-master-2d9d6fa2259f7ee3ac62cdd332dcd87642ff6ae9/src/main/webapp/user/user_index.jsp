<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="用户购物系统" scope="request"/>
<c:set var="currentPage" value="shopping" scope="request"/>
<c:set var="customCSS" value="user_index.css" scope="request"/>

<%@ include file="/WEB-INF/common/header-shopping.jsp" %>

<div class="shopping-container">
    <div class="hero-section">
        <div class="hero-content">
            <h2>欢迎来到购物商城</h2>
            <p>发现优质商品，享受购物体验</p>
        </div>
    </div>

    <div class="features-section">
        <div class="features-grid">
            <div class="feature-card">
                <div class="feature-icon">
                    <svg viewBox="0 0 24 24" width="48" height="48">
                        <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z"/>
                    </svg>
                </div>
                <h3>全部商品</h3>
                <p>浏览所有优质商品</p>
                <a href="${pageContext.request.contextPath}/products" class="btn btn-primary">查看商品</a>
            </div>

            <div class="feature-card">
                <div class="feature-icon">
                    <svg viewBox="0 0 24 24" width="48" height="48">
                        <path fill="currentColor" d="M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z"/>
                    </svg>
                </div>
                <h3>我的订单</h3>
                <p>查看购买订单详情</p>
                <a href="${pageContext.request.contextPath}/order" class="btn btn-primary">我的订单</a>
            </div>

            <div class="feature-card">
                <div class="feature-icon">
                    <svg viewBox="0 0 24 24" width="48" height="48">
                        <path fill="currentColor" d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
                    </svg>
                </div>
                <h3>购物车</h3>
                <p>管理您的购物车商品</p>
                <a href="${pageContext.request.contextPath}/cart" class="btn btn-primary">购物车</a>
            </div>

            <div class="feature-card">
                <div class="feature-icon">
                    <svg viewBox="0 0 24 24" width="48" height="48">
                        <path fill="currentColor" d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                    </svg>
                </div>
                <h3>个人中心</h3>
                <p>管理个人信息和偏好</p>
                <a href="${pageContext.request.contextPath}/user/user_profile.jsp" class="btn btn-primary">个人中心</a>
            </div>
        </div>
    </div>
    <div class="info-section">
        <h2>服务保障</h2>
        <div class="info-grid">
            <div class="info-item">
                <h4>🚚 快速配送</h4>
                <p>订单确认后快速发货，全国配送</p>
            </div>
            <div class="info-item">
                <h4>💳 安全支付</h4>
                <p>多种支付方式，交易安全有保障</p>
            </div>
            <div class="info-item">
                <h4>📞 客服支持</h4>
                <p>7×24小时客服在线，随时为您服务</p>
            </div>
            <div class="info-item">
                <h4>🔄 退换保障</h4>
                <p>7天无理由退换，放心购物</p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>

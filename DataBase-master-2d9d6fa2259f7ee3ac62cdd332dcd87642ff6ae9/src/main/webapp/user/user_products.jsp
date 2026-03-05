<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="全部商品 - 购物商城" scope="request"/>
<c:set var="pageType" value="product" scope="request"/>
<c:set var="customCSS" value="user_products.css" scope="request"/>

<%@ include file="/WEB-INF/common/header-shopping.jsp" %>

<div class="products-container">
    <div class="products-header">
        <div class="header-info">
            <h2>全部商品</h2>
            <p>发现属于您的优质好物</p>
        </div>
        <form action="${pageContext.request.contextPath}/products" method="get" class="search-bar">
            <input type="hidden" name="action" value="search">
            <input type="text" name="keyword" placeholder="搜索商品名称..." value="${keyword}">
            <button type="submit" class="btn btn-primary">搜索</button>
        </form>
    </div>

    <div class="products-grid">
        <c:forEach var="product" items="${products}">
            <div class="product-card">
                <div class="product-info">
                    <div class="product-badge">热销</div>
                    <h3 class="product-name">${product.name}</h3>
                    <div class="product-meta">
                        <span class="product-stock">库存: ${product.number}</span>
                        <span class="product-id">编号: #${product.id}</span>
                    </div>
                    <p class="product-description">优质精选商品，品质保障，欢迎选购。享受极速配送服务。</p>
                </div>
                <div class="product-action">
                    <span class="product-price">¥ ${product.price}</span>
                    <a href="${pageContext.request.contextPath}/cart?action=add&productId=${product.id}" class="btn btn-primary add-to-cart">加入购物车</a>
                </div>
            </div>
        </c:forEach>
    </div>

    <c:if test="${empty products}">
        <div class="empty-state">
            <svg viewBox="0 0 24 24" width="64" height="64">
                <path fill="#ccc" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm4.59-12.42L10 14.17l-2.59-2.58L6 13l4 4 8-8-1.41-1.42z"/>
            </svg>
            <p>暂无商品信息</p>
        </div>
    </c:if>
    
    <!-- 分页控件 -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${currentPageNum > 1}">
                    <a href="${pageContext.request.contextPath}/products?page=${currentPageNum - 1}${not empty keyword ? '&action=search&keyword=' : ''}${keyword}" class="page-link">上一页</a>
                </c:when>
                <c:otherwise>
                    <span class="page-link disabled">上一页</span>
                </c:otherwise>
            </c:choose>
            
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:choose>
                    <c:when test="${i == currentPageNum}">
                        <span class="page-link current">${i}</span>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/products?page=${i}${not empty keyword ? '&action=search&keyword=' : ''}${keyword}" class="page-link">${i}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
            
            <c:choose>
                <c:when test="${currentPageNum < totalPages}">
                    <a href="${pageContext.request.contextPath}/products?page=${currentPageNum + 1}${not empty keyword ? '&action=search&keyword=' : ''}${keyword}" class="page-link">下一页</a>
                </c:when>
                <c:otherwise>
                    <span class="page-link disabled">下一页</span>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>
    
    <!-- 显示分页信息 -->
    <c:if test="${not empty products}">
        <div class="pagination-info">
            共 ${totalCount} 件商品，第 ${currentPageNum} / ${totalPages} 页
        </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
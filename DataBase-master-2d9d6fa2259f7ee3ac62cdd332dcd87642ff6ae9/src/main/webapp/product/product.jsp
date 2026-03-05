<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="商品管理" scope="request"/>
<c:set var="currentPage" value="product" scope="request"/>
<c:set var="customCSS" value="product.css" scope="request"/>
<c:set var="customJS" value="product.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="product-container">
    <div class="product-header">
        <h1>商品管理</h1>
    </div>

    <div class="search-section">
        <input type="text" id="product-search" placeholder="搜索商品..." class="search-input">
    </div>

    <c:choose>
        <c:when test="${empty products || products.size() == 0}">
            <div class="no-products">
                <p>暂无商品信息</p>
            </div>
        </c:when>
        <c:otherwise>
            <table class="product-table">
                <thead>
                <tr>
                    <th>商品ID</th>
                    <th>商品名称</th>
                    <th>价格</th>
                    <th>库存</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${products}" var="product">
                    <tr class="product-row">
                        <td class="product-id">${product.id}</td>
                        <td class="product-name">${product.name}</td>
                        <td class="product-price">¥${product.price}</td>
                        <td class="product-stock">${product.number}</td>
                        <td class="product-actions">
                            <a href="${pageContext.request.contextPath}/products?action=edit&id=${product.id}" class="btn btn-edit">编辑</a>
                            <a href="${pageContext.request.contextPath}/products?action=delete&id=${product.id}" class="btn btn-delete" onclick="return confirm('确定要删除商品 ${product.name} 吗？')">删除</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
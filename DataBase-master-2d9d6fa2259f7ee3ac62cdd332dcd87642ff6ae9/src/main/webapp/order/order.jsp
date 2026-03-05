<%--
  Created by IntelliJ IDEA.
  User: Mooncz
  Date: 2026/1/7
  Time: 00:17
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="销售记录管理" scope="request"/>
<c:set var="currentPage" value="sales" scope="request"/>
<c:set var="customCSS" value="order.css" scope="request"/>
<c:set var="customJS" value="order.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="sales-container">
    <div class="sales-header">
        <h1>销售记录管理</h1>
    </div>

    <div class="search-section">
        <input type="text" id="sales-search" placeholder="搜索销售记录..." class="search-input">
    </div>

    <c:choose>
        <c:when test="${empty sales || sales.size() == 0}">
            <div class="no-sales">
                <p>暂无销售记录</p>
            </div>
        </c:when>
        <c:otherwise>
            <table class="sales-table">
                <thead>
                <tr>
                    <th>销售ID</th>
                    <th>订单ID</th>
                    <th>商品名称</th>
                    <th>单价</th>
                    <th>数量</th>
                    <th>总价</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${sales}" var="sale">
                    <tr class="sales-row">
                        <td class="sales-id">${sale.saleId}</td>
                        <td class="sales-order-id">${sale.orderId}</td>
                        <td class="sales-product-name">${sale.productName}</td>
                        <td class="sales-price">¥ ${sale.price}</td>
                        <td class="sales-quantity">${sale.number}</td>
                        <td class="sales-total">¥ ${sale.total}</td>
                        <td class="sales-actions">
                            <button class="btn btn-view" data-sale-id="${sale.saleId}">查看</button>
                            <button class="btn btn-delete" data-sale-id="${sale.saleId}"
                                    data-sale-info="${sale.productName}">删除</button>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<!-- 查看销售记录详情的模态框 -->
<div id="saleDetailModal" class="modal" style="display: none;">
    <div class="modal-content">
        <div class="modal-header">
            <h3>销售记录详情</h3>
            <span class="close" id="closeModal">&times;</span>
        </div>
        <div class="modal-body" id="saleDetailContent">
            <!-- 销售记录详情将通过JavaScript动态加载 -->
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" id="closeModalBtn">关闭</button>
        </div>
    </div>
</div>

<script>
    // 为JavaScript提供上下文路径
    const contextPath = '${pageContext.request.contextPath}';
</script>

<%@ include file="/WEB-INF/common/footer.jsp" %>
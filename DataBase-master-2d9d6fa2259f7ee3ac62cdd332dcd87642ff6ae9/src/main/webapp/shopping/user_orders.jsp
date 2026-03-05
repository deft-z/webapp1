<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="我的订单 - 购物商城" scope="request"/>
<c:set var="currentPage" value="orders" scope="request"/>
<c:set var="customCSS" value="user_index.css" scope="request"/>

<%@ include file="/WEB-INF/common/header-shopping.jsp" %>

<div class="orders-container">
    <div class="orders-header">
        <h2>我的订单</h2>
        <p>查看和管理您的订单信息</p>
    </div>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty-orders">
                <svg viewBox="0 0 24 24" width="80" height="80">
                    <path fill="#ccc" d="M20 6h-2.18c.11-.31.18-.65.18-1 0-1.66-1.34-3-3-3-1.05 0-1.96.54-2.5 1.35l-.5.67-.5-.68C10.96 2.54 10.05 2 9 2 7.34 2 6 3.34 6 5c0 .35.07.69.18 1H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-5-2c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM9 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm11 15H4v-2h16v2zm0-5H4V8h5.08L7 10.83 8.62 12 11 8.76l1-1.36 1 1.36L15.38 12 17 10.83 14.92 8H20v6z"/>
                </svg>
                <h3>还没有订单</h3>
                <p>快去购物吧，开始您的购物旅程！</p>
                <a href="${pageContext.request.contextPath}/products" class="btn btn-primary">去购物</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="orders-table-wrapper">
                <table class="orders-table">
                    <thead>
                        <tr>
                            <th>订单号</th>
                            <th>订单金额</th>
                            <th>支付方式</th>
                            <th>下单时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="order" items="${orders}" varStatus="status">
                            <tr>
                                <td>#${order.orderId}</td>
                                <td>¥ <fmt:formatNumber value="${order.totalAmount}" type="number" pattern="0.00"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${order.paymentMethod == 'alipay'}">支付宝支付</c:when>
                                        <c:when test="${order.paymentMethod == 'wechat'}">微信支付</c:when>
                                        <c:when test="${order.paymentMethod == 'unionpay'}">银联卡支付</c:when>
                                        <c:otherwise>${order.paymentMethod}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${formattedDates[status.index]}</td>
                                <td>
                                    <button class="btn btn-small btn-primary" onclick="viewOrderDetail(${order.orderId})">查看详情</button>
                                    <button class="btn btn-small btn-danger" onclick="deleteOrder(${order.orderId})">删除记录</button>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- 订单详情弹窗 -->
<div id="orderDetailModal" class="order-detail-modal">
    <div class="modal-content">
        <div class="modal-header">
            <h3>订单详情</h3>
            <button class="close-btn" onclick="closeOrderDetail()">&times;</button>
        </div>
        <div class="modal-body" id="orderDetailContent">
            <!-- 详情内容将通过JavaScript加载 -->
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeOrderDetail()">关闭</button>
        </div>
    </div>
</div>

<style>
.orders-container {
    max-width: 1200px;
    margin: 40px auto;
    padding: 0 20px;
}

.orders-header {
    text-align: center;
    margin-bottom: 40px;
}

.orders-header h2 {
    font-size: 28px;
    color: #333;
    margin-bottom: 10px;
}

.orders-header p {
    color: #999;
    font-size: 14px;
}

.empty-orders {
    text-align: center;
    padding: 60px 20px;
}

.empty-orders svg {
    margin-bottom: 20px;
    opacity: 0.3;
}

.empty-orders h3 {
    font-size: 18px;
    color: #333;
    margin-bottom: 10px;
}

.empty-orders p {
    color: #999;
    margin-bottom: 30px;
}

.orders-table-wrapper {
    overflow-x: auto;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    border-radius: 4px;
}

.orders-table {
    width: 100%;
    border-collapse: collapse;
    background: white;
}

.orders-table thead {
    background: #f5f5f5;
    border-bottom: 2px solid #ddd;
}

.orders-table th {
    padding: 15px;
    text-align: left;
    font-weight: 600;
    color: #333;
    font-size: 14px;
}

.orders-table tbody tr {
    border-bottom: 1px solid #eee;
    transition: background 0.2s;
}

.orders-table tbody tr:hover {
    background: #f9f9f9;
}

.orders-table td {
    padding: 15px;
    color: #666;
    font-size: 14px;
}

.btn-small {
    padding: 6px 15px;
    font-size: 12px;
    border-radius: 3px;
    border: none;
    cursor: pointer;
    transition: all 0.3s;
    margin-right: 5px;
}

.btn-primary {
    background: #007bff;
    color: white;
}

.btn-primary:hover {
    background: #0056b3;
}

.btn-secondary {
    background: #6c757d;
    color: white;
}

.btn-secondary:hover {
    background: #545b62;
}

.btn-danger {
    background: #dc3545;
    color: white;
}

.btn-danger:hover {
    background: #c82333;
}

/* 弹窗样式 */
.order-detail-modal {
    display: none;
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    z-index: 1000;
    align-items: center;
    justify-content: center;
}

.order-detail-modal .modal-content {
    background: white;
    border-radius: 8px;
    width: 90%;
    max-width: 600px;
    max-height: 80vh;
    overflow-y: auto;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    border-bottom: 1px solid #eee;
}

.modal-header h3 {
    margin: 0;
    font-size: 18px;
    color: #333;
}

.close-btn {
    background: none;
    border: none;
    font-size: 28px;
    color: #999;
    cursor: pointer;
    padding: 0;
    width: 30px;
    height: 30px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.close-btn:hover {
    color: #333;
}

.modal-body {
    padding: 20px;
}

.order-info {
    margin-bottom: 20px;
    padding-bottom: 20px;
    border-bottom: 1px solid #eee;
}

.info-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    font-size: 14px;
}

.info-label {
    color: #999;
    font-weight: 600;
}

.info-value {
    color: #333;
}

.order-items {
    margin-bottom: 20px;
}

.order-items h4 {
    margin: 0 0 15px 0;
    color: #333;
    font-size: 14px;
}

.item-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 13px;
}

.item-table thead {
    background: #f5f5f5;
    border-bottom: 1px solid #ddd;
}

.item-table th {
    padding: 10px;
    text-align: left;
    font-weight: 600;
    color: #666;
}

.item-table td {
    padding: 10px;
    border-bottom: 1px solid #eee;
    color: #666;
}

.total-row {
    display: flex;
    justify-content: flex-end;
    margin-top: 15px;
    padding-top: 15px;
    border-top: 2px solid #eee;
    font-size: 16px;
    font-weight: 600;
    color: #333;
}

.total-row span:first-child {
    margin-right: 20px;
}

.total-amount {
    color: #ff6b6b;
    font-size: 18px;
}

.modal-footer {
    padding: 15px 20px;
    border-top: 1px solid #eee;
    text-align: right;
}

.modal-footer .btn {
    padding: 8px 20px;
    border-radius: 4px;
    border: none;
    cursor: pointer;
    font-size: 14px;
    transition: all 0.3s;
}

.btn {
    display: inline-block;
    padding: 10px 20px;
    border-radius: 4px;
    text-decoration: none;
    transition: all 0.3s;
    border: none;
    cursor: pointer;
}
</style>

<script>
/**
 * 查看订单详情
 */
function viewOrderDetail(orderId) {
    fetch('${pageContext.request.contextPath}/order?action=detail&orderId=' + orderId, {
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            const order = data.order;
            let html = '';
            
            html += '<div class="order-info">';
            html += '<div class="info-row"><span class="info-label">订单号：</span><span class="info-value">#' + order.orderId + '</span></div>';
            html += '<div class="info-row"><span class="info-label">支付方式：</span><span class="info-value">' + order.paymentMethod + '</span></div>';
            html += '<div class="info-row"><span class="info-label">下单时间：</span><span class="info-value">' + order.createdTime + '</span></div>';
            html += '</div>';
            
            html += '<div class="order-items">';
            html += '<h4>订单商品</h4>';
            html += '<table class="item-table">';
            html += '<thead><tr><th>商品名称</th><th>数量</th><th>单价</th><th>小计</th></tr></thead>';
            html += '<tbody>';
            
            order.items.forEach(item => {
                html += '<tr>';
                html += '<td>' + item.productName + '</td>';
                html += '<td>' + item.quantity + ' 件</td>';
                html += '<td>' + item.price + '</td>';
                html += '<td>' + item.total + '</td>';
                html += '</tr>';
            });
            
            html += '</tbody>';
            html += '</table>';
            html += '</div>';
            
            html += '<div class="total-row">';
            html += '<span>订单总额：</span>';
            html += '<span class="total-amount">' + order.totalAmount + '</span>';
            html += '</div>';
            
            document.getElementById('orderDetailContent').innerHTML = html;
            document.getElementById('orderDetailModal').style.display = 'flex';
        } else {
            alert(data.message || '获取订单详情失败');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        alert('系统错误，请稍后重试');
    });
}

/**
 * 关闭订单详情弹窗
 */
function closeOrderDetail() {
    document.getElementById('orderDetailModal').style.display = 'none';
}

// 点击背景关闭弹窗
document.addEventListener('click', function(event) {
    const modal = document.getElementById('orderDetailModal');
    if (event.target === modal) {
        closeOrderDetail();
    }
});

/**
 * 删除订单
 */
function deleteOrder(orderId) {
    if (confirm('确定要删除订单 #' + orderId + ' 吗？此操作不可撤销。')) {
        fetch('${pageContext.request.contextPath}/order?action=delete&orderId=' + orderId, {
            method: 'POST'
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                alert('订单删除成功');
                // 刷新页面以更新订单列表
                location.reload();
            } else {
                alert('删除失败: ' + data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('删除过程中出现错误');
        });
    }
}
</script>

<%@ include file="/WEB-INF/common/footer.jsp" %>
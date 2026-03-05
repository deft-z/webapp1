<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="我的购物车 - 购物商城" scope="request"/>
<c:set var="currentPage" value="cart" scope="request"/>
<c:set var="customCSS" value="cart.css" scope="request"/>

<%@ include file="/WEB-INF/common/header-shopping.jsp" %>

<div class="cart-container">
    <div class="cart-header">
        <h2>我的购物车</h2>
        <p>确认您选择的商品，开启愉快购物之旅</p>
    </div>

    <c:choose>
        <c:when test="${empty cartItems}">
            <div class="empty-cart">
                <svg viewBox="0 0 24 24" width="80" height="80">
                    <path fill="#ccc" d="M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49A1.003 1.003 0 0 0 20 4H5.21l-.94-2H1zm16 16c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z"/>
                </svg>
                <h3>购物车空空如也</h3>
                <p>快去挑选您心仪的商品吧！</p>
                <a href="${pageContext.request.contextPath}/products" class="btn btn-primary">去购物</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-content">
                <div class="cart-items">
                    <c:forEach var="entry" items="${cartItems}">
                        <div class="cart-item" id="item-${entry.key.id}" data-product-id="${entry.key.id}" data-price="${entry.key.price}" data-stock="${entry.key.number}">
                            <div class="item-info">
                                <h4 class="item-name">${entry.key.name}</h4>
                                <p class="item-price">单价：¥ <fmt:formatNumber value="${entry.key.price}" type="number" pattern="0.00"/></p>
                                <p class="item-stock" style="font-size: 0.85em; color: #888; margin-top: 5px;">库存：<span id="stock-val-${entry.key.id}">${entry.key.number}</span> 件</p>
                            </div>
                            <div class="item-quantity">
                                <div class="quantity-control">
                                    <button onclick="updateQty(${entry.key.id}, -1)" class="btn-qty">-</button>
                                    <span class="qty-val" id="qty-${entry.key.id}">${entry.value}</span>
                                    <button onclick="updateQty(${entry.key.id}, 1)" class="btn-qty">+</button>
                                </div>
                            </div>
                            <div class="item-subtotal">
                                <p>小计：¥ <span id="subtotal-${entry.key.id}"><fmt:formatNumber value="${entry.key.price * entry.value}" type="number" pattern="0.00"/></span></p>
                            </div>
                            <div class="item-remove">
                                <a href="javascript:void(0)" onclick="removeItem(${entry.key.id})" class="remove-link">删除</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>

                <div class="cart-summary">
                    <div class="summary-card">
                        <h3>订单摘要</h3>
                        <div class="summary-row">
                            <span>商品总数：</span>
                            <span>${cartItems.size()} 件</span>
                        </div>
                        <div class="summary-row total">
                            <span>合计金额：</span>
                            <span class="total-price">¥ <fmt:formatNumber value="${total}" type="number" pattern="0.00"/></span>
                        </div>
                        <button class="btn btn-primary btn-checkout" onclick="showCheckoutModal()">立即结算</button>
                        <a href="${pageContext.request.contextPath}/products" class="btn btn-secondary" onclick="saveCart()">继续购物</a>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- 结算确认小窗 -->
<div id="checkoutModal" class="checkout-modal">
    <div class="modal-content">
        <div class="modal-header">
            <h3>订单确认</h3>
        </div>
        <div class="modal-body">
            <p class="checkout-total-info">应付总额：<span id="modalTotalPrice">¥ 0.00</span></p>
            <p style="color: #666; margin-bottom: 10px;">请选择支付方式：</p>
            <div class="payment-options">
                <label class="payment-item">
                    <input type="radio" name="payment" value="alipay" checked>
                    <span class="payment-name">支付宝支付</span>
                </label>
                <label class="payment-item">
                    <input type="radio" name="payment" value="wechat">
                    <span class="payment-name">微信支付</span>
                </label>
                <label class="payment-item">
                    <input type="radio" name="payment" value="unionpay">
                    <span class="payment-name">银联卡支付</span>
                </label>
            </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-secondary" onclick="closeCheckoutModal()">取消</button>
            <button class="btn btn-primary" onclick="confirmPayment()">确认支付</button>
        </div>
    </div>
</div>

<script>
/**
 * 显示结算弹窗
 */
function showCheckoutModal() {
    // 先检查库存
    fetch(`${pageContext.request.contextPath}/cart?action=checkStock`, {
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // 库存足够，显示弹窗
            const total = document.querySelector('.total-price').innerText;
            document.getElementById('modalTotalPrice').innerText = total;
            document.getElementById('checkoutModal').style.display = 'flex';
        } else {
            // 库存不足或其他错误
            if (data.insufficient) {
                alert('商品「' + data.name + '」库存不足！\n当前库存仅剩：' + data.remaining + ' 件\n请调整购买数量后再结算。');
            } else {
                alert(data.message || '结算失败，请稍后重试');
            }
        }
    })
    .catch(error => {
        console.error('Check stock failed:', error);
        alert('系统繁忙，请稍后重试');
    });
}
window.addEventListener('pageshow', function(event) {
    // 如果页面是从浏览器缓存中读取的（比如点击后退按钮回来），则强制刷新
    if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
        window.location.reload();
    }
});

/**
 * 关闭结算弹窗
 */
function closeCheckoutModal() {
    document.getElementById('checkoutModal').style.display = 'none';
}

/**
 * 确认支付
 */
function confirmPayment() {
    const selectedPaymentValue = document.querySelector('input[name="payment"]:checked').value;
    const selectedPaymentName = document.querySelector('input[name="payment"]:checked').nextElementSibling.innerText;
    const total = document.getElementById('modalTotalPrice').innerText;
    
    // 向后端发送结算请求、创建订单、清空购物车
    const checkoutUrl = '${pageContext.request.contextPath}/cart?action=checkout&paymentMethod=' + selectedPaymentValue;
    fetch(checkoutUrl, {
        method: 'POST',
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            alert('支付成功！\n支付方式：' + selectedPaymentName + '\n支付金额：' + total + '\n\n订单已成，感谢您的有业！');
            closeCheckoutModal();
            // 跳转到订单页面或首页
            const homeUrl = '${pageContext.request.contextPath}/cart';
            setTimeout(() => {
                window.location.href = homeUrl;
            }, 1000);
        } else {
            alert('支付失败：' + (data.message || '未知错误'));
        }
    })
    .catch(error => {
        console.error('Checkout failed:', error);
        alert('系统错误，请稍后重试');
    });
}

/**
 * 更新商品数量
 */
function updateQty(productId, delta) {
    const qtyElement = document.getElementById('qty-' + productId);
    const itemElement = document.getElementById('item-' + productId);
    if (!qtyElement || !itemElement) return;

    let currentQty = parseInt(qtyElement.innerText);
    let stock = parseInt(itemElement.dataset.stock);
    let newQty = currentQty + delta;

    // 检查库存上限
    if (delta > 0 && newQty > stock) {
        alert('抱歉，该商品库存不足！最多只能购买 ' + stock + ' 件。');
        return;
    }

    if (newQty <= 0) {
        if (confirm('确定要从购物车中删除该商品吗？')) {
            removeItem(productId);
        }
        return;
    }

    // 使用字符串拼接避免 JSP EL 表达式解析错误
    const url = '${pageContext.request.contextPath}/cart?action=update&productId=' + productId +
        '&quantity=' + newQty + '&t=' + new Date().getTime();

    fetch(url, {
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    })
    .then(response => {
        if (!response.ok) throw new Error('Network response was not ok');
        return response.json();
    })
    .then(data => {
        if (data.success) {
            // 更新 UI
            qtyElement.innerText = newQty;
            updateItemSubtotal(productId, newQty);
            updateCartSummary();
        }
    })
    .catch(error => {
        console.error('Update quantity failed:', error);
    });
}

/**
 * 删除商品
 */
function removeItem(productId) {
    const url = '${pageContext.request.contextPath}/cart?action=remove&productId=' + productId;
    
    fetch(url, {
        headers: {
            'X-Requested-With': 'XMLHttpRequest'
        }
    })
    .then(response => {
        if (!response.ok) throw new Error('Network response was not ok');
        return response.json();
    })
    .then(data => {
        if (data.success) {
            const itemElement = document.getElementById('item-' + productId);
            if (itemElement) {
                itemElement.remove();
                updateCartSummary();
                
                // 如果购物车空了，刷新页面显示空状态
                if (document.querySelectorAll('.cart-item').length === 0) {
                    location.reload();
                }
            }
        }
    })
    .catch(error => {
        console.error('Remove item failed:', error);
    });
}

/**
 * 更新小计
 */
function updateItemSubtotal(productId, quantity) {
    const itemElement = document.getElementById('item-' + productId);
    const price = parseFloat(itemElement.dataset.price);
    const subtotal = price * quantity;
    document.getElementById('subtotal-' + productId).innerText = subtotal.toFixed(2);
}

/**
 * 更新购物车总摘要
 */
function updateCartSummary() {
    let total = 0;
    let count = 0;
    const items = document.querySelectorAll('.cart-item');
    
    items.forEach(item => {
        const price = parseFloat(item.dataset.price);
        const qty = parseInt(item.querySelector('.qty-val').innerText);
        total += price * qty;
        count++;
    });
    
    document.querySelector('.total-price').innerText = '¥ ' + total.toFixed(2);
    // 更新商品总数显示（如果有的话）
    const countElement = document.querySelector('.summary-row span:last-child');
    if (countElement && countElement.innerText.includes('件')) {
        countElement.innerText = count + ' 件';
    }
}

/**
 * 保存购物车到数据库
 */
function saveCart() {
    // 同步发送保存请求
    fetch(`${pageContext.request.contextPath}/cart?action=save`, {
        method: 'POST',
        headers: {
            'X-Requested-With': 'XMLHttpRequest'
        }
    }).then(() => {
        console.log('Cart saved to database');
    });
}

/**
 * 页面离开时自动保存购物车
 */
window.addEventListener('beforeunload', function() {
    // 使用 sendBeacon 确保在页面关闭时也能发送请求
    const url = `${pageContext.request.contextPath}/cart?action=save`;
    navigator.sendBeacon(url);
});

// 处理可见性变化（移动端更可靠）
document.addEventListener('visibilitychange', function() {
    if (document.visibilityState === 'hidden') {
        const url = `${pageContext.request.contextPath}/cart?action=save`;
        navigator.sendBeacon(url);
    }
});
</script>

<%@ include file="/WEB-INF/common/footer.jsp" %>

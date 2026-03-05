// 订单管理页面JavaScript
document.addEventListener('DOMContentLoaded', function() {
    // 搜索功能
    const searchInput = document.getElementById('sales-search');
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            const searchTerm = this.value.toLowerCase();
            const salesRows = document.querySelectorAll('.sales-row');

            salesRows.forEach(row => {
                const saleId = row.querySelector('.sales-id').textContent.toLowerCase();
                const orderId = row.querySelector('.sales-order-id').textContent.toLowerCase();
                const productName = row.querySelector('.sales-product-name').textContent.toLowerCase();

                if (saleId.includes(searchTerm) || orderId.includes(searchTerm) || productName.includes(searchTerm)) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }

    // 删除按钮事件处理
    const deleteButtons = document.querySelectorAll('.btn-delete');
    deleteButtons.forEach(button => {
        button.addEventListener('click', function() {
            const saleId = this.getAttribute('data-sale-id');
            const saleInfo = this.getAttribute('data-sale-info');

            if (confirm(`确定要删除销售记录 "${saleInfo}" 吗？`)) {
                deleteSale(saleId);
            }
        });
    });

    // 查看按钮事件处理
    const viewButtons = document.querySelectorAll('.btn-view');
    viewButtons.forEach(button => {
        button.addEventListener('click', function() {
            const saleId = this.getAttribute('data-sale-id');
            viewSaleDetail(saleId);
        });
    });

    // 模态框关闭功能
    const modal = document.getElementById('saleDetailModal');
    const closeModal = document.getElementById('closeModal');
    const closeModalBtn = document.getElementById('closeModalBtn');

    closeModal.addEventListener('click', function() {
        modal.style.display = 'none';
    });

    closeModalBtn.addEventListener('click', function() {
        modal.style.display = 'none';
    });

    // 点击模态框外部关闭
    window.addEventListener('click', function(event) {
        if (event.target === modal) {
            modal.style.display = 'none';
        }
    });
});

// 删除销售记录
function deleteSale(saleId) {
    fetch(`${contextPath}/sales?action=delete&saleId=${saleId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        }
    })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                alert('删除成功');
                // 刷新页面
                location.reload();
            } else {
                alert('删除失败: ' + data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('删除失败，请重试');
        });
}

// 查看销售记录详情
function viewSaleDetail(saleId) {
    // 显示加载状态
    const modal = document.getElementById('saleDetailModal');
    const content = document.getElementById('saleDetailContent');
    content.innerHTML = '<p>正在加载...</p>';
    modal.style.display = 'block';

    // 从服务器获取销售记录详情
    fetch(`${contextPath}/sales?action=getDetail&saleId=${saleId}`, {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
        }
    })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                // 构建销售记录详情HTML
                const sale = data.sale;
                let detailHTML = `
                <div class="detail-item">
                    <label>销售ID:</label>
                    <span>${sale.saleId}</span>
                </div>
                <div class="detail-item">
                    <label>订单ID:</label>
                    <span>${sale.orderId}</span>
                </div>
                <div class="detail-item">
                    <label>商品名称:</label>
                    <span>${sale.productName}</span>
                </div>
                <div class="detail-item">
                    <label>单价:</label>
                    <span>¥ ${sale.price}</span>
                </div>
                <div class="detail-item">
                    <label>数量:</label>
                    <span>${sale.number}</span>
                </div>
                <div class="detail-item">
                    <label>总价:</label>
                    <span>¥ ${sale.total}</span>
                </div>
                <div class="detail-item">
                    <label>用户名:</label>
                    <span>${sale.username}</span>
                </div>
                <div class="detail-item">
                    <label>销售日期:</label>
                    <span>${sale.sDate}</span>
                </div>
            `;
                content.innerHTML = detailHTML;
            } else {
                content.innerHTML = `<p>获取销售记录详情失败: ${data.message}</p>`;
            }
        })
        .catch(error => {
            console.error('Error:', error);
            content.innerHTML = '<p>获取销售记录详情失败，请重试</p>';
        });
}
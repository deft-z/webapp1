document.addEventListener('DOMContentLoaded', function() {
    // 删除确认功能
    const deleteButtons = document.querySelectorAll('.btn-delete');
    deleteButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            const productName = this.closest('tr').querySelector('.product-name').textContent;
            if (!confirm(`确定要删除商品 "${productName}" 吗？`)) {
                e.preventDefault();
            }
        });
    });

    // 搜索功能
    const searchInput = document.getElementById('product-search');
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            const searchTerm = this.value.toLowerCase();
            const productRows = document.querySelectorAll('.product-row');

            productRows.forEach(row => {
                const productName = row.querySelector('.product-name').textContent.toLowerCase();

                if (productName.includes(searchTerm)) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }

    // 添加商品功能
    const addProductBtn = document.querySelector('.add-product-btn');
    if (addProductBtn) {
        addProductBtn.addEventListener('click', function(e) {
            e.preventDefault();
            // 这里可以跳转到添加商品页面或显示模态框
            alert('添加商品功能待实现');
        });
    }

    // 检查URL参数，如果有refresh=true，则刷新页面以确保显示最新数据
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('refresh') === 'true') {
        // 从URL中移除refresh参数并刷新页面
        urlParams.delete('refresh');
        const newUrl = window.location.pathname + '?' + urlParams.toString() + '&t=' + new Date().getTime();
        window.location.href = newUrl;
    }
});

// 价格格式化函数
function formatCurrency(amount) {
    return '¥' + parseFloat(amount).toFixed(2);
}
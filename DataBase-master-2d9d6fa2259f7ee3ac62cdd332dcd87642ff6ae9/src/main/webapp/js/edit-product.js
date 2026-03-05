document.addEventListener('DOMContentLoaded', function() {
    // 表单验证功能
    const productForm = document.querySelector('.product-form');
    if (productForm) {
        productForm.addEventListener('submit', function(e) {
            const name = document.getElementById('name').value.trim();
            const number = document.getElementById('number').value;
            const price = document.getElementById('price').value;

            if (!name) {
                alert('请输入商品名称');
                e.preventDefault();
                return false;
            }

            if (number < 0) {
                alert('库存不能为负数');
                e.preventDefault();
                return false;
            }

            if (price < 0) {
                alert('价格不能为负数');
                e.preventDefault();
                return false;
            }
        });
    }

    // 表单提交后强制刷新父页面（如果在弹窗或iframe中）
    if (window.location.href.indexOf('action=update') !== -1) {
        // 如果是更新操作后的页面，可以添加一些提示
    }
});

// 价格格式化函数
function formatCurrency(amount) {
    return '¥' + parseFloat(amount).toFixed(2);
}

// 页面刷新函数
function refreshPage() {
    window.location.href = window.location.pathname + '?t=' + new Date().getTime();
}

// 在页面加载完成后，如果有特定参数，可以执行刷新
window.addEventListener('load', function() {
    // 检查是否需要刷新页面以获取最新数据
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('refresh') === 'true') {
        // 如果URL中有refresh=true参数，则稍后刷新页面
        setTimeout(function() {
            refreshPage();
        }, 100);
    }
});
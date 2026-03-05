// 注册页面专用 JavaScript

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 表单验证
    const registerForm = document.querySelector('.register-form');
    if (registerForm) {
        registerForm.addEventListener('submit', function(e) {
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
                e.preventDefault();
                alert('两次输入的密码不一致，请重新输入！');
                return false;
            }
            
            if (password.length < 6) {
                e.preventDefault();
                alert('密码长度不能少于6位！');
                return false;
            }
        });
    }
});
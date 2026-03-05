// 登录页面专用 JavaScript

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 记住我功能
    const rememberCheckbox = document.getElementById('remember');
    const usernameInput = document.getElementById('username');
    
    if (rememberCheckbox && usernameInput) {
        // 页面加载时检查是否有保存的用户名
        const savedUsername = localStorage.getItem('rememberedUsername');
        if (savedUsername) {
            usernameInput.value = savedUsername;
            rememberCheckbox.checked = true;
        }
        
        // 表单提交时处理记住我功能
        const loginForm = document.querySelector('.login-form');
        if (loginForm) {
            loginForm.addEventListener('submit', function() {
                if (rememberCheckbox.checked) {
                    localStorage.setItem('rememberedUsername', usernameInput.value);
                } else {
                    localStorage.removeItem('rememberedUsername');
                }
            });
        }
    }
});
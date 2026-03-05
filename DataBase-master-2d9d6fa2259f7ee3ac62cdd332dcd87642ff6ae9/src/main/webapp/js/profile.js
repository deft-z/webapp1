// 个人中心页面 JavaScript

document.addEventListener('DOMContentLoaded', function() {
    // 菜单切换功能
    initMenuSwitch();

    // 密码显示/隐藏功能
    initPasswordToggle();

    // 表单验证
    initFormValidation();

    // 自动消失提示消息
    autoHideMessages();

    // 如果存在密码错误或成功消息，自动切换到密码修改部分
    autoSwitchToPasswordSection();
});

// 菜单切换
function initMenuSwitch() {
    const menuItems = document.querySelectorAll('.menu-item');
    const contentSections = document.querySelectorAll('.content-section');

    menuItems.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();

            // 移除所有active状态
            menuItems.forEach(menu => menu.classList.remove('active'));
            contentSections.forEach(section => section.classList.remove('active'));

            // 添加active状态到当前项
            this.classList.add('active');

            // 显示对应的内容区域
            const sectionId = this.getAttribute('data-section') + '-section';
            const targetSection = document.getElementById(sectionId);
            if (targetSection) {
                targetSection.classList.add('active');
            }
        });
    });
}

// 密码显示/隐藏切换
function initPasswordToggle() {
    const toggleButtons = document.querySelectorAll('.toggle-password');

    toggleButtons.forEach(button => {
        button.addEventListener('click', function() {
            const targetId = this.getAttribute('data-target');
            const input = document.getElementById(targetId);

            if (input) {
                if (input.type === 'password') {
                    input.type = 'text';
                    this.innerHTML = `
                        <svg class="eye-icon" viewBox="0 0 24 24" width="20" height="20">
                            <path fill="currentColor" d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
                        </svg>
                    `;
                } else {
                    input.type = 'password';
                    this.innerHTML = `
                        <svg class="eye-icon" viewBox="0 0 24 24" width="20" height="20">
                            <path fill="currentColor" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
                        </svg>
                    `;
                }
            }
        });
    });
}

// 表单验证
function initFormValidation() {
    // 密码修改表单验证
    const passwordForm = document.querySelector('.password-form');
    if (passwordForm) {
        passwordForm.addEventListener('submit', function(e) {
            const newPassword = document.getElementById('newPassword').value;
            const confirmPassword = document.getElementById('confirmPassword').value;

            if (newPassword !== confirmPassword) {
                e.preventDefault();
                showError('两次输入的新密码不一致');
                return false;
            }

            if (newPassword.length < 6) {
                e.preventDefault();
                showError('新密码长度不能少于6位');
                return false;
            }
        });

        // 实时密码匹配验证
        const newPasswordInput = document.getElementById('newPassword');
        const confirmPasswordInput = document.getElementById('confirmPassword');

        if (newPasswordInput && confirmPasswordInput) {
            confirmPasswordInput.addEventListener('input', function() {
                if (this.value && newPasswordInput.value !== this.value) {
                    this.setCustomValidity('两次输入的密码不一致');
                    this.style.borderColor = '#e74c3c';
                } else {
                    this.setCustomValidity('');
                    this.style.borderColor = '#e0e0e0';
                }
            });
        }
    }
}

// 显示错误消息
function showError(message) {
    // 移除现有的错误消息
    const existingError = document.querySelector('.temp-error-message');
    if (existingError) {
        existingError.remove();
    }

    // 创建新的错误消息
    const errorDiv = document.createElement('div');
    errorDiv.className = 'message error-message temp-error-message';
    errorDiv.innerHTML = `
        <svg viewBox="0 0 24 24" width="20" height="20">
            <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/>
        </svg>
        ${message}
    `;

    const activeSection = document.querySelector('.content-section.active');
    if (activeSection) {
        activeSection.insertBefore(errorDiv, activeSection.querySelector('.profile-form'));
    }

    // 3秒后自动消失
    setTimeout(() => {
        errorDiv.style.opacity = '0';
        setTimeout(() => errorDiv.remove(), 300);
    }, 3000);
}

// 自动消失提示消息
function autoHideMessages() {
    const messages = document.querySelectorAll('.message');
    messages.forEach(message => {
        setTimeout(() => {
            message.style.transition = 'opacity 0.3s ease';
            message.style.opacity = '0';
            setTimeout(() => {
                message.remove();
            }, 300);
        }, 5000);
    });
}

// 如果存在密码错误或成功消息，自动切换到密码修改部分
function autoSwitchToPasswordSection() {
    // 检查是否存在密码错误或成功消息
    const hasPasswordError = document.querySelector('.content-section #password-section .error-message') !== null;
    const hasPasswordSuccess = document.querySelector('.content-section #password-section .success-message') !== null;

    if (hasPasswordError || hasPasswordSuccess) {
        // 移除所有active状态
        document.querySelectorAll('.menu-item').forEach(menu => menu.classList.remove('active'));
        document.querySelectorAll('.content-section').forEach(section => section.classList.remove('active'));

        // 激活密码修改菜单项
        const passwordMenuItem = document.querySelector('.menu-item[data-section="password"]');
        if (passwordMenuItem) {
            passwordMenuItem.classList.add('active');
        }

        // 显示密码修改部分
        const passwordSection = document.getElementById('password-section');
        if (passwordSection) {
            passwordSection.classList.add('active');
        }
    }
}

// 表单重置确认
document.querySelectorAll('button[type="reset"]').forEach(button => {
    button.addEventListener('click', function(e) {
        if (!confirm('确定要重置表单吗？')) {
            e.preventDefault();
        }
    });
});
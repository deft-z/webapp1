<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="个人中心 - 购物系统" scope="request"/>
<c:set var="currentPage" value="profile" scope="request"/>
<c:set var="customCSS" value="user_profile.css" scope="request"/>

<%@ include file="/WEB-INF/common/header-shopping.jsp" %>

<div class="profile-container">
    <div class="profile-header">
        <h2>个人中心</h2>
    </div>


    <div class="profile-content">
        <!-- 左侧用户信息 -->
        <div class="profile-sidebar">
            <div class="user-card">
                <div class="user-avatar">
                    <svg viewBox="0 0 24 24" width="80" height="80">
                        <path fill="currentColor" d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                    </svg>
                </div>
                <h3>${sessionScope.user.username}</h3>
            </div>

            <div class="menu-card">
                <ul class="menu-list">
                    <li><a href="#profile-info" class="menu-link active" data-section="profile-info">基本信息</a></li>
                    <li><a href="#settings" class="menu-link" data-section="settings">账户设置</a></li>
                </ul>
            </div>
        </div>

        <!-- 右侧内容区 -->
        <div class="profile-main">
            <!-- 基本信息 -->
            <div class="profile-section active" id="profile-info">
                <h3>基本信息</h3>
                <div class="section-content">
                    <% if (request.getAttribute("error") != null) { %>
                    <div class="message error-message">
                        <%= request.getAttribute("error") %>
                    </div>
                    <% } %>
                    <% if (request.getAttribute("success") != null) { %>
                    <div class="message success-message">
                        <%= request.getAttribute("success") %>
                    </div>
                    <% } %>
                    <form class="profile-form" action="${pageContext.request.contextPath}/shoppingProfile" method="post">
                        <input type="hidden" name="action" value="updateInfo">
                        <div class="form-group">
                            <label>用户名 <span class="required">*</span></label>
                            <input type="text" name="username" value="${sessionScope.user.username}" required>
                        </div>
                        <div class="form-group">
                            <label>手机号</label>
                            <input type="tel" name="phone" value="${sessionScope.user.phone}" placeholder="请输入手机号">
                        </div>
                        <div class="form-group">
                            <label>真实姓名</label>
                            <input type="text" name="realname" value="${sessionScope.user.realname}" placeholder="请输入真实姓名">
                        </div>
                        <div class="form-group">
                            <label>地址</label>
                            <input type="text" name="address" value="${sessionScope.user.address}" placeholder="请输入您的地址">
                        </div>
                        <button type="submit" class="btn btn-primary">保存修改</button>
                    </form>
                </div>
            </div>
            <!-- 账户设置 -->
            <div class="profile-section" id="settings">
                <h3>账户设置</h3>
                <div class="section-content">
                    <div class="settings-group">
                        <h4>密码管理</h4>
                        <% if (request.getAttribute("passwordError") != null) { %>
                        <div class="message error-message">
                            <%= request.getAttribute("passwordError") %>
                        </div>
                        <% } %>
                        <% if (request.getAttribute("passwordSuccess") != null) { %>
                        <div class="message success-message">
                            <%= request.getAttribute("passwordSuccess") %>
                        </div>
                        <% } %>
                        <form class="profile-form" action="${pageContext.request.contextPath}/shoppingProfile" method="post">
                            <input type="hidden" name="action" value="updatePassword">
                            <div class="form-group">
                                <label>旧密码 <span class="required">*</span></label>
                                <input type="password" name="oldPassword" required>
                            </div>
                            <div class="form-group">
                                <label>新密码 <span class="required">*</span></label>
                                <input type="password" name="newPassword" minlength="6" required>
                                <small>密码需至少6个字符以上</small>
                            </div>
                            <div class="form-group">
                                <label>确认密码 <span class="required">*</span></label>
                                <input type="password" name="confirmPassword" required>
                            </div>
                            <button type="submit" class="btn btn-primary">修改密码</button>
                        </form>
                    </div>

                    <div class="settings-group">
                        <h4>退出账户</h4>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
const contextPath = '${pageContext.request.contextPath}';
let isEditMode = false;

// 侧边栏菜单切换功能
document.addEventListener('DOMContentLoaded', function() {
    const menuLinks = document.querySelectorAll('.menu-link');
    const sections = document.querySelectorAll('.profile-section');

    menuLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            
            // 移除所有active类
            menuLinks.forEach(l => l.classList.remove('active'));
            sections.forEach(s => s.classList.remove('active'));
            
            // 添加active类到当前项
            this.classList.add('active');
            const sectionId = this.getAttribute('data-section');
            document.getElementById(sectionId).classList.add('active');
        });
    });
});

// 点击弹窗外部关闭
document.addEventListener('click', function(e) {
    const modal = document.getElementById('addressModal');
    if (modal && e.target === modal) {
        closeAddressModal();
    }
});

</script>

<%@ include file="/WEB-INF/common/footer.jsp" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="个人中心" scope="request"/>
<c:set var="currentPage" value="profile" scope="request"/>
<c:set var="customCSS" value="profile.css" scope="request"/>
<c:set var="customJS" value="profile.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="profile-container">
    <div class="profile-sidebar">
        <div class="user-avatar">
            <svg viewBox="0 0 24 24" width="80" height="80">
                <path fill="currentColor" d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
            </svg>
        </div>
        <h2 class="user-name">${sessionScope.user.username}</h2>
        <p class="user-id">ID: ${sessionScope.user.id}</p>

        <div class="menu-list">
            <c:if test="${sessionScope.user.role == '管理员'}">
                <a href="#" class="menu-item active" data-section="userManagement">
                    <svg viewBox="0 0 24 24" width="20" height="20">
                        <path fill="currentColor" d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/>
                    </svg>
                    <span>用户管理</span>
                </a>
            </c:if>
            <a href="#" class="menu-item <c:if test="${sessionScope.user.role != '管理员'}">active</c:if>" data-section="info">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                </svg>
                <span>个人信息</span>
            </a>

            <a href="#" class="menu-item" data-section="password">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"/>
                </svg>
                <span>修改密码</span>
            </a>
        </div>
    </div>

    <div class="profile-content">
        <!-- 用户管理部分 -->
        <c:if test="${sessionScope.user.role == '管理员'}">
            <div class="content-section <c:if test="${empty showPasswordSection}">active</c:if>" id="userManagement-section">
                <div class="section-header">
                    <h2>用户管理</h2>
                    <p>管理系统中的所有用户</p>
                </div>

                <% if (request.getAttribute("error") != null) { %>
                <div class="message error-message">
                    <svg viewBox="0 0 24 24" width="20" height="20">
                        <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/>
                    </svg>
                    <%= request.getAttribute("error") %>
                </div>
                <% } %>

                <% if (request.getAttribute("success") != null) { %>
                <div class="message success-message">
                    <svg viewBox="0 0 24 24" width="20" height="20">
                        <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                    </svg>
                    <%= request.getAttribute("success") %>
                </div>
                <% } %>

                <div class="users-table-wrapper">
                    <table class="users-table">
                        <thead>
                        <tr>
                            <th>用户ID</th>
                            <th>用户名</th>
                            <th>电话</th>
                            <th>角色</th>
                            <th>操作</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:if test="${empty allUsers}">
                            <tr>
                                <td colspan="5" style="text-align: center; padding: 20px; color: #999;">暂无用户数据</td>
                            </tr>
                        </c:if>
                        <c:if test="${not empty allUsers}">
                            <c:forEach var="user" items="${allUsers}">
                                <tr>
                                    <td>${user.id}</td>
                                    <td>${user.username}</td>
                                    <td>${user.phone}</td>
                                    <td>
                                            <span class="role-badge <c:if test="${user.role == '管理员'}">admin</c:if><c:if test="${user.role == '用户'}">user</c:if>">
                                                    ${user.role}
                                            </span>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/editUser?userId=${user.id}" class="btn btn-small btn-info">查看</a>
                                        <c:if test="${user.id != sessionScope.user.id}">
                                            <form method="post" action="${pageContext.request.contextPath}/profile" style="display:inline;" onsubmit="return confirm('确定要删除此用户吗？');">
                                                <input type="hidden" name="action" value="deleteUser">
                                                <input type="hidden" name="userId" value="${user.id}">
                                                <button type="submit" class="btn btn-small btn-danger">删除</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:if>

        <!-- 个人信息部分 -->
        <div class="content-section <c:if test="${sessionScope.user.role != '管理员' and empty showPasswordSection}">active</c:if>" id="info-section">
            <div class="section-header">
                <h2>个人信息</h2>
                <p>查看和修改您的个人信息</p>
            </div>

            <% if (request.getAttribute("error") != null) { %>
            <div class="message error-message">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/>
                </svg>
                <%= request.getAttribute("error") %>
            </div>
            <% } %>

            <% if (request.getAttribute("success") != null) { %>
            <div class="message success-message">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                </svg>
                <%= request.getAttribute("success") %>
            </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/profile" method="post" class="profile-form">
                <input type="hidden" name="action" value="updateInfo">

                <div class="form-group">
                    <label for="username">用户名 <span class="required">*</span></label>
                    <input type="text" id="username" name="username" value="${sessionScope.user.username}" required>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        <svg viewBox="0 0 24 24" width="20" height="20">
                            <path fill="currentColor" d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
                        </svg>
                        保存修改
                    </button>
                    <button type="reset" class="btn btn-secondary">重置</button>
                </div>
            </form>
        </div>

        <!-- 修改密码部分 -->
        <div class="content-section <c:if test="${showPasswordSection}">active</c:if>" id="password-section">
            <div class="section-header">
                <h2>修改密码</h2>
                <p>定期修改密码以保护账户安全</p>
            </div>

            <% if (request.getAttribute("passwordError") != null) { %>
            <div class="message error-message">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/>
                </svg>
                <%= request.getAttribute("passwordError") %>
            </div>
            <% } %>

            <% if (request.getAttribute("passwordSuccess") != null) { %>
            <div class="message success-message">
                <svg viewBox="0 0 24 24" width="20" height="20">
                    <path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                </svg>
                <%= request.getAttribute("passwordSuccess") %>
            </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/profile" method="post" class="profile-form password-form">
                <input type="hidden" name="action" value="updatePassword">

                <div class="form-group">
                    <label for="oldPassword">旧密码 <span class="required">*</span></label>
                    <div class="password-input-wrapper">
                        <input type="password" id="oldPassword" name="oldPassword" required>
                        <button type="button" class="toggle-password" data-target="oldPassword">
                            <svg class="eye-icon" viewBox="0 0 24 24" width="20" height="20">
                                <path fill="currentColor" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
                            </svg>
                        </button>
                    </div>
                </div>

                <div class="form-group">
                    <label for="newPassword">新密码 <span class="required">*</span></label>
                    <div class="password-input-wrapper">
                        <input type="password" id="newPassword" name="newPassword" required minlength="6">
                        <button type="button" class="toggle-password" data-target="newPassword">
                            <svg class="eye-icon" viewBox="0 0 24 24" width="20" height="20">
                                <path fill="currentColor" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
                            </svg>
                        </button>
                    </div>
                    <small class="form-hint">密码长度不少于6位</small>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">确认新密码 <span class="required">*</span></label>
                    <div class="password-input-wrapper">
                        <input type="password" id="confirmPassword" name="confirmPassword" required>
                        <button type="button" class="toggle-password" data-target="confirmPassword">
                            <svg class="eye-icon" viewBox="0 0 24 24" width="20" height="20">
                                <path fill="currentColor" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
                            </svg>
                        </button>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        <svg viewBox="0 0 24 24" width="20" height="20">
                            <path fill="currentColor" d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
                        </svg>
                        修改密码
                    </button>
                    <button type="reset" class="btn btn-secondary">清空</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="编辑用户" scope="request"/>
<c:set var="currentPage" value="profile" scope="request"/>
<c:set var="customCSS" value="edit-user.css" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="container">
    <div class="edit-page">
        <div class="edit-header">
            <h1>编辑用户信息</h1>
            <a href="${pageContext.request.contextPath}/profile" class="back-link">返回用户列表</a>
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

        <form method="post" action="${pageContext.request.contextPath}/editUser" class="edit-form">
            <input type="hidden" name="userId" value="${user.id}">

            <div class="form-group">
                <label for="id">用户ID</label>
                <input type="text" id="id" value="${user.id}" disabled>
            </div>

            <div class="form-group">
                <label for="username">用户名 <span class="required">*</span></label>
                <input type="text" id="username" name="username" value="${user.username}" required>
            </div>

            <div class="form-group">
                <label for="phone">电话 <span class="required">*</span></label>
                <input type="text" id="phone" name="phone" value="${user.phone}" required>
            </div>

            <div class="form-group">
                <label for="address">地址</label>
                <input type="text" id="address" name="address" value="${user.address}">
            </div>

            <div class="form-group">
                <label for="realname">真实姓名</label>
                <input type="text" id="realname" name="realname" value="${user.realname}">
            </div>

            <div class="form-group">
                <label for="role">角色 <span class="required">*</span></label>
                <select id="role" name="role" required>
                    <option value="" disabled>请选择角色</option>
                    <option value="用户" <c:if test="${user.role == '用户'}">selected</c:if>>用户</option>
                    <option value="管理员" <c:if test="${user.role == '管理员'}">selected</c:if>>管理员</option>
                </select>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">保存修改</button>
                <a href="${pageContext.request.contextPath}/profile" class="btn btn-secondary">取消</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="编辑商品" scope="request"/>
<c:set var="currentPage" value="product" scope="request"/>
<c:set var="customCSS" value="edit-product.css" scope="request"/>
<c:set var="customJS" value="edit-product.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="product-container">
  <div class="product-header">
    <h1>编辑商品</h1>
  </div>

  <form action="${pageContext.request.contextPath}/products?action=update" method="post" class="product-form">
    <input type="hidden" name="id" value="${product.id}">

    <div class="form-group">
      <label for="name">商品名称:</label>
      <input type="text" id="name" name="name" value="${product.name}" required>
    </div>

    <div class="form-group">
      <label for="number">库存:</label>
      <input type="number" id="number" name="number" value="${product.number}" min="0" required>
    </div>

    <div class="form-group">
      <label for="price">价格:</label>
      <input type="number" id="price" name="price" step="0.01" value="${product.price}" min="0" required>
    </div>

    <div class="form-actions">
      <button type="submit" class="btn btn-save">保存</button>
      <a href="${pageContext.request.contextPath}/products" class="btn btn-cancel">取消</a>
    </div>
  </form>
</div>

<%@ include file="/WEB-INF/common/footer.jsp" %>
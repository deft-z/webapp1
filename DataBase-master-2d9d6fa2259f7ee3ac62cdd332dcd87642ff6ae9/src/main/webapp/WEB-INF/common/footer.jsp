<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    </main>
    
    <footer class="main-footer">
        <div class="footer-container">
            <div class="footer-content">
                <p>&copy; 2025 商品管理系统. All rights reserved.</p>
                <div class="footer-links">
                    <a href="#">关于我们</a>
                    <a href="#">联系方式</a>
                    <a href="#">隐私政策</a>
                    <a href="#">使用条款</a>
                </div>
            </div>
        </div>
    </footer>
    
    <script>
    // 注册 Service Worker
    if ('serviceWorker' in navigator) {
        navigator.serviceWorker.register('${pageContext.request.contextPath}/sw.js')
            .then(function(registration) {
                console.log('Service Worker 注册成功:', registration.scope);
            })
            .catch(function(error) {
                console.log('Service Worker 注册失败:', error);
            });
    }
    </script>
    
    <c:if test="${not empty customJS}">
        <script src="${pageContext.request.contextPath}/js/${customJS}"></script>
    </c:if>
</body>
</html>
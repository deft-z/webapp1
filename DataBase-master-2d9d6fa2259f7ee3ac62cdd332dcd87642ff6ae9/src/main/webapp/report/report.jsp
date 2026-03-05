<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="统计报表" scope="request"/>
<c:set var="currentPage" value="report" scope="request"/>
<c:set var="customCSS" value="report.css" scope="request"/>
<c:set var="customJS" value="report.js" scope="request"/>

<%@ include file="/WEB-INF/common/header.jsp" %>

<div class="container"> <h1>统计报表</h1>
    <!-- 筛选区 -->
    <div class="filter-section">
        <div class="filter-item">
            <label for="startTime">开始日期:</label>
            <input type="date" id="startTime" name="startTime">
        </div>
        <div class="filter-item">
            <label for="endTime">结束日期:</label>
            <input type="date" id="endTime" name="endTime">
        </div>
        <div class="filter-item">
            <label for="type">报表类型:</label>
            <select id="type" name="type">
                <option value="sales_amount">销售额</option>
                <option value="sales_quantity">销售数量</option>
            </select>
        </div>
        <button id="queryBtn" class="btn btn-primary">查询</button>
    </div>

    <!-- 展示区 -->
    <div class="report-content">
        <!-- 左侧图表区域 -->
        <div class="chart-container">
            <div id="chart" style="width: 100%; height: 500px;"></div>
        </div>

        <!-- 右侧表格区域 -->
        <div class="table-container">
            <table class="report-table">
                <thead>
                <tr>
                    <th>排名</th>
                    <th>名称</th>
                    <th>数值</th>
                </tr>
                </thead>
                <tbody id="tableBody">
                <!-- 表格数据将通过JS动态填充 -->
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/echarts.min.js"></script>

<%@ include file="/WEB-INF/common/footer.jsp" %>
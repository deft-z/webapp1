package com.webapp.controller;
import com.google.gson.Gson;
import com.webapp.dao.ReportDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/reportData")
public class ReportDataServlet extends HttpServlet {
    private ReportDAO reportDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        reportDAO = new ReportDAO();
        gson = new Gson();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 设置请求和响应编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        // 获取参数
        String startTime = request.getParameter("startTime");
        String endTime = request.getParameter("endTime");
        String type = request.getParameter("type");

        // 默认值处理
        if (startTime == null || startTime.trim().isEmpty()) {
            startTime = "2020-01-01";
        }
        if (endTime == null || endTime.trim().isEmpty()) {
            endTime = "2030-12-31";
        }
        if (type == null || type.trim().isEmpty()) {
            type = "sales_amount";
        }

        // 准备返回数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("code", 200);
        responseData.put("msg", "success");

        Map<String, Object> data = new HashMap<>();

        try {
            if ("sales_amount".equals(type)) {
                // 获取销售额数据
                List<Map<String, Object>> dailySales = reportDAO.getDailySalesAmount(startTime, endTime);

                // 构建图表数据
                Map<String, Object> chartData = new HashMap<>();
                List<String> xAxis = new ArrayList<>();
                List<Number> series = new ArrayList<>();

                for (Map<String, Object> record : dailySales) {
                    String date = (String) record.get("date");
                    // 提取日期中的日部分
                    String[] dateParts = date.split("-");
                    String day = dateParts[dateParts.length - 1];
                    xAxis.add(day + "日");
                    series.add((Number) record.get("amount"));
                }

                chartData.put("xAxis", xAxis);
                chartData.put("series", series);

                // 构建表格数据
                List<Map<String, Object>> tableData = new ArrayList<>();
                for (int i = 0; i < dailySales.size(); i++) {
                    Map<String, Object> record = dailySales.get(i);
                    Map<String, Object> tableRow = new HashMap<>();
                    tableRow.put("rank", i + 1);
                    tableRow.put("name", record.get("date"));
                    tableRow.put("value", record.get("amount") + "元");
                    tableData.add(tableRow);
                }

                data.put("chartData", chartData);
                data.put("tableData", tableData);

            } else if ("sales_quantity".equals(type)) {
                // 获取销售数量数据
                List<Map<String, Object>> topProducts = reportDAO.getTopSellingProducts(startTime, endTime);

                // 构建图表数据
                Map<String, Object> chartData = new HashMap<>();
                List<String> xAxis = new ArrayList<>();
                List<Number> series = new ArrayList<>();

                for (Map<String, Object> record : topProducts) {
                    xAxis.add((String) record.get("product_name"));
                    series.add((Number) record.get("qty"));
                }

                chartData.put("xAxis", xAxis);
                chartData.put("series", series);

                // 构建表格数据
                List<Map<String, Object>> tableData = new ArrayList<>();
                for (int i = 0; i < topProducts.size(); i++) {
                    Map<String, Object> record = topProducts.get(i);
                    Map<String, Object> tableRow = new HashMap<>();
                    tableRow.put("rank", i + 1);
                    tableRow.put("name", record.get("product_name"));
                    tableRow.put("value", record.get("qty") + "件");
                    tableData.add(tableRow);
                }

                data.put("chartData", chartData);
                data.put("tableData", tableData);
            }

            responseData.put("data", data);

        } catch (Exception e) {
            e.printStackTrace();
            responseData.put("code", 500);
            responseData.put("msg", "数据查询失败: " + e.getMessage());
        }

        // 返回JSON数据
        PrintWriter out = response.getWriter();
        out.write(gson.toJson(responseData));
        out.flush();
    }
}
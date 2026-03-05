// report.js - 报表页面交互逻辑

document.addEventListener('DOMContentLoaded', function() {
    // 设置默认日期为最近一个月
    const today = new Date();
    const oneMonthAgo = new Date();
    oneMonthAgo.setMonth(oneMonthAgo.getMonth() - 1);

    document.getElementById('startTime').value = oneMonthAgo.toISOString().split('T')[0];
    document.getElementById('endTime').value = today.toISOString().split('T')[0];

    // 初始化图表
    initChart();

    // 加载默认数据
    loadData();

    // 查询按钮事件
    document.getElementById('queryBtn').addEventListener('click', loadData);
});

let myChart;

function initChart() {
    myChart = echarts.init(document.getElementById('chart'));

    // 默认配置
    const option = {
        title: {
            text: '数据统计图表'
        },
        tooltip: {
            trigger: 'axis'
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
        },
        xAxis: {
            type: 'category',
            boundaryGap: false,
            data: []
        },
        yAxis: {
            type: 'value'
        },
        series: [{
            name: '数值',
            type: 'line',
            smooth: true,
            data: []
        }]
    };

    myChart.setOption(option);
}

function loadData() {
    const startTime = document.getElementById('startTime').value;
    const endTime = document.getElementById('endTime').value;
    const type = document.getElementById('type').value;

    // 显示加载状态
    myChart.showLoading();

    // 发送AJAX请求 - 修正URL路径为相对路径
    fetch('../reportData', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `startTime=${startTime}&endTime=${endTime}&type=${type}`
    })
        .then(response => response.json())
        .then(data => {
            myChart.hideLoading();

            if (data.code === 200) {
                renderChart(data.data.chartData, type);
                renderTable(data.data.tableData);
            } else {
                alert('数据加载失败: ' + data.msg);
            }
        })
        .catch(error => {
            myChart.hideLoading();
            console.error('Error:', error);
            alert('请求失败，请检查网络连接');
        });
}

function renderChart(chartData, type) {
    const title = type === 'sales_amount' ? '销售额统计' : '销售数量统计';
    const chartType = type === 'sales_amount' ? 'line' : 'bar';

    const option = {
        title: {
            text: title
        },
        tooltip: {
            trigger: 'axis',
            formatter: function(params) {
                if (Array.isArray(params) && params.length > 0) {
                    const param = params[0];
                    const value = param.value || param.data;
                    return param.axisValue + '<br/>' +
                        param.seriesName + ': ' +
                        (typeof value === 'number' ? value.toFixed(2) : value);
                }
                return '';
            }
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
        },
        xAxis: {
            type: 'category',
            boundaryGap: chartType === 'bar' ? false : true,
            data: chartData.xAxis || []
        },
        yAxis: {
            type: 'value'
        },
        series: [{
            name: type === 'sales_amount' ? '销售额(元)' : '销售数量(件)',
            type: chartType,
            smooth: chartType === 'line',
            data: chartData.series || [],
            itemStyle: {
                color: '#3498db'
            }
        }]
    };

    myChart.setOption(option, true); // true表示不合并，完全替换
}

function renderTable(tableData) {
    const tbody = document.getElementById('tableBody');
    tbody.innerHTML = ''; // 清空现有数据

    if (!tableData || tableData.length === 0) {
        const tr = document.createElement('tr');
        tr.innerHTML = '<td colspan="3">暂无数据</td>';
        tbody.appendChild(tr);
        return;
    }

    tableData.forEach(row => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${row.rank}</td>
            <td>${row.name}</td>
            <td>${row.value}</td>
        `;
        tbody.appendChild(tr);
    });
}
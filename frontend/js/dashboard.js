document.addEventListener('DOMContentLoaded', async () => {
    // Load Dashboard Metrics
    const metrics = await apiCall('/dashboard/metrics');
    if (metrics) {
        document.getElementById('total-products').textContent = metrics.totalProducts || 0;
        document.getElementById('total-orders').textContent = metrics.totalOrders || 0;
        document.getElementById('low-stock').textContent = metrics.lowStockItems || 0;

        renderBarChart(metrics.stockLevels);
        renderPieChart(metrics.categoryDistribution);
        renderLineChart(metrics.ordersOverTime);
    }

    // Load Smart Insights
    const insights = await apiCall('/dashboard/smart-insights');
    if (insights && Object.keys(insights).length > 0) {
        const container = document.getElementById('smart-insights-container');
        Object.values(insights).forEach(insight => {
            const div = document.createElement('div');
            div.className = 'smart-insight';
            div.innerHTML = `
                <strong>Smart Alert!</strong> Reorder <b>${insight.suggestedReorderQuantity}</b> units of <b>${insight.product}</b> within ${insight.daysLeft} days. <br>
                ${insight.recommendedSupplier}
            `;
            container.appendChild(div);
        });
    }
});

function renderBarChart(stockData) {
    if (!stockData) return;
    const ctx = document.getElementById('barChart').getContext('2d');
    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: Object.keys(stockData),
            datasets: [{
                label: 'Product Stock Levels',
                data: Object.values(stockData),
                backgroundColor: 'rgba(99, 102, 241, 0.7)',
                borderColor: '#6366f1',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { labels: { color: '#f8fafc' } } },
            scales: {
                y: { ticks: { color: '#94a3b8' } },
                x: { ticks: { color: '#94a3b8' } }
            }
        }
    });
}

function renderPieChart(categoryData) {
    if (!categoryData) return;
    const ctx = document.getElementById('pieChart').getContext('2d');
    new Chart(ctx, {
        type: 'pie',
        data: {
            labels: Object.keys(categoryData),
            datasets: [{
                data: Object.values(categoryData),
                backgroundColor: ['#ec4899', '#6366f1', '#10b981', '#f59e0b']
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { position: 'bottom', labels: { color: '#f8fafc' } } }
        }
    });
}

function renderLineChart(orderData) {
    if (!orderData) return;
    const ctx = document.getElementById('lineChart').getContext('2d');
    new Chart(ctx, {
        type: 'line',
        data: {
            labels: Object.keys(orderData).sort(),
            datasets: [{
                label: 'Orders Over Time',
                data: Object.values(orderData),
                borderColor: '#10b981',
                tension: 0.3,
                fill: true,
                backgroundColor: 'rgba(16, 185, 129, 0.1)'
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { labels: { color: '#f8fafc' } } },
            scales: {
                y: { ticks: { color: '#94a3b8' } },
                x: { ticks: { color: '#94a3b8' } }
            }
        }
    });
}

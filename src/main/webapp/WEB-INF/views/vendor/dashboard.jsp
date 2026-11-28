<c:set var="pageTitle" value="Vendor Dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %>

<h1>Vendor Dashboard 🌿</h1>

<div class="stat-grid">
    <div class="stat-card"><span class="stat-num">${productCount}</span><span class="stat-label">Products listed</span>
        <span class="stat-sub">${approvedCount} approved · ${pendingCount} pending</span></div>
    <div class="stat-card"><span class="stat-num">${stats.orders}</span><span class="stat-label">Orders</span>
        <span class="stat-sub">${stats.pending} waiting for you</span></div>
    <div class="stat-card"><span class="stat-num">${stats.units}</span><span class="stat-label">Units sold</span></div>
    <div class="stat-card"><span class="stat-num"><c:out value="${cur}"/><fmt:formatNumber value="${stats.revenue}" maxFractionDigits="0"/></span><span class="stat-label">Revenue</span></div>
</div>

<c:if test="${unansweredReviews > 0}">
    <div class="alert alert-info">You have ${unansweredReviews} customer review(s) waiting for your response.
        <a href="${ctx}/vendor/reviews">Respond now</a></div>
</c:if>

<section class="section">
    <div class="section-head">
        <h2 class="section-title">Recent orders</h2>
        <a class="btn btn-primary btn-small" href="${ctx}/vendor/products/new">+ Add Product</a>
    </div>
    <c:choose>
        <c:when test="${empty recentOrders}">
            <p class="empty">No orders yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>Order #</th><th>Product</th><th>Customer</th><th>Qty</th><th>Total</th><th>Status</th></tr></thead>
                <tbody>
                <c:forEach var="order" items="${recentOrders}">
                    <tr>
                        <td>#${order.id}</td>
                        <td><c:out value="${order.productName}"/></td>
                        <td><c:out value="${order.customerName}"/></td>
                        <td>${order.quantity}</td>
                        <td><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><span class="badge badge-${order.status}"><c:out value="${order.status}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            </div>
            <p><a href="${ctx}/vendor/orders">Manage all orders &rarr;</a></p>
        </c:otherwise>
    </c:choose>
</section>

<c:if test="${not empty lowStock}">
    <section class="section">
        <h2 class="section-title">Low stock (5 or fewer)</h2>
        <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>Product</th><th>Stock</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="p" items="${lowStock}">
                <tr>
                    <td><c:out value="${p.name}"/></td>
                    <td>${p.stock}</td>
                    <td><a class="btn btn-outline btn-small" href="${ctx}/vendor/products/edit?id=${p.id}">Update stock</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </section>
</c:if>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

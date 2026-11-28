<c:set var="pageTitle" value="My Dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %>

<h1>Hello, <c:out value="${sessionScope.userName}"/> 🌱</h1>

<div class="stat-grid">
    <div class="stat-card"><span class="stat-num">${stats.orders}</span><span class="stat-label">Total orders</span></div>
    <div class="stat-card"><span class="stat-num">${stats.pending}</span><span class="stat-label">Pending orders</span></div>
    <div class="stat-card"><span class="stat-num">${wishlistCount}</span><span class="stat-label">Wishlist items</span></div>
    <div class="stat-card"><span class="stat-num">${reviewCount}</span><span class="stat-label">Reviews written</span></div>
</div>

<section class="section">
    <h2 class="section-title">Find products</h2>
    <form action="${ctx}/products" method="get" class="filters">
        <input type="text" name="q" placeholder="Search green products...">
        <select name="category">
            <option value="">All categories</option>
            <c:forEach var="cat" items="${categories}">
                <option value="<c:out value='${cat}'/>"><c:out value="${cat}"/></option>
            </c:forEach>
        </select>
        <button type="submit">Search</button>
    </form>
</section>

<section class="section">
    <h2 class="section-title">Recent orders</h2>
    <c:choose>
        <c:when test="${empty recentOrders}">
            <p class="empty">You have not placed any orders yet. <a href="${ctx}/products">Start shopping</a></p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>Order #</th><th>Product</th><th>Qty</th><th>Total</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                <c:forEach var="order" items="${recentOrders}">
                    <tr>
                        <td>#${order.id}</td>
                        <td><a href="${ctx}/product?id=${order.productId}"><c:out value="${order.productName}"/></a></td>
                        <td>${order.quantity}</td>
                        <td><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy"/></td>
                        <td><span class="badge badge-${order.status}"><c:out value="${order.status}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            </div>
            <p><a href="${ctx}/customer/orders">View full order history &rarr;</a></p>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

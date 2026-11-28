<c:set var="pageTitle" value="Admin Dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>🌿 Admin Dashboard</h1>
<p>Manage users, review products submitted by vendors, and keep an eye on the marketplace.</p>

<div class="stat-grid">
    <div class="stat-card">
        <span class="stat-num">${userCounts.customer + userCounts.vendor + userCounts.admin}</span>
        <span class="stat-label">Users</span>
        <span class="stat-sub">${userCounts.customer} customers · ${userCounts.vendor} vendors · ${userCounts.admin} admins</span>
    </div>
    <div class="stat-card">
        <span class="stat-num">${productCounts.approved + productCounts.pending + productCounts.rejected}</span>
        <span class="stat-label">Products</span>
        <span class="stat-sub">${productCounts.approved} approved · ${productCounts.pending} pending · ${productCounts.rejected} rejected</span>
    </div>
    <div class="stat-card">
        <span class="stat-num">${stats.orders}</span>
        <span class="stat-label">Orders</span>
        <span class="stat-sub">${stats.pending} pending</span>
    </div>
    <div class="stat-card">
        <span class="stat-num"><c:out value="${cur}"/><fmt:formatNumber value="${stats.revenue}" maxFractionDigits="0"/></span>
        <span class="stat-label">Revenue</span>
        <span class="stat-sub">${reviewCount} reviews</span>
    </div>
</div>

<section class="section">
    <div class="section-head">
        <h2 class="section-title">Products waiting for approval</h2>
        <a href="${ctx}/admin/products">All listings &rarr;</a>
    </div>
    <c:choose>
        <c:when test="${empty pendingProducts}">
            <p class="empty">No products are waiting for approval. 🎉</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>ID</th><th>Name</th><th>Vendor</th><th>Price</th><th>Actions</th></tr></thead>
                <tbody>
                <c:forEach var="p" items="${pendingProducts}">
                    <tr>
                        <td>${p.id}</td>
                        <td><a href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a></td>
                        <td><c:out value="${p.vendorName}"/></td>
                        <td><c:out value="${cur}"/><fmt:formatNumber value="${p.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td class="actions">
                            <form action="${ctx}/admin/products/status" method="post" class="inline-form">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="productId" value="${p.id}">
                                <input type="hidden" name="returnTo" value="/admin/dashboard">
                                <button type="submit" name="status" value="approved" class="btn btn-primary btn-small">✓ Approve</button>
                                <button type="submit" name="status" value="rejected" class="btn btn-danger btn-small">✕ Reject</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="section">
    <div class="section-head">
        <h2 class="section-title">Recent orders</h2>
        <a href="${ctx}/admin/orders">All orders &rarr;</a>
    </div>
    <c:choose>
        <c:when test="${empty recentOrders}"><p class="empty">No orders yet.</p></c:when>
        <c:otherwise>
            <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>Order #</th><th>Product</th><th>Customer</th><th>Total</th><th>Date</th><th>Status</th></tr></thead>
                <tbody>
                <c:forEach var="order" items="${recentOrders}">
                    <tr>
                        <td>#${order.id}</td>
                        <td><c:out value="${order.productName}"/></td>
                        <td><c:out value="${order.customerName}"/></td>
                        <td><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy"/></td>
                        <td><span class="badge badge-${order.status}"><c:out value="${order.status}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="section">
    <div class="section-head">
        <h2 class="section-title">Latest customer feedback</h2>
        <a href="${ctx}/admin/reviews">All reviews &rarr;</a>
    </div>
    <c:choose>
        <c:when test="${empty recentReviews}"><p class="empty">No reviews yet.</p></c:when>
        <c:otherwise>
            <c:forEach var="review" items="${recentReviews}">
                <div class="review-card">
                    <p class="review-head">
                        <strong><c:out value="${review.productName}"/></strong>
                        <span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span>
                        <span class="muted">by <c:out value="${review.customerName}"/></span>
                    </p>
                    <p><c:out value="${review.comment}"/></p>
                    <c:if test="${not empty review.vendorResponse}">
                        <div class="vendor-response"><strong>Vendor response:</strong>
                            <p><c:out value="${review.vendorResponse}"/></p></div>
                    </c:if>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

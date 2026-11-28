<c:set var="pageTitle" value="Order Management"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>Order Management</h1>

<c:choose>
    <c:when test="${empty orders}">
        <p class="empty">No orders have been placed yet.</p>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr><th>Order #</th><th>Product</th><th>Customer</th><th>Qty</th><th>Total</th>
                    <th>Payment</th><th>Date</th><th>Status</th><th>Update status</th></tr>
            </thead>
            <tbody>
            <c:forEach var="order" items="${orders}">
                <tr>
                    <td>#${order.id}</td>
                    <td><c:out value="${order.productName}"/></td>
                    <td><c:out value="${order.customerName}"/></td>
                    <td>${order.quantity}</td>
                    <td><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><c:out value="${order.paymentMethod}"/></td>
                    <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy"/></td>
                    <td><span class="badge badge-${order.status}"><c:out value="${order.status}"/></span></td>
                    <td>
                        <c:choose>
                            <c:when test="${order.status == 'cancelled' or order.status == 'delivered'}"><span class="muted">Final</span></c:when>
                            <c:otherwise>
                                <form action="${ctx}/admin/orders/status" method="post" class="inline-form">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="orderId" value="${order.id}">
                                    <select name="status">
                                        <c:forEach var="s" items="${statuses}">
                                            <option value="${s}" ${s == order.status ? 'selected' : ''}>${s}</option>
                                        </c:forEach>
                                    </select>
                                    <button type="submit" class="btn btn-primary btn-small">Update</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

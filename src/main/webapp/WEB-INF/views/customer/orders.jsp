<c:set var="pageTitle" value="Order History"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %>

<h1>Order History</h1>

<c:choose>
    <c:when test="${empty orders}">
        <p class="empty">You have not placed any orders yet. <a href="${ctx}/products">Start shopping</a></p>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
        <table class="data-table">
            <thead>
                <tr><th>Order #</th><th>Product</th><th>Qty</th><th>Total</th><th>Payment</th>
                    <th>Ship to</th><th>Date</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <c:forEach var="order" items="${orders}">
                <tr>
                    <td>#${order.id}</td>
                    <td><a href="${ctx}/product?id=${order.productId}"><c:out value="${order.productName}"/></a></td>
                    <td>${order.quantity}</td>
                    <td><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><c:out value="${order.paymentMethod}"/></td>
                    <td class="small"><c:out value="${order.shippingAddress}"/></td>
                    <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy, HH:mm"/></td>
                    <td><span class="badge badge-${order.status}"><c:out value="${order.status}"/></span></td>
                    <td class="actions">
                        <c:if test="${order.status == 'pending'}">
                            <form action="${ctx}/customer/orders/cancel" method="post" class="inline-form"
                                  onsubmit="return confirm('Cancel this order?');">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="orderId" value="${order.id}">
                                <button type="submit" class="btn btn-danger btn-small">Cancel</button>
                            </form>
                        </c:if>
                        <c:if test="${order.status != 'cancelled'}">
                            <a class="btn btn-outline btn-small" href="${ctx}/customer/reviews?productId=${order.productId}">Review</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

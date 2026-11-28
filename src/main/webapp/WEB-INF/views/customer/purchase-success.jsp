<c:set var="pageTitle" value="Purchase Successful"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="success-card">

    <h1>🌱 Purchase Successful!</h1>

    <p class="success-message">
        Your small effort is a big step towards a greener Earth.
    </p>

    <p>
        Order <strong>#${order.id}</strong> &middot;
        <c:out value="${order.quantity}"/> &times; <c:out value="${order.productName}"/><br>
        Total: <strong><c:out value="${cur}"/><fmt:formatNumber value="${order.totalPrice}" minFractionDigits="2" maxFractionDigits="2"/></strong>
        &middot; Status: <span class="badge badge-${order.status}"><c:out value="${order.status}"/></span>
    </p>

    <div class="leaf-container">
        <span class="leaf"></span><span class="leaf"></span><span class="leaf"></span>
        <span class="leaf"></span><span class="leaf"></span><span class="leaf"></span>
        <span class="leaf"></span><span class="leaf"></span><span class="leaf"></span>
        <span class="leaf"></span><span class="leaf"></span><span class="leaf"></span>
        <span class="leaf"></span><span class="leaf"></span><span class="leaf"></span>
    </div>

    <div class="hero-buttons">
        <a href="${ctx}/customer/reviews?productId=${order.productId}">Leave a Review ⭐</a>
        <a href="${ctx}/customer/orders">My Orders</a>
        <a href="${ctx}/products">Continue Shopping</a>
    </div>

</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

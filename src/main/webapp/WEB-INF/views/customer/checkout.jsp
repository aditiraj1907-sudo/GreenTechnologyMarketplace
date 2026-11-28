<c:set var="pageTitle" value="Place Order"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %>

<h1>Place Order</h1>

<div class="checkout">
    <div class="order-form wide">
        <h2><c:out value="${product.name}"/></h2>
        <p class="muted">Sold by <c:out value="${product.vendorName}"/></p>
        <p class="product-price"><c:out value="${cur}"/><fmt:formatNumber value="${product.price}" minFractionDigits="2" maxFractionDigits="2"/> each</p>
        <p class="stock ${product.stock > 0 ? 'in' : 'out'}">${product.stock} in stock</p>

        <c:choose>
            <c:when test="${product.stock < 1}">
                <div class="alert alert-error">Sorry, this product is out of stock.</div>
            </c:when>
            <c:otherwise>
                <form action="${ctx}/customer/checkout" method="post">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="productId" value="${product.id}">

                    <label for="quantity">Quantity:</label>
                    <input type="number" id="quantity" name="quantity" min="1" max="${product.stock}" value="1" required>

                    <label for="shippingAddress">Shipping address:</label>
                    <textarea id="shippingAddress" name="shippingAddress" rows="3" maxlength="255" required><c:out value="${defaultAddress}"/></textarea>

                    <label for="paymentMethod">Payment method:</label>
                    <select id="paymentMethod" name="paymentMethod" required>
                        <option value="cod">Cash on Delivery</option>
                        <option value="upi">UPI</option>
                        <option value="card">Credit / Debit Card</option>
                        <option value="netbanking">Net Banking</option>
                    </select>
                    <p class="muted small">Demo store: the payment is simulated, no card or bank details are collected or stored.</p>

                    <p class="total-line">Total:
                        <strong id="total"><c:out value="${cur}"/><fmt:formatNumber value="${product.price}" minFractionDigits="2" maxFractionDigits="2"/></strong>
                    </p>

                    <button type="submit">Place Order</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
    (function () {
        var price = ${product.price};
        var symbol = "<c:out value='${cur}'/>";
        var qty = document.getElementById('quantity');
        var total = document.getElementById('total');
        if (!qty || !total) { return; }
        qty.addEventListener('input', function () {
            var q = parseInt(qty.value, 10);
            if (isNaN(q) || q < 1) { q = 0; }
            total.textContent = symbol + (price * q).toFixed(2);
        });
    })();
</script>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

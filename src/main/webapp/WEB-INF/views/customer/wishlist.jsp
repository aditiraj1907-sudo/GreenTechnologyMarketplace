<c:set var="pageTitle" value="My Wishlist"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %>

<h1>My Wishlist ♥</h1>

<c:choose>
    <c:when test="${empty wishlist}">
        <p class="empty">Your wishlist is empty. <a href="${ctx}/products">Find products you love</a></p>
    </c:when>
    <c:otherwise>
        <div class="products-container">
            <c:forEach var="product" items="${wishlist}">
                <div class="product-card">
                    <p class="product-category"><c:out value="${product.category}"/></p>
                    <h2><a href="${ctx}/product?id=${product.id}"><c:out value="${product.name}"/></a></h2>
                    <p class="product-price"><c:out value="${cur}"/><fmt:formatNumber value="${product.price}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <p class="stock ${product.stock > 0 && product.status == 'approved' ? 'in' : 'out'}">
                        ${product.stock > 0 && product.status == 'approved' ? 'In stock' : 'Unavailable'}
                    </p>
                    <div class="card-actions">
                        <c:if test="${product.stock > 0 and product.status == 'approved'}">
                            <a class="buy-button" href="${ctx}/customer/checkout?productId=${product.id}">Buy Now</a>
                        </c:if>
                        <form action="${ctx}/customer/wishlist/remove" method="post" class="inline-form">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="productId" value="${product.id}">
                            <input type="hidden" name="returnTo" value="/customer/wishlist">
                            <button type="submit" class="btn btn-danger btn-small">Remove</button>
                        </form>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

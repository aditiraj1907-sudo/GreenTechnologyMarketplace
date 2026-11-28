<c:set var="pageTitle" value="${product.name}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<p><a href="${ctx}/products">&larr; Back to products</a></p>

<c:if test="${product.status != 'approved'}">
    <div class="alert alert-info">This product is <strong><c:out value="${product.status}"/></strong> and not visible to customers.</div>
</c:if>

<div class="detail">
    <div class="detail-main">
        <p class="product-category"><c:out value="${product.category}"/></p>
        <h1><c:out value="${product.name}"/></h1>
        <p class="rating">
            <c:choose>
                <c:when test="${product.reviewCount > 0}">
                    <span class="stars">★</span>
                    <fmt:formatNumber value="${product.avgRating}" minFractionDigits="1" maxFractionDigits="1"/>
                    <span class="muted">(${product.reviewCount} review<c:if test="${product.reviewCount != 1}">s</c:if>)</span>
                </c:when>
                <c:otherwise><span class="muted">No reviews yet</span></c:otherwise>
            </c:choose>
        </p>
        <p class="detail-desc"><c:out value="${product.description}"/></p>
        <p class="muted">Sold by <strong><c:out value="${product.vendorName}"/></strong></p>
    </div>

    <aside class="detail-buy">
        <p class="product-price big"><c:out value="${cur}"/><fmt:formatNumber value="${product.price}" minFractionDigits="2" maxFractionDigits="2"/></p>
        <p class="stock ${product.stock > 0 ? 'in' : 'out'}">
            <c:choose>
                <c:when test="${product.stock > 5}">In stock (${product.stock} available)</c:when>
                <c:when test="${product.stock > 0}">Only ${product.stock} left</c:when>
                <c:otherwise>Out of stock</c:otherwise>
            </c:choose>
        </p>

        <c:choose>
            <c:when test="${sessionScope.userRole == 'customer'}">
                <c:if test="${product.status == 'approved' and product.stock > 0}">
                    <a class="buy-button" href="${ctx}/customer/checkout?productId=${product.id}">Buy Now</a>
                </c:if>
                <form action="${ctx}/customer/wishlist/${inWishlist ? 'remove' : 'add'}" method="post" class="inline-form">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="productId" value="${product.id}">
                    <input type="hidden" name="returnTo" value="/product?id=${product.id}">
                    <button type="submit" class="btn btn-outline">${inWishlist ? '♥ Remove from wishlist' : '♡ Add to wishlist'}</button>
                </form>
            </c:when>
            <c:when test="${empty sessionScope.userId}">
                <a class="buy-button" href="${ctx}/login">Login to buy</a>
            </c:when>
        </c:choose>
    </aside>
</div>

<section class="section">
    <h2 class="section-title">Customer reviews</h2>

    <c:if test="${canReview}">
        <p><a class="btn btn-primary" href="${ctx}/customer/reviews?productId=${product.id}">Write a review</a></p>
    </c:if>

    <c:choose>
        <c:when test="${empty reviews}">
            <p class="empty">No reviews yet.</p>
        </c:when>
        <c:otherwise>
            <c:forEach var="review" items="${reviews}">
                <div class="review-card">
                    <p class="review-head">
                        <span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span>
                        <strong><c:out value="${review.customerName}"/></strong>
                        <span class="muted"><fmt:formatDate value="${review.reviewDate}" pattern="dd MMM yyyy"/></span>
                    </p>
                    <p><c:out value="${review.comment}"/></p>
                    <c:if test="${not empty review.vendorResponse}">
                        <div class="vendor-response">
                            <strong>Response from the vendor:</strong>
                            <p><c:out value="${review.vendorResponse}"/></p>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

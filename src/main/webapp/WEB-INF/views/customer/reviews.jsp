<c:set var="pageTitle" value="My Reviews"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/customer-nav.jspf" %>

<h1>Share Your Experience</h1>

<c:choose>
    <c:when test="${empty toReview}">
        <p class="empty">You have no purchased products waiting for a review.
            <a href="${ctx}/products">Browse products</a></p>
    </c:when>
    <c:otherwise>
        <form action="${ctx}/customer/reviews/add" method="post" class="order-form wide">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <label for="productId">Product:</label>
            <select id="productId" name="productId" required>
                <option value="">Select a purchased product</option>
                <c:forEach var="p" items="${toReview}">
                    <option value="${p.id}" ${p.id == selectedProduct ? 'selected' : ''}><c:out value="${p.name}"/></option>
                </c:forEach>
            </select>

            <label for="rating">Rating:</label>
            <select id="rating" name="rating" required>
                <option value="">Select rating</option>
                <option value="5">⭐⭐⭐⭐⭐ 5 Stars</option>
                <option value="4">⭐⭐⭐⭐ 4 Stars</option>
                <option value="3">⭐⭐⭐ 3 Stars</option>
                <option value="2">⭐⭐ 2 Stars</option>
                <option value="1">⭐ 1 Star</option>
            </select>

            <label for="comment">Comment:</label>
            <textarea id="comment" name="comment" rows="5" maxlength="2000" required></textarea>

            <button type="submit">Submit Review</button>
        </form>
    </c:otherwise>
</c:choose>

<section class="section">
    <h2 class="section-title">My reviews</h2>
    <c:choose>
        <c:when test="${empty myReviews}">
            <p class="empty">You have not written any reviews yet.</p>
        </c:when>
        <c:otherwise>
            <c:forEach var="review" items="${myReviews}">
                <div class="review-card">
                    <p class="review-head">
                        <strong><a href="${ctx}/product?id=${review.productId}"><c:out value="${review.productName}"/></a></strong>
                        <span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span>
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

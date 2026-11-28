<c:set var="pageTitle" value="Review Overview"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/admin-nav.jspf" %>

<h1>Review Overview</h1>

<c:choose>
    <c:when test="${empty reviews}">
        <p class="empty">No reviews have been written yet.</p>
    </c:when>
    <c:otherwise>
        <c:forEach var="review" items="${reviews}">
            <div class="review-card">
                <p class="review-head">
                    <strong><a href="${ctx}/product?id=${review.productId}"><c:out value="${review.productName}"/></a></strong>
                    <span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span>
                    <span class="muted">by <c:out value="${review.customerName}"/> ·
                        <fmt:formatDate value="${review.reviewDate}" pattern="dd MMM yyyy"/></span>
                </p>
                <p><c:out value="${review.comment}"/></p>
                <c:choose>
                    <c:when test="${not empty review.vendorResponse}">
                        <div class="vendor-response">
                            <strong>Vendor response:</strong>
                            <p><c:out value="${review.vendorResponse}"/></p>
                        </div>
                    </c:when>
                    <c:otherwise><p class="muted small">The vendor has not responded yet.</p></c:otherwise>
                </c:choose>
                <form action="${ctx}/admin/reviews/delete" method="post" class="inline-form"
                      onsubmit="return confirm('Delete this review?');">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="reviewId" value="${review.id}">
                    <button type="submit" class="btn btn-danger btn-small">Delete review</button>
                </form>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

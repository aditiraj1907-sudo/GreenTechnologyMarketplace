<c:set var="pageTitle" value="Review Responses"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/vendor-nav.jspf" %>

<h1>Customer Reviews</h1>

<c:choose>
    <c:when test="${empty reviews}">
        <p class="empty">Your products have no reviews yet.</p>
    </c:when>
    <c:otherwise>
        <c:forEach var="review" items="${reviews}">
            <div class="review-card">
                <p class="review-head">
                    <strong><c:out value="${review.productName}"/></strong>
                    <span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span>
                    <span class="muted">by <c:out value="${review.customerName}"/> ·
                        <fmt:formatDate value="${review.reviewDate}" pattern="dd MMM yyyy"/></span>
                    <c:if test="${empty review.vendorResponse}"><span class="badge badge-pending">needs response</span></c:if>
                </p>
                <p><c:out value="${review.comment}"/></p>

                <form action="${ctx}/vendor/reviews/respond" method="post" class="respond-form">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="reviewId" value="${review.id}">
                    <label>${empty review.vendorResponse ? 'Your response:' : 'Your response (edit):'}</label>
                    <textarea name="response" rows="3" maxlength="2000" required><c:out value="${review.vendorResponse}"/></textarea>
                    <button type="submit" class="btn btn-primary btn-small">${empty review.vendorResponse ? 'Send response' : 'Update response'}</button>
                </form>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

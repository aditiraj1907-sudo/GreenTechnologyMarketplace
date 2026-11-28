<c:set var="pageTitle" value="Error"/>
<c:set var="errCode" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="errMsg" value="${requestScope['jakarta.servlet.error.message']}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="success-card">
    <h1>
        <c:choose>
            <c:when test="${errCode == 403}">Access denied</c:when>
            <c:when test="${errCode == 404}">Page not found</c:when>
            <c:otherwise>Something went wrong</c:otherwise>
        </c:choose>
    </h1>
    <c:if test="${not empty errCode}"><p class="muted">Error <c:out value="${errCode}"/></p></c:if>
    <p>
        <c:choose>
            <c:when test="${errCode == 403 and not empty errMsg}"><c:out value="${errMsg}"/></c:when>
            <c:when test="${errCode == 404}">The page you are looking for does not exist.</c:when>
            <c:otherwise>An unexpected error occurred. Please try again later.</c:otherwise>
        </c:choose>
    </p>
    <p><a class="buy-button" href="${ctx}/home">Back to Home</a></p>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
